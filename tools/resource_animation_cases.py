"""Reproducible fixture differential cases for five recovered animation classes."""
import json, random
from pathlib import Path
from resource_animation_diff import *

REPORT=BASE/'verification.json'
covered={};edges={};totals={}

def compare(group,owner,setup,actions):
    a,vma=run_case('original',owner,setup,actions)
    b,vmb=run_case('source',owner,setup,actions)
    if a!=b:
        (BASE/'difference.json').write_text(json.dumps({'group':group,'owner':owner,'original':a,'source':b},indent=2,ensure_ascii=False),'utf-8')
        raise AssertionError(group+' differs; see difference.json')
    totals[group]=totals.get(group,0)+len(a['out'])
    for version,vm in [('original',vma),('source',vmb)]:
        covered.setdefault(version,set()).update(vm.covered)
        edges.setdefault(version,set()).update(vm.edges)

def weapon():
    return Obj('blockdelta/common/weapon/WeaponDefinition',defaultForm='w01',weaponId='w01',animationSettings=settings(),gameplay=Obj('Gameplay',equipTime=.6,attacks=[Obj('Attack'),Obj('Attack')]))

def weapon_cases():
    for seed in range(25):
        def actions(vm,o):
            r=random.Random(127+seed);time=0
            for i in range(35):
                time+=r.choice([0,.01,.1,.3,.5,1.0])
                name=r.choice(['sample','requestAttack','requestInspect','requestEquip','isAttackReady','cancelAttack','scheduleAttack','finishCurrentClip','equipProgress','beginFinishTransition','isFinishing','isBusy','clearBufferedInput'])
                args=[]if name in ['isFinishing','clearBufferedInput']else [time,r.choice([True,False])]if name in ['requestInspect','requestEquip']else [time,r.choice([-.1,0,.2,1,float('nan')])]if name=='scheduleAttack'else [time]
                yield name,args
        compare('weapon_random','WeaponAnimationController',lambda vm,o:vm.invoke(o,'<init>',[settings()]),actions)

def server_cases():
    for seed in range(40):
        def actions(vm,o):
            r=random.Random(551+seed);w=weapon();level=Obj('Level');time=0
            for i in range(30):
                time+=r.choice([0,.01,.1,.7,1.1,3])
                name=r.choice(['updateEquippedWeapon','requestAnimation','beginAttackStage','synchronizedState','update','enabled','revision'])
                if name=='updateEquippedWeapon':args=[r.choice([w,None]),r.choice(['default','angel']),r.choice(['instance',None]),bool(r.randrange(2)),level,bool(r.randrange(2)),time]
                elif name=='requestAnimation':args=[bool(r.randrange(2)),r.choice(['w01','bad','']),bool(r.randrange(2)),r.choice(['','punch','equip','inspect','inspect_special','attack1','bad']),Long(r.randrange(-1,20)),time]
                elif name=='beginAttackStage':args=[r.randrange(-1,4),time]
                elif name=='synchronizedState':args=['player','overworld',time]
                elif name=='update':args=[time]
                else:args=[]
                yield name,args
        compare('server_random','ServerAnimationController',lambda vm,o:vm.invoke(o,'<init>',[Obj('LongSupplier'),Obj('ClipDurationProvider')]),actions)

