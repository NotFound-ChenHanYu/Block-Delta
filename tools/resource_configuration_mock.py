"""Offline symbolic UI trace. No Minecraft/sample classes or native code run."""
import json, re
from pathlib import Path

BASE=Path(__file__).resolve().parents[1]/'analysis/resources/configuration'
METHODS=json.loads((BASE/'bytecode.json').read_text('utf-8'))
class Obj:
    def __init__(self,label,**fields):self.name=label;self.fields=fields
    def __repr__(self):return self.name

def signature(desc):
    before,result=desc[1:].split(')');return re.findall(r'\[*L[^;]+;|\[*[ZBCSIJFD]',before),result

class Trace:
    def __init__(self,tab,glass=True,server=True,page=0,special=True,mode='RANDOM'):
        self.ui=[];self.glass=glass;self.server=server;self.cfg=Obj('configuration');self.special=special;self.mode=mode;self.enums={}
        self.medical=[Obj(x,itemId=x) for x in ['medical_box','field_first_aid_kit','battlefield_medical_box','strong_injector']]
        self.weapons=[Obj('weapon'+str(i),itemIdentifier='w'+str(i).zfill(2)) for i in range(1,20)]
        self.this=Obj('this',width=800,height=600,selectedTab=tab,selectedMedicalItem=page,configuration=self.cfg,
            keyBindings=[Obj('INSPECT',name='key.blockdelta.inspect'),Obj('FINE_ANIMATIONS',name='key.blockdelta.fine_animations'),Obj('CRAWL',name='key.blockdelta.crawl')],
            positionedTexts=[],editBoxs=[],keyBinding=None,pageIndex=page,labels=[],invalidInputs=[],saveButton=None)
    def call(self,owner,name,desc,receiver,args):
        types,result=signature(desc)
        if name=='<init>':receiver.fields['constructor']=args;return None
        if owner.endswith('/ConfigurationScreen'):
            if name in ['addLabel','addButton','addNumericInput']:
                obj=Obj(name+str(len(self.ui)),arguments=args);self.ui.append((name,args,obj));return obj
            if name=='inspectModeLabel':return 'inspectModeLabel('+str(args[0])+')'
            if name+desc in METHODS:return self.run(name+desc,args)
        if owner.endswith('/EffectiveConfiguration'):
            return self.glass if name=='glassBreakingEnabled' else self.server if name=='usesServerConfiguration' else self.cfg
        if owner.endswith('/Component'):
            return ('tr' if name=='translatable' else 'lit')+'('+','.join(map(str,args))+')'
        if owner.endswith('/Tooltip') and name=='create':return 'tooltip('+str(args[0])+')'
        if name.startswith('set') and isinstance(receiver,Obj):receiver.fields[name]=args;return None
        if name=='append':return str(receiver)+'+'+str(args[0])
        if owner=='java/lang/Math':return min(args) if name=='min' else max(args) if name=='max' else None
        if name=='clear':receiver.clear();return None
        if name=='size':return len(receiver)
        if name=='get' and isinstance(receiver,list):return receiver[args[0]]
        if name=='iterator':return iter(receiver)
        if name=='hasNext':
            if not isinstance(receiver,Obj):raise ValueError('iterator wrapping needed')
        if name=='getName':return receiver.fields['name']
        if name=='getTranslatedKeyMessage':return 'boundKey('+str(receiver)+')'
        if name=='getDefaultKey':return Obj('defaultKey')
        if name=='isDefault':return True
        if name=='equals':return receiver==args[0]
        if name=='values':return self.medical if owner.endswith('MedicalItemType') else [Obj('HIGH'),Obj('LOW')]
        if owner.endswith('/WeaponDefinition'):
            return Obj('animationSettings') if result.endswith('/WeaponAnimationSettings;') else receiver.fields.get(name,'weaponName('+str(receiver)+')')
        if owner.endswith('/WeaponAnimationSettings') and name=='clips':return {'equip_special':True}if self.special else {}
        if name=='containsKey' and isinstance(receiver,dict):return args[0] in receiver
        if owner.endswith('/MedicalItemType'):return receiver.fields.get(name,'medical('+str(receiver)+')')
        if owner.endswith('/ModConfiguration'):
            if result in ['D','F']:return 1.0
            if result=='I':return 80
            if result=='Z':return True
            if result.endswith('/InspectSelection;'):return Obj('InspectSelection')
            return Obj('configuration.'+name)
        if owner.endswith('/InspectSelection'):return receiver.fields.get('constructor',[self.enums.setdefault('InspectMode.'+self.mode,Obj('InspectMode.'+self.mode)),0.5])[1 if name=='specialProbability'else 0]
        if '/CycleButton' in owner:
            if name in ['builder','onOffBuilder']:return Obj('CycleBuilder',initial=args)
            if name.startswith('with'):receiver.fields[name]=args;return receiver
            if name=='create':
                obj=Obj('Cycle'+str(len(self.ui)),arguments=args,settings=receiver.fields);self.ui.append(('CycleButton',args,obj));return obj
        if name=='addRenderableWidget':return args[0]
        if name=='valueOf':return args[0]
        if name=='name':return receiver.name
        if name=='toLowerCase':return str(receiver).lower()
        raise ValueError(f'Unsupported call {owner}.{name}{desc} receiver={receiver} args={args}')
    def run(self,method='init()V',arguments=None):
        ins=METHODS[method];stack=[];local={0:self.this};pc=0;steps=0
        if arguments is not None:
            types,_=signature(method[method.index('('):]);slot=1
            for ty,value in zip(types,arguments):local[slot]=value;slot+=2 if ty in ['J','D']else 1
        def pop():return stack.pop()
        while pc<len(ins):
            n=ins[pc];op=n['op'];pc+=1;steps+=1
            if steps>100000:raise ValueError('loop limit')
            if op<0 or op==0:continue
            if op==1:stack.append(None)
            elif 2<=op<=8:stack.append(op-3)
            elif op in [9,10]:stack.append(op-9)
            elif 11<=op<=15:stack.append(float(op-(11 if op<14 else 14)))
            elif op in [16,17,18]:stack.append(n['value'])
            elif 21<=op<=25:stack.append(local[n['var']])
            elif 54<=op<=58:local[n['var']]=pop()
            elif op==87:pop()
            elif op==88:
                a=pop()
                if not isinstance(a,float):pop()
            elif op==89:stack.append(stack[-1])
            elif op==90:a=pop();b=pop();stack.extend([a,b,a])
            elif op==92:
                a=pop()
                if isinstance(a,float):stack.extend([a,a])
                else:b=pop();stack.extend([b,a,b,a])
            elif op==93:
                a=pop();b=pop()
                if isinstance(a,float):stack.extend([a,b,a])
                else:c=pop();stack.extend([b,a,c,b,a])
            elif op==95:a=pop();b=pop();stack.extend([a,b])
            elif op in [96,97,98,99,100,101,102,103,104,105,106,107,108,109,110,111,112,113,114,115]:
                b=pop();a=pop();kind=(op-96)//4
                stack.append(a+b if kind==0 else a-b if kind==1 else a*b if kind==2 else (a//b if op==108 else a/b) if kind==3 else a%b)
            elif op==132:local[n['var']]+=n['increment']
            elif op in [133,134,135,136,137,138,139,140,141,142,143,144,145,146,147]:
                a=pop();stack.append(float(a) if op in [134,135,137,138,141,144] else int(a))
            elif 153<=op<=158:
                a=pop();yes=[a==0,a!=0,a<0,a>=0,a>0,a<=0][op-153]
                if yes:pc=n['target']
            elif 159<=op<=166:
                b=pop();a=pop();yes=(a==b if op in [159,165] else a!=b if op in [160,166] else a<b if op==161 else a>=b if op==162 else a>b if op==163 else a<=b)
                if yes:pc=n['target']
            elif op==167:pc=n['target']
            elif op==170:
                a=pop();pc=n['targets'][a-n['min']] if n['min']<=a<=n['max'] else n['default']
            elif 172<=op<=176:return pop()
            elif op==177:break
            elif op==178:
                name=n['name'];owner=n['owner']
                if name=='weapons':value=self.weapons
                elif name=='configuration':value=self.cfg
                elif name=='TAB_NAMES':value=['keys','medical','equip','render','gameplay']
                else:
                    key=owner.split('/')[-1]+'.'+name;value=self.enums.setdefault(key,Obj(key))
                stack.append(value)
            elif op==180:
                obj=pop();stack.append(obj.fields[n['name']])
            elif op==181:
                value=pop();obj=pop();obj.fields[n['name']]=value
            elif op in [182,183,184,185]:
                types,result=signature(n['desc']);args=[pop() for _ in types][::-1];receiver=None if op==184 else pop()
                out=self.call(n['owner'],n['name'],n['desc'],receiver,args)
                if result!='V':stack.append(out)
            elif op==186:
                types,result=signature(n['desc']);args=[pop() for _ in types][::-1]
                if 'lambda'in n:out=Obj(n['lambda'].split('.')[-1],captures=args)
                else:
                    out=n['recipe']
                    for a in args:out=out.replace('{arg}',str(a),1)
                stack.append(out)
            elif op==187:stack.append(Obj(n['type'].split('/')[-1]))
            elif op==189:stack.append([None]*pop())
            elif op==190:stack.append(len(pop()))
            elif op==192:pass
            elif op==50:i=pop();a=pop();stack.append(a[i])
            elif op==83:v=pop();i=pop();a=pop();a[i]=v
            elif op in [198,199]:
                a=pop()
                if (a is None)==(op==198):pc=n['target']
            else:raise ValueError(f'Unsupported opcode {op} at {pc-1} {n}')
        return self.ui

if __name__=='__main__':
    for tab in range(5):
        trace=Trace(tab)
        print('TAB',tab)
        for kind,args,obj in trace.run():print(kind,args,obj.fields)
