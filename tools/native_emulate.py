"""Offline x64 emulation of the JNIC resource decryptor; never loads the PE.

All Windows and JNI calls terminate in Python stubs. Unknown calls abort.
Requires pefile, capstone, unicorn. Diagnostic/research utility only.
"""
import hashlib, hmac, json, os, pathlib, re, shutil, struct, sys, time
import pefile
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE, UC_HOOK_MEM_INVALID
from unicorn.x86_const import *

ROOT = pathlib.Path(__file__).resolve().parents[1]
PE = ROOT / 'analysis/native/a702b30b-94b6-4ec6-ad4c-083e0ec60cb6.dat'
OUT = ROOT / 'analysis/native/emulation.json'

def find_jni_header():
    candidates=[]
    if os.environ.get('JAVA_HOME'):
        candidates.append(pathlib.Path(os.environ['JAVA_HOME'])/'include/jni.h')
    javac=shutil.which('javac')
    if javac:
        candidates.append(pathlib.Path(javac).resolve().parents[1]/'include/jni.h')
    for candidate in candidates:
        if candidate.is_file():return candidate
    raise FileNotFoundError('Set JAVA_HOME to a JDK containing include/jni.h')

class Emulation:
    def __init__(self):
        self.uc = Uc(UC_ARCH_X86, UC_MODE_64)
        self.pe = pefile.PE(str(PE))
        self.base = self.pe.OPTIONAL_HEADER.ImageBase
        self.uc.mem_map(self.base, (self.pe.OPTIONAL_HEADER.SizeOfImage+4095)&~4095)
        self.uc.mem_write(self.base, self.pe.get_memory_mapped_image())
        self.uc.mem_map(0x10000000, 0x1000000)
        self.uc.mem_map(0x20000000, 0x1000000)
        self.uc.mem_map(0x30000000, 0x1000000)
        self.alloc_ptr = 0x20010000
        self.objects = {}
        self.calls = []
        self.hooks = {}
        self.steps = 0
        self.started = time.monotonic()
        self.hashes = {}
        self.next_handle = 0x60000000
        self.error = None
        self.key = None
        jni = find_jni_header().read_text()
        jni = jni[jni.index('struct JNINativeInterface_ {'):jni.index('struct JNIInvokeInterface_ {')]
        self.jni_names = {i+4:n for i,n in enumerate(re.findall(r'\(JNICALL \*(\w+)\)', jni))}
        self.env = 0x20001000
        self.table = 0x20002000
        self.write64(self.env,self.table)
        for i in range(240):
            address=0x30001000+i*0x10
            self.write64(self.table+i*8,address)
            self.uc.mem_write(address,b'\xc3')
            self.hooks[address]=('jni', self.jni_names.get(i,str(i)))
        for descriptor in self.pe.DIRECTORY_ENTRY_IMPORT:
            for entry in descriptor.imports:
                address=0x30010000+len(self.hooks)*0x10
                self.write64(entry.address,address)
                self.uc.mem_write(address,b'\xc3')
                self.hooks[address]=('win',entry.name.decode() if entry.name else 'ordinal'+str(entry.ordinal))
        self.uc.mem_write(0x30000000,b'\xc3')
        self.uc.reg_write(UC_X86_REG_GS_BASE, 0x20000000)
        self.uc.reg_write(UC_X86_REG_RSP, 0x10800000)
        self.uc.reg_write(UC_X86_REG_EFLAGS, 0x202)
        self.uc.hook_add(UC_HOOK_CODE,self.code)
        self.uc.hook_add(UC_HOOK_MEM_INVALID,self.invalid)

    def read64(self,a): return struct.unpack('<Q',self.uc.mem_read(a,8))[0]
    def write64(self,a,v): self.uc.mem_write(a,struct.pack('<Q',v&0xffffffffffffffff))
    def alloc(self,n=64):
        p=self.alloc_ptr; self.alloc_ptr+=(n+15)&~15;return p
    def obj(self,value):
        p=self.alloc();self.objects[p]=value;return p
    def string(self,p,wide=False):
        if not p:return ''
        b=bytearray()
        while True:
            v=bytes(self.uc.mem_read(p+len(b),2 if wide else 1))
            if not any(v):break
            b.extend(v)
            if len(b)>4096:raise ValueError('Unterminated string')
        return b.decode('utf-16le' if wide else 'utf8',errors='replace')
    def arg(self,i):
        if i<4:return self.uc.reg_read([UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9][i])
        return self.read64(self.uc.reg_read(UC_X86_REG_RSP)+0x28+(i-4)*8)
    def ret(self,v=0): self.uc.reg_write(UC_X86_REG_RAX,v&0xffffffffffffffff)
    def invalid(self,u,access,address,size,value,data):
        self.error=f'unmapped access {access} {address:#x} size {size} at {u.reg_read(UC_X86_REG_RIP):#x}'
        return False
    def code(self,u,address,size,data):
        self.steps+=1
        if self.steps%1000000==0:
            print(f'{self.steps} steps {time.monotonic()-self.started:.1f}s rip={address:#x}',flush=True)
        if address==0x30000000:
            u.emu_stop();return
        if address not in self.hooks:return
        kind,name=self.hooks[address]
        args=[self.arg(i) for i in range(8)]
        self.calls.append({'kind':kind,'name':name,'args':[hex(v) for v in args]})
        if len(self.calls)<100:print(kind,name,[hex(v) for v in args[:6]],flush=True)
        try:
            if kind=='jni':self.jni(name,args)
            else:self.win(name,args)
        except Exception as e:
            self.error=f'{name}: {e}'
            u.emu_stop()
    def jni(self,n,a):
        if n in ['FindClass','NewStringUTF']:
            self.ret(self.obj(self.string(a[1])));return
        if n=='NewString':
            value=bytes(self.uc.mem_read(a[1],a[2]*2)).decode('utf-16le');print('new string',repr(value),flush=True);self.ret(self.obj(value));return
        if n in ['NewGlobalRef','NewLocalRef','GetObjectClass']:
            self.ret(self.obj(self.objects[a[1]].get('class')) if n=='GetObjectClass' and isinstance(self.objects.get(a[1]),dict) else a[1]);return
        if n=='AllocObject':
            print('alloc class',self.objects[a[1]],flush=True);self.ret(self.obj({'class':self.objects[a[1]],'data':bytearray()}));return
        if n in ['DeleteLocalRef','DeleteGlobalRef','ExceptionClear']:
            self.ret();return
        if n in ['ExceptionCheck','ExceptionOccurred']:
            self.ret();return
        if n in ['GetMethodID','GetStaticMethodID','GetFieldID','GetStaticFieldID']:
            method=(self.objects.get(a[1],a[1]), self.string(a[2]),self.string(a[3]));print('method',method,flush=True)
            self.ret(self.obj(method));return
        if n=='GetStaticObjectField':self.ret(a[2]);return
        if n=='GetArrayLength':self.ret(len(self.objects[a[1]]));return
        if n=='NewByteArray':self.ret(self.obj(bytearray(a[1])));return
        if n=='NewObjectArray':self.ret(self.obj([a[3]]*a[1]));return
        if n=='GetObjectArrayElement':self.ret(self.objects[a[1]][a[2]]);return
        if n=='SetObjectArrayElement':self.objects[a[1]][a[2]]=a[3];self.ret();return
        if n=='GetByteArrayRegion':
            self.uc.mem_write(a[4],bytes(self.objects[a[1]][a[2]:a[2]+a[3]]));self.ret();return
        if n=='SetByteArrayRegion':
            self.objects[a[1]][a[2]:a[2]+a[3]]=bytes(self.uc.mem_read(a[4],a[3]));self.ret();return
        if n=='GetByteArrayElements':
            b=self.objects[a[1]];p=self.alloc(len(b));self.uc.mem_write(p,bytes(b));self.ret(p);return
        if n=='ReleaseByteArrayElements':
            if a[3]!=2:self.objects[a[1]][:]=self.uc.mem_read(a[2],len(self.objects[a[1]]))
            self.ret();return
        if n=='ThrowNew':raise RuntimeError('JNI throw '+self.string(a[2]))
        if n=='GetStringUTFChars':
            b=str(self.objects[a[1]]).encode()+b'\0';p=self.alloc(len(b));self.uc.mem_write(p,b);self.ret(p);return
        if n=='ReleaseStringUTFChars':self.ret();return
        if n.startswith('Call') or n.startswith('NewObject'):
            mid=3 if 'Nonvirtual' in n else 2
            method=self.objects.get(a[mid],a[mid]);cl,m,desc=method
            values=a[mid+1:]
            if n.endswith('MethodA') or n.endswith('MethodV'):
                values=[self.read64(a[mid+1]+i*8) for i in range(6)]
            obj=self.objects.get(a[1]);print('invoke',cl,m,values[:3],flush=True)
            if cl=='java/lang/String' and m=='length':self.ret(len(obj));return
            if cl=='java/lang/String' and m=='startsWith':self.ret(obj.startswith(self.objects[values[0]]));return
            if cl=='java/lang/String' and m=='endsWith':self.ret(obj.endswith(self.objects[values[0]]));return
            if cl=='java/lang/String' and m=='equals':self.ret(obj==self.objects[values[0]]);return
            if cl=='java/lang/String' and m=='toLowerCase':self.ret(self.obj(obj.lower()));return
            if m=='<init>':
                if cl=='java/io/DataOutputStream':obj['stream']=values[0]
                self.ret();return
            if cl=='java/lang/String' and m=='getBytes':self.ret(self.obj(bytearray(obj.encode('utf8'))));return
            if cl in ['java/io/ByteArrayOutputStream','java/io/DataOutputStream']:
                stream=self.objects[obj['stream']] if 'stream' in obj else obj
                if m=='writeInt':stream['data'].extend(struct.pack('>I',values[0]&0xffffffff));self.ret();return
                if m=='writeLong':stream['data'].extend(struct.pack('>Q',values[0]));self.ret();return
                if m=='write':
                    b=self.objects.get(values[0])
                    if b is None:stream['data'].append(values[0]&255)
                    elif desc=='([BII)V':stream['data'].extend(b[values[1]:values[1]+values[2]])
                    else:stream['data'].extend(b)
                    self.ret();return
                if m=='toByteArray':self.ret(self.obj(bytearray(stream['data'])));return
                if m in ['flush','close']:self.ret();return
            raise RuntimeError('Unhandled invocation '+repr(method))
        raise RuntimeError('Unhandled JNI '+n)
    def win(self,n,a):
        if n in ['GetCurrentProcess']:self.ret(-1);return
        if n in ['IsDebuggerPresent','GetLastError']:self.ret();return
        if n=='CheckRemoteDebuggerPresent':self.uc.mem_write(a[1],b'\0'*4);self.ret(1);return
        if n=='GetModuleHandleW':
            print('module query',self.string(a[0],True),flush=True);self.ret(0);return
        if n=='K32EnumProcessModules':self.write64(a[1],self.base);self.uc.mem_write(a[3],struct.pack('<I',8));self.ret(1);return
        if n=='GetModuleHandleExW':self.write64(a[2],self.base);self.ret(1);return
        if n=='GetProcAddress':
            name=self.string(a[1]);print('export query',name,flush=True)
            target=next((x for x in self.pe.DIRECTORY_ENTRY_EXPORT.symbols if x.name and x.name.decode()==name),None)
            self.ret(self.base+target.address if target else 0);return
        if n in ['AcquireSRWLockExclusive','ReleaseSRWLockExclusive','Sleep']:self.ret();return
        if n=='GetProcessHeap':self.ret(1);return
        if n=='HeapAlloc':self.ret(self.alloc(a[2]));return
        if n in ['HeapFree','FreeLibrary']:self.ret(1);return
        if n=='BCryptOpenAlgorithmProvider':
            h=self.obj((self.string(a[1],True),a[3]));self.write64(a[0],h);self.ret();return
        if n=='BCryptGetProperty':
            prop=self.string(a[1],True);v=32 if prop=='HashDigestLength' else 512
            self.uc.mem_write(a[2],struct.pack('<I',v));self.uc.mem_write(a[4],struct.pack('<I',4));self.ret();return
        if n=='BCryptCreateHash':
            secret=bytes(self.uc.mem_read(a[4],a[5])) if a[5] else b''
            print('HASH SECRET',secret.hex(),self.objects.get(a[0]),flush=True)
            self.calls[-1]['secret']=secret.hex()
            h=self.obj('hash');self.hashes[h]=hmac.new(secret,digestmod=hashlib.sha256) if self.objects[a[0]][1]&8 else hashlib.sha256();self.write64(a[1],h);self.ret();return
        if n=='BCryptHashData':
            b=bytes(self.uc.mem_read(a[1],a[2]));self.calls[-1]['data']=b.hex();self.hashes[a[0]].update(b);self.ret();return
        if n=='BCryptFinishHash':self.uc.mem_write(a[1],self.hashes[a[0]].digest()[:a[2]]);self.ret();return
        if n=='BCryptGenerateSymmetricKey':
            self.key=bytes(self.uc.mem_read(a[4],a[5])).hex();print('KEY',self.key,flush=True)
            self.error='Captured key before AES call';self.uc.emu_stop();return
        if n in ['BCryptDestroyHash','BCryptDestroyKey','BCryptCloseAlgorithmProvider','BCryptSetProperty']:self.ret();return
        raise RuntimeError('Unhandled Windows API '+n)
    def run(self):
        mode=sys.argv[1] if len(sys.argv)>1 else 'crypto'
        salt_bytes=bytearray.fromhex(sys.argv[2]) if mode=='crypto' and len(sys.argv)>2 else bytearray(range(16))
        cipher=self.obj(bytearray(48));salt=self.obj(salt_bytes);nonce=self.obj(bytearray(12));aad=self.obj(bytearray(16))
        sp=self.uc.reg_read(UC_X86_REG_RSP)
        self.write64(sp,0x30000000);self.write64(sp+0x28,nonce);self.write64(sp+0x30,aad)
        arg2,arg3=cipher,salt
        start=0x1000
        if mode=='aad':
            arg2,arg3=self.obj('assets/blockdelta/test.png'),12345678
            self.write64(sp+0x28,self.obj(bytearray(range(32))));start=0x16e80
        if mode=='protected':arg2,arg3=self.obj(sys.argv[2] if len(sys.argv)>2 else 'assets/blockdelta/test.png'),0;start=0x155e0
        for r,v in [(UC_X86_REG_RCX,self.env),(UC_X86_REG_RDX,self.obj('class')),(UC_X86_REG_R8,arg2),(UC_X86_REG_R9,arg3)]:self.uc.reg_write(r,v)
        try:self.uc.emu_start(self.base+start,0x30000000,timeout=180000000,count=100000000)
        except Exception as e:self.error=self.error or str(e)
        returned=self.objects.get(self.uc.reg_read(UC_X86_REG_RAX))
        if isinstance(returned,(bytes,bytearray)):returned=bytes(returned).hex()
        result={'mode':mode,'steps':self.steps,'seconds':time.monotonic()-self.started,'rip':hex(self.uc.reg_read(UC_X86_REG_RIP)),'error':self.error,'key':self.key,'return_register':self.uc.reg_read(UC_X86_REG_RAX),'returned':returned,'calls':self.calls}
        OUT.with_name('emulation_'+mode+'.json').write_text(json.dumps(result,indent=2),encoding='utf8');print(json.dumps({k:v for k,v in result.items() if k!='calls'},indent=2))

if __name__=='__main__':Emulation().run()