def remote_cases():
    for seed in range(60):
        def actions(vm,o):
            r=random.Random(8401+seed);level=Obj('Level');w=weapon();med=make('MedicalItemType',itemId='medical_box',healAmount=80);time=0
            yield 'removePlayer',[level,'overworld']
            for i in range(30):
                time+=r.choice([0,.01,.1,.7,1.1,3])
                name=r.choice(['applySynchronizedState','updatePlayerState','setPlayerAnimation','removePlayer','retainPlayers'])
                if name=='applySynchronizedState':args=[Obj('PlayerAnimationState',player='player',dimension=r.choice(['overworld','nether']),enabled=bool(r.randrange(2)),weapon=r.choice(['w01','']),form=r.choice(['default','angel']),clip=r.choice(['idle','equip','attack1','punch']),offhand=bool(r.randrange(2)),revision=Long(r.randrange(0,20)),elapsed=r.choice([0,.2,1.2])),time]
                elif name=='updatePlayerState':args=['player',make('LocomotionInput',prone=bool(r.randrange(2))),r.choice([w,None]),r.choice(['default','angel']),bool(r.randrange(2)),bool(r.randrange(2)),bool(r.randrange(2)),time,r.choice([med,None]),bool(r.randrange(2)),r.choice([0,.1,.6,1.1,3.0]),r.choice([0,5,20,80])]
                elif name=='setPlayerAnimation':args=['player',r.choice(['w01','']),r.choice(['default','angel']),bool(r.randrange(2)),r.choice(['idle','attack1','punch']),time]
                elif name=='removePlayer':args=[r.choice([level,None]),r.choice(['overworld','nether'])]
                else:args=[r.choice([['player'],[]])]
                yield name,args
        compare('remote_random','RemoteAnimationRegistry',lambda vm,o:vm.invoke(o,'<init>',[Obj('IntSupplier',value=2)]),actions)

def client_cases():
    for seed in range(60):
        def setup(vm,o):
            input_=Obj('PlayerInputState',player=Obj('Player'),selectedSlot=0,mainHand='w01',offHand='',time=0.0,inWorld=True,screenOpen=False,usingItem=False,spectator=False,inspectDown=False,horizontalSpeed=0.0,sprinting=False,prone=False,swimming=False,forward=0.0,strafe=0.0,vertical=0.0,canAnimate=True)
            vm.invoke(o,'<init>',[Obj('blockdelta/client/sound/AnimationEnvironment',input=input_,currentPlayer=Obj('Level'),equipDown=True)])
            vm.statics['fixture.weaponById']={'w01':weapon()}
        def actions(vm,o):
            r=random.Random(4210+seed);time=0
            for i in range(35):
                time+=r.choice([0,.01,.1,.3,.5,1.0]);inp=o.fields['environment'].fields['input']
                inp.fields.update(time=time,selectedSlot=r.randrange(3),mainHand=r.choice(['w01','']),canAnimate=bool(r.randrange(2)),screenOpen=bool(r.randrange(2)),usingItem=bool(r.randrange(2)),spectator=bool(r.randrange(2)),inspectDown=bool(r.randrange(2)))
                o.fields['environment'].fields['equipDown']=bool(r.randrange(2))
                name=r.choice(['reset','cancelInspect','hasActiveWeapon','applyAttackResponse','equipProgress','suppressVanillaAttack','selectedForm','animationTime','attack','sampleWeapon','sampleCamera'])
                if name=='applyAttackResponse':args=[Long(r.randrange(-1,4)),bool(r.randrange(2)),r.choice([-.1,0,.2,20,float('nan')])]
                elif name=='selectedForm':args=[bool(r.randrange(2)),r.choice(['w01','bad'])]
                elif name=='sampleWeapon':args=[bool(r.randrange(2)),r.choice(['w01','bad']),time]
                elif name=='sampleCamera':args=[time]
                else:args=[]
                yield name,args
        compare('client_random','ClientAnimationController',setup,actions)

def main():
    weapon_cases();server_cases();remote_cases();client_cases()
    report={'status':'passed','actions':totals,'methods':{v:sorted(values)for v,values in covered.items()},'branchOutcomes':{v:len(values)for v,values in edges.items()},'scope':'Offline instruction interpretation with deterministic external fixtures; not a Minecraft runtime or native-payload execution test.'}
    REPORT.write_text(json.dumps(report,indent=2,ensure_ascii=False),'utf-8')
    print(json.dumps({'status':report['status'],'actions':totals,'methodCounts':{v:len(values)for v,values in covered.items()},'branchOutcomes':report['branchOutcomes']}))

if __name__=='__main__':main()
