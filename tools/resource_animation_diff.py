"""Differential offline interpretation of recovered animation controller code.

Executes JVM instructions as data; external Minecraft/asset operations use
deterministic fixture objects. No sample classes or native code are loaded.
"""
import copy, json, math, re, struct
from pathlib import Path

BASE=Path(__file__).resolve().parents[1]/'analysis/resources/animation-audit'
PREFIX='blockdelta/client/animation/'
NAMES=['RemoteAnimationRegistry','RemoteAnimationState','ServerAnimationController','WeaponAnimationController','ClientAnimationController']
def signature(desc):
    before,result=desc[1:].split(')');return re.findall(r'\[*L[^;]+;|\[*[ZBCSIJFD]',before),result
class Long(int):pass
class Float(float):pass
class Thrown(Exception):
    def __init__(self,type_,message=''):self.type=type_;self.message=message
class Unsupported(Exception):pass
class Obj:
    def __init__(self,type_,**fields):self.type=type_;self.fields=fields
    def __repr__(self):return self.type.split('/')[-1]
class KeysView:
    def __init__(self,mapping):self.mapping=mapping
    def __iter__(self):return iter(self.mapping)
def norm(v,seen=None):
    if isinstance(v,float):return 'NaN'if math.isnan(v)else str(v)if math.isinf(v)else float(v)
    if isinstance(v,(str,int,bool,type(None))):return v
    seen=set()if seen is None else seen
    if id(v)in seen:return '<cycle>'
    seen.add(id(v))
    if isinstance(v,Obj):return {'type':v.type,'fields':{k:norm(x,seen.copy())for k,x in sorted(v.fields.items())}}
    if isinstance(v,dict):return {str(k):norm(x,seen.copy())for k,x in sorted(v.items(),key=lambda x:str(x[0]))}
    if isinstance(v,(list,tuple,set)):return [norm(x,seen.copy())for x in v]
    return str(v)
def f32(n):return Float(struct.unpack('f',struct.pack('f',n))[0])
def category(v):return 2 if isinstance(v,Long)or isinstance(v,float)and not isinstance(v,Float)else 1
def default(desc):return 0.0 if desc in ['D','F']else 0 if desc in ['Z','B','C','S','I','J']else None
def make(type_,**fields):return Obj(type_ if '/'in type_ else PREFIX+type_,**fields)

class VM:
    def __init__(self,version):
        self.code={PREFIX+n:json.loads((BASE/(version+'-'+n+'.json')).read_text('utf-8'))for n in NAMES}
        self.events=[];self.edges=set();self.covered=set();self.counter=0;self.statics={};self.depth=0
        for name in ['RemoteAnimationState','ServerAnimationController']:self.statics[PREFIX+name+'.iiIliiLiIllILiLl1ILl']=Long(-1)
    def invoke(self,obj,name,args=(),desc=None,owner=None):
        owner=owner or obj.type
        if desc is None:
            candidates=[key for key in self.code[owner]if key.startswith(name+'(')and len(signature(key[key.index('('):])[0])==len(args)]
            if len(candidates)!=1:raise Unsupported(('ambiguous',owner,name,candidates))
            key=candidates[0]
        else:key=name+desc
        return self.execute(owner,key,obj,list(args))
    def lambda_(self,function,args):
        target=function.fields['target'];owner,rest=target.split('.',1);name,desc=rest.split('(',1);desc='('+desc
        values=function.fields['captures']+list(args)
        # Captured receiver is the first parameter for instance callbacks.
        receiver=values.pop(0)if values and isinstance(values[0],Obj)and values[0].type==owner else None
        if owner in self.code:return self.execute(owner,name+desc,receiver,values)
        return self.external(owner,name,desc,receiver,values)
    def external(self,owner,name,desc,obj,args):
        result=signature(desc)[1]
        if name=='<init>':
            if owner in ['java/util/HashMap','java/util/LinkedHashMap']:obj.fields['value']={}
            elif owner in ['java/util/ArrayList','java/util/HashSet']:obj.fields['value']=[]
            else:
                record={'AnimationSnapshot':['clip','time','serial','transition','blendIn','blendOut','idlePose','idleCamera'],
                    'ClipTransition':['clip','time','sourceSnapshot'],
                    'PlayerAnimationState':['player','dimension','enabled','weapon','form','clip','offhand','revision','elapsed']}.get(owner.split('/')[-1])
                if record:obj.fields.update(zip(record,args));obj.fields.setdefault('sourceSnapshot',None)
                elif owner.endswith(('IllegalArgumentException','NullPointerException')):obj.fields['message']=str(args[0])if args else ''
                elif owner.endswith('/WeaponInputController'):obj.fields.update(weapon=None,weaponAnimation=None,displayForm='default',attackRequestId=Long(-1),activeAttackIndex=0,attackAccepted=False,damageRequestSent=False)
            return None
        if owner=='java/util/Objects':
            if name=='requireNonNull':
                if args[0]is None:raise Thrown('java/lang/NullPointerException',str(args[1])if len(args)>1 else '')
                return args[0]
            if name=='equals':return args[0]==args[1]
        if owner in ['java/lang/Double','java/lang/Float']:
            if name=='isFinite':return math.isfinite(args[0])
            if name=='isNaN':return math.isnan(args[0])
            if name=='valueOf':return args[0]
        if owner in ['java/lang/Integer','java/lang/Long']:
            if name=='valueOf':return args[0]
            if name=='parseInt':return int(args[0],args[1]if len(args)>1 else 10)
        if owner=='java/lang/Math':
            if name=='max':return max(args)
            if name=='min':return min(args)
            if name=='round':return Long(math.floor(args[0]+0.5))
            if name=='floorMod':return args[0]%args[1]
            if name=='ceil':return float(math.ceil(args[0]))
        if owner=='java/lang/String':
            if obj is None:raise Thrown('java/lang/NullPointerException')
            if name=='equals':return obj==args[0]
            if name=='isEmpty':return not obj
            if name=='startsWith':return obj.startswith(args[0])
            if name=='matches':return re.fullmatch(args[0],obj)is not None
            if name=='substring':return obj[args[0]:args[1]if len(args)>1 else None]
            if name=='length':return len(obj)
        if isinstance(obj,Obj)and isinstance(obj.fields.get('value'),(dict,list,set)):obj=obj.fields['value']
        if owner.startswith('java/util/'):
            if name=='of':return list(args)
            if name=='copyOf':return args[0].copy()
            if name=='clear':obj.clear();return None
            if name=='size':return len(obj)
            if name=='isEmpty':return not obj
            if name=='get':return obj.get(args[0])if isinstance(obj,dict)else obj[args[0]]
            if name=='put':previous=obj.get(args[0]);obj[args[0]]=args[1];return previous
            if name=='containsKey':return args[0]in obj
            if name=='keySet':return KeysView(obj)
            if name=='entrySet':return [Obj('entry',key=k,value=v)for k,v in obj.items()]
            if name=='iterator':return Obj('iterator',values=list(obj),index=0)
            if name=='hasNext':return obj.fields['index']<len(obj.fields['values'])
            if name=='next':i=obj.fields['index'];obj.fields['index']+=1;return obj.fields['values'][i]
            if name=='add':obj.append(args[0]);return True
            if name=='getOrDefault':return obj.get(args[0],args[1])
            if name=='computeIfAbsent':
                if args[0]not in obj:obj[args[0]]=self.lambda_(args[1],[args[0]])
                return obj[args[0]]
            if name=='retainAll':
                if isinstance(obj,KeysView):
                    for k in list(obj.mapping):
                        if k not in args[0]:del obj.mapping[k]
                else:obj[:]=[v for v in obj if v in args[0]]
                return True
        if owner=='java/util/concurrent/ThreadLocalRandom':return Obj('Random')if name=='current'else 0.25
        if isinstance(obj,Obj):
            if name in obj.fields:return obj.fields[name]
            if name=='getAsInt':return obj.fields.get('value',0)
            if name=='getAsLong':self.counter+=1;return Long(self.counter)
            if name=='duration'and owner.endswith('/ClipDurationProvider'):return 0.6
        if owner.endswith('/WeaponRegistry'):
            if name=='findWeapon':return self.statics.get('fixture.weaponById',{}).get(args[0])
        if owner.endswith('/CameraPose')and name=='copy':return make('CameraPose')
        if owner.endswith('/WeaponInputController')and name=='updateWeaponSounds':
            weapon=args[0]
            if obj.fields.get('weapon')is not weapon:
                obj.fields['weapon']=weapon
                obj.fields['weaponAnimation']=None
                if weapon is not None:
                    controller=make('WeaponAnimationController');self.invoke(controller,'<init>',[weapon.fields['animationSettings']]);obj.fields['weaponAnimation']=controller
            self.events.append([owner,name,norm(args)]);return None
        if owner.endswith('/PlayerPoseController')or owner.endswith('/WeaponInputController')or owner.endswith('/AnimationEnvironment'):
            self.events.append([owner,name,norm(args)])
            return default(result)
        if owner.endswith('/WeaponDefinition'):
            if name=='displayForm':return args[0]if args[0]else 'default'
            if name in ['animationForForm','gameplayForForm']:return obj.fields['animationSettings'if name=='animationForForm'else 'gameplay']
            if name=='assetsForForm':return make('WeaponAssets',form=args[0])
        if owner.endswith('/FirstPersonPoseSampler')and name=='sampleCamera':
            self.events.append([owner,name,norm(args)])
            return make('CameraPose',sample=norm(args))
        if isinstance(obj,Obj)and name in ['doubleValue','floatValue','intValue','longValue']:return obj.fields['value']
        raise Unsupported(('external',owner,name,desc,obj,args))
    def execute(self,owner,key,obj,args):
        self.covered.add(owner+'.'+key);self.depth+=1
        if self.depth>50:raise Unsupported('recursion')
        try:return self._execute(owner,key,obj,args)
        finally:self.depth-=1
    def _execute(self,owner,key,obj,args):
        code=self.code[owner][key];stack=[];local={};slot=0
        if obj is not None:local[0]=obj;slot=1
        for type_,value in zip(signature(key[key.index('('):])[0],args):local[slot]=Long(value)if type_=='J'else f32(value)if type_=='F'else float(value)if type_=='D'else value;slot+=2 if type_ in ['J','D']else 1
        pc=0;steps=0
        def pop():return stack.pop()
        while pc<len(code):
            n=code[pc];op=n['op'];at=pc;pc+=1;steps+=1
            if steps>100000:raise Unsupported(('loop',owner,key))
            if op<0 or op==0:continue
            if op==1:stack.append(None)
            elif 2<=op<=8:stack.append(op-3)
            elif op in [9,10]:stack.append(Long(op-9))
            elif 11<=op<=15:stack.append(f32(op-11)if op<14 else float(op-14))
            elif op in [16,17,18]:
                v=n['value'];stack.append(Long(v)if n.get('constantType')=='Long'else f32(v)if n.get('constantType')=='Float'else v)
            elif 21<=op<=25:stack.append(local[n['var']])
            elif 54<=op<=58:local[n['var']]=pop()
            elif op==87:pop()
            elif op==88:
                if category(pop())==1:pop()
            elif op==89:stack.append(stack[-1])
            elif op==90:a=pop();b=pop();stack.extend([a,b,a])
            elif op==91:
                a=pop();b=pop()
                if category(b)==2:stack.extend([a,b,a])
                else:c=pop();stack.extend([a,c,b,a])
            elif op==92:
                a=pop()
                if category(a)==2:stack.extend([a,a])
                else:b=pop();stack.extend([b,a,b,a])
            elif op==93:
                a=pop();b=pop()
                if category(a)==2:stack.extend([a,b,a])
                else:c=pop();stack.extend([b,a,c,b,a])
            elif op==95:a=pop();b=pop();stack.extend([a,b])
            elif 96<=op<=115:
                b=pop();a=pop();kind=(op-96)//4
                if kind==0:r=a+b
                elif kind==1:r=a-b
                elif kind==2:r=a*b
                elif kind==3:r=math.trunc(a/b)if op in [108,109]else a/b
                else:r=a%b
                stack.append(Long(r)if op%4==1 else f32(r)if op%4==2 else r)
            elif op in [116,117,118,119]:stack.append(-pop())
            elif op in [126,127,128,129,130,131]:
                b=pop();a=pop();stack.append(a&b if op in [126,127]else a|b if op in [128,129]else a^b)
            elif op==132:local[n['var']]+=n['increment']
            elif 133<=op<=147:
                a=pop();stack.append(Long(a)if op in [133,140,143]else f32(a)if op in [134,137,144]else float(a)if op in [135,138,141]else int(a))
            elif 148<=op<=152:
                b=pop();a=pop();stack.append((-1 if op in [149,151]else 1)if isinstance(a,float)and math.isnan(a)or isinstance(b,float)and math.isnan(b)else (a>b)-(a<b))
            elif 153<=op<=158:
                a=pop();yes=[a==0,a!=0,a<0,a>=0,a>0,a<=0][op-153];self.edges.add((owner,key,at,bool(yes)))
                if yes:pc=n['target']
            elif 159<=op<=166:
                b=pop();a=pop();yes=(a==b if op in [159,165]else a!=b if op in [160,166]else a<b if op==161 else a>=b if op==162 else a>b if op==163 else a<=b);self.edges.add((owner,key,at,bool(yes)))
                if yes:pc=n['target']
            elif op==167:pc=n['target']
            elif op==170:
                a=pop();pc=n['targets'][a-n['min']]if n['min']<=a<=n['max']else n['default']
            elif 172<=op<=176:return pop()
            elif op==177:return None
            elif op==178:
                field=n['owner']+'.'+n['name'];v=self.statics.get(field,default(n['desc']))
                if v is None and 'MedicalItemType' in n['owner']:v=make('MedicalItemType',itemId='medical_box',healAmount=80)
                stack.append(v)
            elif op==179:self.statics[n['owner']+'.'+n['name']]=pop()
            elif op==180:
                receiver=pop()
                if receiver is None:raise Thrown('java/lang/NullPointerException')
                stack.append(receiver.fields.get(n['name'],default(n['desc'])))
            elif op==181:
                v=pop();receiver=pop()
                if receiver is None:raise Thrown('java/lang/NullPointerException')
                receiver.fields[n['name']]=bool(v)if n['desc']=='Z'else v
            elif op in [182,183,184,185]:
                types,result=signature(n['desc']);av=[pop()for _ in types][::-1];receiver=None if op==184 else pop()
                if receiver is None and op!=184:raise Thrown('java/lang/NullPointerException')
                if n['owner']in self.code:out=self.execute(n['owner'],n['name']+n['desc'],receiver,av)
                else:out=self.external(n['owner'],n['name'],n['desc'],receiver,av)
                if result!='V':stack.append(Long(out)if result=='J'and out is not None else f32(out)if result=='F'and out is not None else out)
            elif op==186:
                types,result=signature(n['desc']);av=[pop()for _ in types][::-1]
                if 'lambda'in n:out=Obj('lambda',target=n['lambda'],captures=av)
                else:
                    out=n['recipe']
                    for a in av:out=out.replace('{arg}',str(a),1)
                stack.append(out)
            elif op==187:stack.append(Obj(n['type']))
            elif op==189:stack.append([None]*pop())
            elif op==190:stack.append(len(pop()))
            elif op==191:
                ex=pop();raise Thrown(ex.type,ex.fields.get('message',''))
            elif op==192:pass
            elif op==193:
                v=pop();stack.append(v is not None and isinstance(v,Obj)and v.type==n['type'])
            elif op in [46,47,48,49,50,51,52,53]:i=pop();a=pop();stack.append(a[i])
            elif op in [79,80,81,82,83,84,85,86]:v=pop();i=pop();a=pop();a[i]=v
            elif op in [198,199]:
                v=pop();yes=(v is None)==(op==198);self.edges.add((owner,key,at,yes))
                if yes:pc=n['target']
            else:raise Unsupported(('opcode',owner,key,at,n))
        return None

def settings():
    clips={name:make('ClipTiming',duration=duration,blendIn=0.15,blendOut=0.12,recoveryStart=0.3,restartStart=0.5,damageDelay=0.2,attackInterval=0.4,sounds=[])for name,duration in [('idle',1.0),('attack1',0.9),('attack2',1.1),('equip',0.6),('equip_special',0.8),('inspect',1.3),('inspect_special',1.5)]}
    return Obj('blockdelta/common/weapon/WeaponAnimationSettings',clips=clips,weaponFov=85.0,fireInterval=0.4,equipTime=0.6,inputBufferLifetime=0.5,specialEquipProbability=0.3,finishBlendDuration=0.2,specialInspectProbability=0.2)

def run_case(version,owner,setup,actions):
    vm=VM(version);obj=make(owner);setup(vm,obj);out=[]
    for name,args in actions(vm,obj)if callable(actions)else actions:
        if name=='fixture':args(vm,obj);continue
        try:result=vm.invoke(obj,name,args);out.append(['return',norm(result)])
        except Thrown as ex:out.append(['throw',ex.type,ex.message])
    return {'out':out,'state':norm(obj),'events':norm(vm.events)},vm
