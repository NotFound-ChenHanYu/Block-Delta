"""Evidence-based member naming; inspect unresolved members instead of inventing numeric names."""
import collections
import json
import pathlib
import re

ROOT=pathlib.Path(__file__).resolve().parents[1]
OUT=ROOT/'analysis/java'
classes=json.loads((OUT/'member-hints.json').read_text(encoding='utf-8'))
cm={s.split('\t')[0]:s.split('\t')[1] for s in (OUT/'class-mappings.tsv').read_text(encoding='utf-8').splitlines()[1:]}
by_name={c['name']:c for c in classes}
by_short={c['name'].rsplit('/',1)[-1]:c for c in classes}
members={}
def obf(name):return bool(name) and set(name)<=set('iIlL1')
def record(kind,c,original,desc,readable,evidence):
    key=(kind,c['name'],original,desc)
    members[key]=(readable,evidence)
def method(cls,lines):
    c=by_short[cls]
    for line in lines.strip().splitlines():
        old,new=line.split()
        matches=[m for m in c['methods'] if m['name']==old]
        assert matches,(cls,old)
        for m in matches:record('METHOD',c,old,m['desc'],new,'Manual semantic analysis of descriptor, callers and method body')
def field(cls,lines):
    c=by_short[cls]
    for line in lines.strip().splitlines():
        old,new=line.split();matches=[f for f in c['fields'] if f['name']==old]
        assert len(matches)==1,(cls,old)
        record('FIELD',c,old,matches[0]['desc'],new,'Manual semantic analysis of field use')

method('IIIIL1l1IL1lll1i111l','''
iliiLlILiiIlll1Lliii onCarriedItemChanged
ll1iilL11l1LII11IIIi protectCreativeWeaponSlot
lLLI1IlLl1I1I1111iil protectOffhandSwap
iIlI1l1lLLlliilLlIli onPlayerAction
''')
method('IIlIli1iliIIiiliiiL1','''
Ill1I1li1l11iIIi1II1 hideFirstPersonArms
ILl1I1Ii1liIiiIlil1l updateWeaponRenderState
iIiILi1l1llli1I1llIL addWeaponRenderLayer
IllIiLiII1IL1lILl1LI adjustSwimAmount
''')
method('IIlLLIiLi1I1l1lLi111','''
iIi1iLlilLL1ILiI11li renderDeformedArmor
''')
method('IIliIIlI1LllLi1IL1li','''
IIiiiIlLIllLLi1i1l1l renderCustomArmorModel
''')
method('IilliL1LiLLl1IiLillL','''
ILl1iiIIILL1L1l1I1lL blockdeltaWeaponRenderState
llLl1llLIlILiI1LliiI setBlockdeltaWeaponRenderState
''')
method('IliIiililIIlLL1ILlII','''
ILI1L11llIliIlliLII1 applyEnvironmentOnPlay
l1iIIiiLllllIL1lLiLl updateChannelEnvironment
l1ILlLlLlLilIliILILI applySoundEnvironment
iLl11L1LI1Illl1llI1L pauseEnvironmentalSounds
''')
method('IllIILIlLll1IL1l1il1','''
l1LILilL1Ll1i1Iiil1l showDisclaimer
''')
method('IlliilLLIilL11iiIiiL','''
IL1IiIL1LI1ILLlLliiI handleWeaponAttack
lIi1IILIlLIl1lILLiiI suppressWeaponBlockBreaking
''')
method('i1IIiL1LilliiIiI1Ll1','''
IIIiLLliLIiiiii1lLIl wrapProtectedPack
''')
method('i1lIliLiLLiLIlllll1L','''
iIL1lIllIL1LLLIiIIIi updateWeaponState
ilLLi1llLIilLIliiIil handleWeaponMeleeDamage
''')
method('iL11I11LiL11iilLLLiL','''
iIi1lL1lILiII1IL1I11 protectWeaponInventoryAction
''')
method('ii1I1LL11IlLLiLiiii1','''
ILl1liL1lliiLLLil1Li applyPartTransform
lLLL11IiLlIIllliLiLl applyWeaponPose
iLI1iLiiillILL1IIll1 restorePoseOverride
iLii1lLL1ILILlIilllL applyWeaponHandTransform
''')
method('iiIIII1liIllIILiLI11','''
i1ILliL1LL1iIiliiIl1 hideAttackIndicator
lIlL1LIL11llliilliLi renderWeaponHud
iilili1IIl1I1lil1lII renderWeaponCrosshair
''')
method('iiLill1LLIil1lLlil1L','''
IILILL1LllL1IILiLiil wrapShaderPack
''')
method('lIiL1iilLLIilIi11Il1','''
lLI11l1IL1iIIiIl1I1l releaseEnvironmentalEffects
''')
method('liI1LiLiLIi11lI11LL1','''
IILLiLLiii1IliLiLIiL applyEnvironment
ilI1111IIIIill1lILii releaseEnvironmentalEffects
''')

method('I111LIL1I11II1lIiIIi','''
iiIl1lLlLILiilIiilLi weaponRenderType
IL1I1iiILL1Iiiiii1Ll screenRenderType
ILLL1LiLiiii1IiLlil1 createRenderSetup
lIiIL1lLlI1Ll1liiIiI weaponRenderType
ILlil11i1IlilLlllI1l materialRenderType
lIIIL1L1IL1lllLLiLLL usesShaderPack
iLIllLLi11lIlLLLiI11 screenRenderType
IlLIIIlliLIiIIil1il1 screenRenderType
i1Il1IIi1LlI1iILLlli createMaterialRenderType
i1iIIii1lLLLlLl11LLi textureIdentifier
ILLlI1ii1Li1IILl11i1 bindTexture
l11LL1Li1L1liliii1Ii materialRenderType
''')
method('I1IlIl1L1li1L1LlLiIL','''
Il1lliLIil1lLI1I1lli interpolate
lL11I1iI11i1Li1i1liI toMatrix
''')
method('I1LILl111L1LL1Li1ILL','''
ililLLiLilL1lIii11lL sampleHandPose
ilililII1i1LilLI1Ll1 sampleWeapon
iiIiIliiIIiL1L1IIiLI meshesForClip
l1IilliiIlLilliIIiLl sampleBonePose
iiII1l1lIlILl1ilL1Il sampleHandPose
l1ILLLLiIL111LlliIiL solveArm
IiiiiILLI1IIi11I11ii blendHandPoses
lliilL11iiiILI1LlLil blendBoneMatrices
iI11iL11ILLLi111ILLL composeHandPoses
Ill1I11liiLILLLiIiIi blendArmMatrices
iLll1liIIiLiIL1IiLLl composeArmMatrices
I1IIIll1iLLlIIlIlIIl interpolateMatrix
i11iiLlILLili1LliiIi sampleBlendedHands
i1II1i1I11LILII1i11I meshesForForm
lLlLil11lLlLIIl1l1l1 defaultMeshes
i1ILLilIIl1lLLlI11l1 sampleWeaponBones
lIiIL1LlILiI1I1IIIil sampleCamera
iilLIiLli11Lii1iii1i sampleWeaponForForm
''')
method('IIi11lL11IilLIilLLil','''
IlilLiiLiLlLLIiII1L1 configuration
I1IllLlLL1Iii11Ii1lL glassBreakingEnabled
''')
method('ILIiiILLlILLIlli1iil','''
lllili1LliIl1LI1iLlI accept
ILiIilLLIi11lIiIIlI1 isAccepted
IL1lili1LiiiLi1ililL initialize
''')
method('Il1ILii1LlilIiL1iil1','''
I1LLILLiI1Ii1iiLL1i1 copy
''')
method('IlLlILIi1il11LiilILl','''
IilIl1liliIiI1ilIlIl boneCount
lIlLIlIIILiLLl1LIIIL boneMatrix
ILiLIiIiIiiIL1iIliIl setBoneTransform
''')
method('Illl1IilLliL1lLiL11l','''
iLL1LIL1l1LLLiI1IiI1 shouldBlockInventoryClick
iiIl11ii1IL1IlLlLILl shouldBlockSlotChange
iili1L1l1Ll1iLILiiLI isProtectedWeapon
li1iLI1ll1Lll1lll1lL synchronizeInventory
''')
method('i1IlillLiLiiI11iLlil','''
lILLLIII1IIlLLi11iIl applyConfiguration
ilLil1lll1IIilI1IIIL effectiveConfiguration
iLIliil1iiI1iiLLlllI configuration
ILiLL11i1iLi11lI1Iil defaults
ILLIILLil1Il1iI1Ilil load
illLlllL1IiI11Li1Iil initialize
l1iiILILiLlL11ILi1IL save
''')
method('i1iI1Ii1il1Ili1l1lIi','''
IiLlIii1liLlLlIi1lIl assetsForForm
i1lLLl1I1L1L1L1il1IL materialForMesh
IIlILL11lIIIIi1LllII meshesForForm
IL1l1IiiiiIiLlill1ii displayForm
i1i1lLIlLlLlIillilL1 defaultForm
i1IIi11llLLIl1il11L1 defaultAssets
iLlLIL1LLi1ilLllLL11 forms
iiIL1LILiLlLL1IIlil1 materials
iLLlLiII1IiIIi11ll1i animationForForm
IliIiLlIlILlIi1lIIl1 formAliases
ILLi1IllLiLLlL1ilLil loadAssets
IiI1iIli1i1LLLI1111L resolveForm
i1I11iillLi1ILLlILi1 displayName
lLL11IIIlLlL1i1i1Iil animationClips
IiiillIiII1Ilill1I1i animationSettings
lilL1l1IllliLiIIL1il resolveClip
ILLLII11L1li1IIIl1IL gameplay
ILL1I1lIlI1llLLLllIi soundEvents
lILIlLLiiII1IiI1iili resourceRoot
IlLiIiiLLiLI1il1Llii soundForClip
IILLili1ILLili1l1lII materialBindingsForForm
IlilI1LiIl1lLlLiilII itemIdentifier
l1lli111Ii1i1IL1iil1 weaponIndex
iL1Li1ilLlL1i1lIIlIl gameplayForForm
l1llliLIiii11i1lilI1 openResource
lLllIl1IlLiiLII11Lil weaponId
''')
method('iI1llLLLll1I11iLLLLL','''
ILLI1lil11Ili11LIiiI boneCount
IIllL1LI1LiLILL1IL1l boundsMin
IlIIL1lIliIliiIl11il boundsMax
l1LIlliLilIii11L1IlL parentBone
ILIIIlLIilLIIIlL1I1i meshes
lliiLi1I1L11L1iIlil1 boneParents
illLiliL1LLLlLiLL1Ii alternateMeshes
lII1LiIlI1lIL1l1LL1L boneName
''')
method('iIIIIl1i1IIIii1L1iii','''
i1I1IliI1iLliIiiILi1 extractLimbMeshes
iiILIiiIIlLiI1ILlLii extractDefaultLimbMeshes
IiLiiiILI1lLlI1L1LLL extractLimbMeshes
iiLIi1ii1L1ii1liiIII splitLimbMeshes
''')
method('iILii1LIllllIlil1iIL','''
iIiiLi1Illi11I11IliI appendWeaponTooltip
''')
method('iLiiL11lLilI1ilIliLl','''
i1i1lIIILliiLIL11LI1 skinMeshes
ll1LiiiIil1II1Iii11l skinPrimaryMeshes
lilIllIiiLLi1LLiii1l skinAlternateMeshes
l1iLI1L1IL1i1iiLliLi createSkinningContext
''')
method('iiI1lI1ii1LIilLiIl1L','''
lIi1iiLI1lLLI1ILlIil accept
lli1I1liI1111lilL111 expireBefore
''')
method('iliIliI1LilILiI11lI1','''
i11lLilLiLlIIiii1111 weapons
ilil1IiI1lIli1IILLIi findWeapon
''')
method('l1ilLLL1i11IiIiLLlLL','''
I1ILiLiI1LllLLiiI1iI sample
''')
method('l1lLL1i111IlilIIiLLI','''
llLllIlLiIiiIi1iLLiI emitDefaultUniforms
ILlI1LiiI11I1lllIiLi collectVectorUniforms
iIli1LLLiLIiIiIIL11I emitColorUniform
IiiIlII1lIlI1IIILl1L scalarUniformValues
iIi1L1111iIiilI1IiiI emitMaterialUniforms
liLilIi1lIlIlILILlll vectorUniformValues
''')
method('lIlLiLLlIli1lilLL1Ll','''
lLIIL1lIlILIiLI1IliL getOrLoad
iiL11ILL1LlILlL1lI11 clear
''')
method('lLIIiILLil11iII1ilii','''
i1I1IlLi1iLLI1LIIl11 renderHud
i1iIlLiIilI1iiI11ilL renderCrosshair
''')
method('lLiILLiLLI1IIilLiil1','''
II11ILIlL11LLlIi1l11 usesServerConfiguration
llllIiliLI1iIi1ll1l1 glassBreakingEnabled
i1li1lill1ilII1LIlli isClientConfigured
IiIL1l1Ii1LIilI1Il11 configuration
''')
method('liL11iliLiiI1LLLilLi','''
iIlIli1IiiL11liIlLLL allProfiles
IiLill1III11l11ll1Ll parseProfile
lLiL1iLiIli11l1LL1lI profileForForm
IIlLillLi1lIIii11I1i profile
ILI1LllL1iliIiL11Iii loadProfiles
''')
method('liLLILililLl1li1L1Ll','''
Il1llllIIIILl1ill1Il reset
i1IIl11LL1IllII1i11I setListenerPosition
''')
method('liLi1L1lI1I1IlI11LLI','''
lLLl11Il11llL1ILIILl instance
''')
method('lili111lLLLilIli1L1i','''
IliIliLlL1Ili1IL11Ll isInWorld
IilI1li1iLllL1iiLiii camera
ILLliLIiiLll1IlI1LLi setScreen
lii1LiILIil1iIILiLil isScreenOpen
IliLilLILilIILLliI1l showMessage
''')
method('llIl1lLLLLLiIl1li1Ll','''
l1I11iLIllIiiiIl1l1l synchronizeItem
''')
method('lllII1IilILi1lilliiL','''
iILlIIillI1liilIl1Il indices
Ii1lIIiIIL1l1l1ii1li positions
IILilL1ilLL1i1LI1I1i create
iIL1lLLIlL11LiLIli11 normals
lillLI1I1I1LiIIll1lL material
lL11lLiLlIiIILLillll emitVertex
llILI1IIiiilIlllLiII textureCoordinates
l1lLILil1iI11iiL1LLI emitVertices
''')
method('iLiILiLIl1ll1llIllil','''
IILLiLLiii1IliLiLIiL applyEnvironment
''')
method('I11LIiliLLillilLilII','''
iLI1iLiiillILL1IIll1 restorePoseOverride
''')
method('li1IL1IlllLIIIiII1LI','''
ILl1iiIIILL1L1l1I1lL blockdeltaWeaponRenderState
llLl1llLIlILiI1LliiI setBlockdeltaWeaponRenderState
''')
def lower(name):return name[:1].lower()+name[1:]
def upper(name):return name[:1].upper()+name[1:]
TYPE_NAMES={
 'WeaponDefinition':'weapon','WeaponAssets':'assets','WeaponAnimationSettings':'animationSettings',
 'AnimationSnapshot':'snapshot','ClientAnimationController':'animationController','FirstPersonHandPose':'handPose',
 'BonePose':'bonePose','PlayerPose':'playerPose','SkeletonMeshData':'meshData','SkeletonBone':'bone',
 'MeshLevelOfDetail':'levelOfDetail','MaterialLibrary':'materialLibrary','MaterialProperties':'material',
 'WeaponGameplayDefinition':'gameplay','CameraPose':'cameraPose','MedicalItemType':'medicalItem',
 'PlayerAnimationLibrary':'animationLibrary','OpenAlEnvironmentalEffects':'environmentalEffects',
 'RenderQuality':'renderQuality','ResourceByteCache':'resourceCache','ProtectedResources':'resources',
 'ModConfiguration':'configuration','WeaponInputController':'weaponInput','PropPoseSnapshot':'propPoses',
 'InputRepeatGate':'inputGate','WeaponSpecialModelRenderer':'renderer','MedicalSpecialModelRenderer':'renderer',
 'ItemIdentityAdapter':'identityAdapter','RequestReplayWindow':'replayWindow','MaterialHistory':'materialHistory',
 'PlayerWeaponRenderState':'weaponRenderState','ModelRenderProperties':'renderProperties',
 'ClipTransition':'transition','TwoBoneIkSolution':'ikSolution','LocomotionInput':'locomotion',
 'ShaderPackReflection':'shaderApi','MaterialEffect':'effect','MaterialTextureKind':'textureKind',
 'WeaponAnimationController':'weaponAnimation','FirstPersonClipPlayer':'clipPlayer',
 'AnimationEnvironment':'environment','SkeletonPoseArrays':'poseArrays','RenderMesh':'mesh',
 'MountedBonePose':'mountedPose','EquippedItemState':'equippedItem','TimedSequenceSound':'sequenceSound',
 'RemoteAnimationState':'remoteAnimation','BoneTransform':'boneTransform','PipelinePair':'pipelines',
 'PackResources':'delegate','ResourceProvider':'resourceProvider','ItemModel':'delegate',
 'KeyMapping':'keyBinding','Vector3f':'vector','Quaternionf':'rotation','Matrix4f':'matrix',
 'Matrix4fc':'transform','Vector3fc':'vector','JsonObject':'json','StreamCodec':'STREAM_CODEC',
 'CustomPacketPayload$Type':'TYPE','Screen':'parentScreen','Path':'path','Gson':'gson',
}
CRYPTO_FIELDS={'i1lLlLiLi1ll1Ii1LLi1','lI1iIlL1ilIiIiI1lliL','lll1llLlLLiiiiiL1i1L','IiIIiillLI1Ii1iIII1I','iiIliiLiIllILiLl1ILl','iii1I1lilIl1LI1IliiL','li11l1iLilI1Llil1L1l'}
def type_words(signature):
    # Strip generic/array syntax after extracting each reference type.
    types=re.findall(r'L([^;<]+)',signature)
    names=[]
    for t in types:
        value=cm.get(t,t).rsplit('/',1)[-1]
        names.append(value)
    return names

def field_type_name(f):
    types=type_words(f.get('signature') or f['desc'])
    if not types:return None
    outer=types[0]
    if outer in ['Map','Set','List','ArrayList','ConcurrentHashMap','WeakHashMap','IdentityHashMap']:
        values=[x for x in types[1:] if x not in ['String','Object','Integer','Long','Double','Float','Boolean','Map','Set','List']]
        if not values:return None
        val=TYPE_NAMES.get(values[-1],lower(values[-1].replace('$','')))
        if outer in ['Set','List','ArrayList']:return val+'s'
        return val+'By'+(types[1] if len(types)>1 and types[1] not in ['String','Object'] else 'Name')
    if outer in ['Supplier','IntSupplier','LongSupplier','BooleanSupplier','Function','BiFunction','Consumer','BiConsumer']:
        if len(types)>1:return TYPE_NAMES.get(types[-1],lower(types[-1].replace('$','')))+'Supplier'
        return None
    if outer in ['String','Object','Integer','Long','Double','Float','Boolean']:return None
    name=TYPE_NAMES.get(outer,lower(outer.replace('$','')))
    if f['desc'].startswith('['):name+='s'
    return name

def automatic_fields():
    for c in classes:
        if c['name'].startswith(('dev/jnic/','IiLIL')):continue
        candidates=collections.defaultdict(list)
        occupied={f['name'] for f in c['fields'] if not obf(f['name'])}
        occupied.update(v[0] for k,v in members.items() if k[:2]==('FIELD',c['name']))
        for f in c['fields']:
            if not obf(f['name']) or f['access']&4096 or f['name'] in CRYPTO_FIELDS:continue
            if ('FIELD',c['name'],f['name'],f['desc']) in members:continue
            proposed=field_type_name(f)
            if proposed:candidates[proposed].append(f)
        for proposed,fs in candidates.items():
            if len(fs)==1 and proposed not in occupied:
                f=fs[0];record('FIELD',c,f['name'],f['desc'],proposed,'Unique declared reference type/generic value type identifies field role')

def field_key(ref):
    owner_name,desc=ref.split(':',1);owner,name=owner_name.rsplit('.',1)
    return ('FIELD',owner,name,desc)

def transparent_body(m,depth=0):
    reads=list(m['reads']);writes=list(m['writes']);calls=[]
    if depth>3:return reads,writes,m['calls']
    for call in m['calls']:
        match=re.match(r'^([^\.]+)\.([^\(]+)(\(.*)$',call)
        target=None
        if match and match[1] in by_name:
            target=next((x for x in by_name[match[1]]['methods'] if x['name']==match[2] and x['desc']==match[3]),None)
        if target and target['access']&4096 and len(target['ops'])<24 and 187 not in target['ops']:
            rr,ww,cc=transparent_body(target,depth+1);reads.extend(rr);writes.extend(ww);calls.extend(cc)
        else:calls.append(call)
    return reads,writes,calls

def automatic_accessors():
    for c in classes:
        if c['name'].startswith(('dev/jnic/','IiLIL')):continue
        for m in c['methods']:
            if not obf(m['name']) or m['access']&4096:continue
            key=('METHOD',c['name'],m['name'],m['desc'])
            allreads,allwrites,calls=transparent_body(m)
            ownreads=list(dict.fromkeys(r for r in allreads if r.startswith(c['name']+'.') and r.rsplit('.',1)[-1].split(':')[0] not in CRYPTO_FIELDS))
            ownwrites=list(dict.fromkeys(r for r in allwrites if r.startswith(c['name']+'.') and r.rsplit('.',1)[-1].split(':')[0] not in CRYPTO_FIELDS))
            # A manually named zero-argument getter gives its backing field a semantic name.
            if key in members and len(ownreads)==1 and not ownwrites and not calls and m['desc'].startswith('()'):
                fkey=field_key(ownreads[0]);fread=fkey[2]
                if obf(fread):
                    mn=members[key][0]
                    if mn.startswith('get'):mn=lower(mn[3:])
                    if mn.startswith('is') and m['desc']=='()Z':mn=lower(mn[2:])
                    members[fkey]=(mn,'Backing field returned by semantically named getter')
            if key in members:continue
            if len(m['ops'])>30 or calls:continue
            if len(ownreads)==1 and not ownwrites:
                fkey=field_key(ownreads[0]);fn=members.get(fkey,(fkey[2],''))[0]
                if obf(fn):continue
                if m['desc'].startswith('()'):
                    name=('is'+upper(fn)) if m['desc']=='()Z' else fn
                    record('METHOD',c,m['name'],m['desc'],name,'Simple field accessor')
                elif m['desc'].startswith('(I)') and fkey[3].startswith('['):
                    record('METHOD',c,m['name'],m['desc'],fn.removesuffix('s')+'At','Array element accessor')
            elif len(ownwrites)==1 and not ownreads and m['desc'].endswith(')V'):
                fkey=field_key(ownwrites[0]);fn=members.get(fkey,(fkey[2],''))[0]
                if obf(fn):continue
                record('METHOD',c,m['name'],m['desc'],'set'+upper(fn),'Simple backing field setter')

def propagate_overrides():
    changed=True
    while changed:
        changed=False
        for c in classes:
            ancestors=[by_name[n] for n in [c['super'],*c['interfaces']] if n in by_name]
            for m in c['methods']:
                if m['name'].startswith('<') or m['access']&10:continue
                key=('METHOD',c['name'],m['name'],m['desc'])
                for parent in ancestors:
                    pm=next((x for x in parent['methods'] if x['name']==m['name'] and x['desc']==m['desc']),None)
                    if pm is None:continue
                    pkey=('METHOD',parent['name'],m['name'],m['desc'])
                    source=key if key in members else pkey if pkey in members else None
                    if source:
                        for k in [key,pkey]:
                            if k not in members:
                                members[k]=(members[source][0],'Override group synchronized with declaring interface/superclass');changed=True

method('IIL1ILIiILi1ilLIi1II','''
IIlIIlIIlllLLLI1i11l translucent
l1LLIl1IlI1I1IlIliL1 maskChannel
l1I1i11IlIILlII1IiII cullFaces
il1LiI1IiIIL1LLiLiiI parameters
Ill1ILiiLL11iLl1iI1l effectName
I1iIlIIi1l1lLli1iIiI texture
lLLlI1LI1I1l1LiL1Ii1 scalar
i1I1iiL1IiiLlilIl1li objectOrEmpty
i1Ll1l1l1LllIllliL1L parameter
I1L1LlIlIliiLi11LI1l vector
iI1lLi11L1L1I1lI1ilI toJson
I11I1L1lIlLLLlilILll requireFinite
Il1il1lLLiillii1IlII integer
lLlLILi1i111IlllLIL1 booleanParameter
IILiI1LliLil1I1i111l emissive
iL1liLiiIliilIIil1LI alphaCutout
i1IIIiLiiLiLilIILlli emissiveMaskChannel
i1liiI1L1LiiLLl1lI1i vectorParameters
l1IL11ILI1LIll1Lli1L scalarParameters
llLI1i11LLlLlLILiil1 colorMaskChannel
''')
method('iiII1Llli1liLlIiLlIl','''
lIIiliLi1IIIlI1I1LIl materials
iiiilliLIIlILLlI1ILl objectOrEmpty
IL1ILLlLILiIilLLilII number
IiL1Ill1iL1IIliIlLil material
liliL11l1llliLilLi1L sampleAnimation
lL1i1IiIil11l11iiIlI sampleCurveOrDefault
iIlIliLllIL1lllIIi1I parseCurve
lIIII1111Ll1llILllLL sampleCurve
iILIL111IiLLIliii11l textOrDefault
lIiiIllI1lIL1Iil1IIi requireFinite
ILILl11IlllII1L1iLLI toJson
''')
method('I1ilIIllllliLLilLli1','''
I1iiIiliLiL1LiLlIilL bake
''')
method('I11Ii1illLi111I1Ii1I','''
I1LI111i1iLl1LlLlLIl skinnedPoint
lli11lILlLlLLilIill1 bladeSegment
iI1IIilii111iIlLiL1L materialHistory
iLLL1iiLIlllL1LlIL1i setPosition
''')
method('IIILiI11IIi1iL11I1Il','''
IlliILlLLil11LlIIiII sweepForWeapon
llil1iLILiillIIl1iIi identityTransform
llILllIL1lLliL111L1I interpolateVector
lLililiILiL1i1I1ll1L meshesForIdentity
I1LIIlLiiLIiIilIiIIL meshesForForm
iiLiiILLiILii11lIiIi parseVector
Ilii11iIiliIilii1ilL displayState
lLII1ilIiILLIll1IIiL formTransform
Il1IlIi1L1i1iLliLIlL loadBladeSweep
''')
method('I1iILIi1iil1LlLiiIII','''
IilL1i11I1iLIi1lILIi update
''')
method('I1LilLilI1lilIlIIIlL','''
lIlI11liIilliLlLLIiI update
IliIii1IIi1II1iiLIiL hasReachedEnd
iiil1iiIll1LlIi1IILl mayAccept
liiLLIL1IIil1l11i1ii remainingSeconds
''')
method('I1IL1llL1Li1iI1lllIi','''
iILlILIIiiIlI1L1llL1 updateHealing
Il1lLiIIIlIli11l1LiI updateHealingWithForm
II1iLiiLIi111lLi11IL reset
''')
method('I1Ii1LILiLiLIIilLil1','''
illl1l1lLIIIiLI1L1ll applyFormSelection
lIII1i1iiLI1iIliiiII beginFormChange
lLlLI1LliIiil1L1LIII selectedForm
IlLlIliiL1iliIiI1lLi synchronizeForm
lLLLI1LllIILiIIILLLl selectForm
iIlliIi1llIiI1lliLlL reset
''')
method('I1LLII1LlIL11LilIIl1','''
illiI1I1lLLlII11lI1I instanceId
iI1LlLlLLllilILLILLL reset
ILILiLIlI1ILIii11ll1 isActive
iLIilLLl1I1LlIIlliIL setOffhand
i11l1l1LilI1LIi1LiI1 requestId
iI1LLILilIL1ILiIIILI update
''')
method('IIIiI1llLIIILIiiillL','''
Iilll11LiilI1ii1I1ii reset
liLIiiLIlLLlIiIlL1I1 advance
Ill1i1I1L1iiILLiLLIi revision
iIii1i1il1iiIiIil1IL form
iII1Illii11iLIiLiLll pendingIndex
''')
method('IL1i1ilLlLIl1lIlII1i','''
i1iII1IIliLIiLLI1L1l matchesItem
ll1Il1IlIII111LlIlII activate
iLl1LlIl1iiiiillLLlL updateEquippedItems
i1lI1illI1LIiiL11iLi isEquipped
I1l111llIILiiL1lLIii identifyItem
lILlLlLiILliIiIiIli1 activeItemState
iILIlLIIiIL1Il1l11Il deactivate
''')
method('i1IIIl1I1i1ILIlLl1ll','''
iLiLIlIl1LI1I1LILIIL registerRuntimeFlag
''')
method('i1ILliIIIIiLILllLlil','''
iLLl1iiIil1iilLLlLI1 requireFiniteTime
llLI1IlIiiIi1lliLl1I removePlayer
lIlL111liLI1ii1llL1l setPlayerAnimation
iliLlliLLLlIIIlii111 samplePlayer
illI1ILIi1IiILl1l1il applySynchronizedState
ILllllIlLLiLIliiILL1 retainPlayers
''')
method('i1LLIl1Il1Ll11LiIll1','''
lIil1l1iI1LIi111L1LI texturePath
i1ILlLi111Ll1Ili1Iii sampleBonePose
iLliIIiIi1ILllllLIiL staticMeshes
il1LLILLLlLil11111lI displayTransform
lLLll1lIl1i111I1L1il blendPoses
liliLIlLlllI1LiliiIl forMedicalItem
lllL11lIIiI11llLl1II textureForClip
I1lilLiII1iiiIIi1iil meshesAt
lIiLiL1iII1LIIL1IlLL sampleMeshes
iLlll1LIiil1LILLiii1 normalizePath
iiLILIlii1IIlLLiillL sampleHands
l1lL1iiil11il1LLLII1 meshesForPose
iL1ill1l11I1IIII1LIl animationDuration
iiI1illIlILlI1iIli1i defaultAssets
''')
method('i1Ll1lL1liLLIilIL1il','''
lI11lLIL1111iLILIlIL isSupportedKey
''')
method('i1l1I1iIL1ILLII11LLl','''
i11i11iL1lliI1Ii1lI1 applyProneRotation
''')
method('iLi1IillIliL11l1iLIl','''
I1lli1LI1iL1l1LllIil retryAfter
llLlLLL1iLl1LL1IlLi1 requireFiniteTime
ililL1LLL1IiiIi1ILL1 attackAt
i1iLL11i1IiiLilIL1L1 requestAttack
i11LI1iILlIiLil1l1II updateDefinitions
''')
method('iiiIIiLlliIIiiil1l11','''
iLiliLI1li1il1LIlIL1 read
iILIlIlLIILLiIi1L1IL meshesForQuality
''')
method('iiiLL1i1LL11iLili11L','''
l1llIlLL1LLiiLIlLIl1 accepted
lILl11Ilili1I1Il1LLi setAccepted
lLIl1lii1ilLlllL1l1I save
liIL11lLliL1i1ll1ILl acknowledged
IiLil11II1LLlI1LliII acknowledge
''')
method('ilII1LiILIl1Ll1II11l','''
iiLiIIILLILLLIiILlil read
liL11iI11LLLiLLliIiL duration
''')
method('ilLI1ililIIlIL1iLilL','''
IIiilI111L11ill1iL1L isProne
lI1LlIiIilIllII1LILI setProne
IIll11i1Ll1iIiliLLil compatibleClasses
iIlilIliIiL1LI1LIil1 initialize
''')
method('ili1Iiiii1l1IlIi1i11','''
iIi1iIIi1lLiILilLlLi isFinite
llli1L11lLiIlIi1i1Ll estimateReverb
''')
method('iliLL1L1Ilill1ii11lL','''
IilIIiLLILIIlI1I1LLI sampleMeshes
iIlLilLliI1I1Lli11lI forWeapon
''')
method('l1iLLI1l111IlIiI1ill','''
ILILlLiILiii1Li1IL11 propSettings
Iill1iliLllLiiIlilIL sampleProps
iIiIi1iIIlilliIl11lI hasProps
i1lIilLi1Ll1lILIIl1L parseVector
IllL1i1IlLiLILLIIIi1 interpolateMatrix
l11lilIIliLIiiILliIL loadPropSettings
''')
method('lII1LLl1lI1Li1iL1ILI','''
llliiIiiIli1ILiIlLLi skin
''')
method('lL1Ll1lLIiliiill1il1','''
I1LiiLi1LLLiLl1IlLiL active
lL1LlLiiI11i1Lil1i1I colorAt
''')
method('lIlILlIili11iIl1lL11','''
llIiIii1LlIIiI1l1111 worldToLocal
lIlIlLl1i1iLilIl1iIL intersects
iII1IlIlI1l1Ill1LiLL contains
ililLililLI1LLiLIlIL collectIntersections
illILLL1IIiIIlLiiLii clipAxis
ILli1iLI1iIIiLlIIIL1 bounds
i1Ill11LLlLlIi1i11Ii localToWorld
lllLiliL1ILL11iIIlLl intersectsTriangle
ilIlillLLLIllli1ilLL intersectionPoints
''')
method('lL1lLLILIlLiI1liLlll','''
iIliIillIi1I1lLilLIi equip
ilii111LLiI1l1l1iLiL attackAt
IilliLl1ililIILllI1l retryAfter
ilLL1lLILIIi111iiI1i update
il1ILlLl1iii1LLIlLiL selectWeapon
ILLlLLiL1lI1IlIiiiii requestAttack
''')
method('lLII1LIIi1iL1IlLiLl1','''
l111LlLI11i1iiLIII1L isPartVisible
III1IIL1iliiIiiIIiII applyPartTransform
l1Ll1LLIlllILI1L1LIL adaptArmorModel
IIlILl1iIIiLl1ILiilI shouldRenderPart
''')
method('lLL11Ll1IliIliIIIiL1','''
lI1L1liL1LLiil111lLL assignEntity
illLL1LLiLL1IlIili1I isShadowPass
iLiiLilI1lLLlLl1I1Il loadShaderApi
IIlIiIl11IL1ll1l1IlI handRenderingScope
lL1iiLL1illIiILi1liL setActiveEntity
iII1IIiiI1iiL11LllI1 shadersEnabled
i11Iilll1ILlI1lIlL1i isIrisAvailable
''')
method('l1i1LLLIIL111ll1l1LL','''
i1iLi1IIliLILii11ill get
''')
method('i1i1llLiIliIiIL1L1LI','''
i1lLlLiLi1ll1Ii1LLi1 open
''') if False else None
method('lIlL1llLl11IlL1IiL1I','''
ilLLIL1l1Ii1liiIiIiL vertex
''')
method('I11111L1il11Iil1lii1','''
IIl11iliL1lLLl11lILl requireFiniteTime
li1ILIliIIiilIl11LL1 isAttackClip
iILiIlILIILIL11l11I1 normalizedProgress
ILlIlIiIlii1liL1ILL1 advanceTimeline
IL1LILiiLi1IlL1Li1Li beginFinishTransition
IL11LillL1Ii1lLllLLL playClip
Il1iilLILIliLlIII11l scheduleAttack
IIili1IIlLlilL1liiIi requestAttack
I1Ll1I11IIllLILIli1L animationSettings
iI1LlI1liiii1L1LiiII equipProgress
ili1liilL1Li11IiLLI1 cancelAttack
iiI1lIi1i11l1LLI1I1l isAttackReady
l1L1LiILIlI1L1iILi1l readAnimationSettings
IL1l1Li1Ii1IlLiLLlLi clearBufferedInput
lILLIlLlLl1liI1IlLii setIdleCameraPose
ii11L11LiliL1LILlI1i isAttackStage
IiIllLIi1L1lLiilLILl requestInspect
i11iilLILILLllLllL11 isBusy
i11L1L11ili1iiiI1iLl setAnimationSettings
iiLI11ILiIlIi1li1II1 sample
i11LllILlL1i11lILI1L clipDuration
IL11LIlLl1LL1ILIilI1 snapshotForClip
liLLLIliililil1IIIii isEquipping
iIlIIl11lLiIiIi1iL11 finishCurrentClip
iL1liili1I1LIL1lI1lI setIdleHandPose
l1IL11ILLLIiiiLlLlII requestEquip
lL1LliLLIl1Lii11lILi finiteParameter
llIi11LlLiL1LLilLiL1 isFinishing
''')
method('i1iI1Ii1il1Ili1l1lIi','''
IlL1lLlilII1I1i1IL1l remoteSoundForClip
''')
method('l1Il1Iiiii1l11IILlLI','''
I1iiIL11iIl1iLII1LII requireOwnedPose
llLLiLILl1Il1ILlii1L loadHandTracks
l1ILI1ILI11iiLLILLi1 boneMatrices
IILLi111iI1LlIlIl1IL frameInterpolation
lL1i1liI1L1iiIi1LIiL sampleHandBones
iilI1IIilLIi1LiIi1lL handTrack
Ii11ll1l111LIi1liili load
Ilil11llILI1IiIl11L1 blendTransform
I1LII1i1I1I1iII1iLIL bindPose
i11i1IIiiIii1I1IlIIl readTransform
IiiI1iliI1lIl11LIilL loadMesh
I1LlILliLlL1lIilILLl readSkeletonMesh
lLLi1lLiii1iLL1ILiIl meshBoneMatrices
IIIiLII1iiLiLILIlLL1 hasHandClip
lllILLiiLli1iIL11LIl checkedCount
Ii1lIIILiLLl1i1III11 resolveBoneFallback
iLlIiiLilll1lIIi1LLl primaryMesh
IliLILLillllL1LL1ilL loadBoneTracks
iiLILiiIii1LII1l11lL sampleHands
lI1Lll1IlLi1lIl1ILIl validateBoneFallbacks
iILLILlLlIIlI1liLI11 alternateMesh
iLILiIliiILLl1IiLliI withAliases
iiLllllI1Ii1L1LIl1iI readFiniteFloat
iLI1ILiIilLlLll1iill sampleMeshMatrices
iLL1ILli1iiI111lil1i readResource
ilILiI1i1L11i1I1ilLL hasBoneClip
IL1i1ILlliLIliLLl11L readRequiredResource
lIi1lilll1LlliI1il1I sampleBladeBones
IiLLIiiI1I1l1iIillLI resolveClip
lLl1ii1LIl1lLLiiI1il requireEndOfStream
lII1iiLLiIl1I11l1iLl hasCameraClip
l111ILlLli1li1IL1l1l validateTransforms
ll11lL1Liii11LIL11Ii openDataStream
lLIIlL1I1liLIlI1L1LI matricesFromTransforms
iiLIillllllll1l1ILl1 readFloat
IiIliiLl1iL11IIi1iIi withBoneRotations
IllI1iilLiLI1LiL11iL validateHeader
I11LIIiLIlLL1Li1l1iI interpolatePose
I1IlLLiLIlI11l11IL1L loadDefault
iL1LIlL1ilL1lLILI1iI validateCompatibleSkeletons
Iii1LlIL1lili1li1lIL requireFiniteMatrix
llllIIlL1i1IlLlllilI hasAlternateMesh
lLLL1LLiILLiIIlILIll skipBytes
IL1LlLI1I11liilIL1l1 sampleClipIntoPose
IlI1ilIi1LIIlI1LLli1 clipDuration
Il11iIliiIlL1iiIl1Li invalidResource
IILLIi1lILil1IlIll11 palmLength
lLliiIli11ILi1l1l111 samplePoseTrack
iLiIL1I1IiIIiIlLiilL blendPose
I1lIiLil1LiLlLLlLi1L skeletonParentIndices
l1iLIiLiLLiILiiili1I readPackedTransforms
l11liLLl1iI1iIiilLLi isThirdPersonClip
iiili111lIiiI1LlL1lL loadMeshParts
II1ll11iiIl1iiiLiLlL readTrackMap
Iil1LLiiilLI11L1i1L1 sampleCamera
ILLLiIl1iiIiiiiiiLii readMatrix
ll1l1LLL1iIL1liLLIlI readString
''')
method('ILiLLii11lLiLlliLI11','''
lliiiiLIILI1iLIL1LiL sampleLocomotion
ILLLi1l1ILIiLllLIlll samplePlayerPose
IIiIlL1l11l1ilI1iI1i transitionClip
iiI1I11Ll1iiLlII11L1 handOverrideWeight
I1llLLIi1L1LiLiL1LI1 isWeaponIdentifier
i11iiLILil1LLLILilIl transformFromPose
iiIliL1IL1LlILL11Il1 locomotionClip
li1LIL1LlliI11i1l11i animationTime
liILlI1LlIIii1i1IlLI medicalAnimationTime
ililL1LLiiLiIIlLlIIi requireFiniteTime
i1LilIIIIlLIi1Ll1IlI offsetIkSolution
iiiliIiILLllIiL1ilIi solveLimbIk
lllili1LiIlIiiLlIiLi handJointPosition
liLLIl11lilI1lLL1LII updateSpecialWeaponPose
iI1ILLIiiILLliiiillL postureName
ILlL11i1iLIll1l1I1Il rotationBetween
ll1lLIIiIilllIiiiIll sampleSequence
iIIiI1IliLLLl111II1I playSequence
lilll11iL1IL1lLi1IIL limbTransform
lI1iIIIiii1IiL1L1iii applyLimbSolution
II1LLLlLlLILiLIL1l11 alignHandIk
IlillL1l1I1LLiLli1ii jointRotation
IILi1ilL1III11il1lIi blendProgress
ILlLilL1I1iII1lLiLi1 buildPlayerPose
llIiIlllLil1IL1LLLIl jointPosition
lIiiLILILil1llIii1li qualifiedClip
ILIL1lLi1L1L1Ll1liiI applyPostureBlend
l1LlIii1LLLll11LIiII setAnimation
lLLLII1LiLIL1I1lLIil reset
iLi1LI11I11lllliLLil update
li1iiL11IIIlilL1liLl updateLocomotion
lLILllllli1iL1iLLl11 samplePronePose
llLl1IiLiIlI1lI1l1IL alignHandJoints
''')
method('I11llLliIii11iLiillI','''
IilllILii1I1LlLLlIIl chooseSpecial
''')
method('I1ILl11LIii11LIlILII','''
i1Il1LiliLl1LIIIiiii palmPosition
iilil1LiiL1LIil1L11l parseVector
IllL1L11ILLll1l1iiLL normalizedOrDefault
lliiLLIiLl1lll1IL1lI read
I1ilI1lLi11iillIi1ii palmLength
''')
method('II11I1IL1ililLIIlILI','''
iLlILI1iiliLLL1l1ILi sampleOffset
''')
method('IIIiLL1lli1L1I1l11L1','''
lIL1llLLiLiLIIiL1iLL sample
''')
method('IIiI1iLlL1LIlLiLiiLI','''
liiIilLLL1I11i1I1iIL skin
''')
method('IIiIil1LllliLl1lLiii','''
lIiIIli1i1lLLllL1IlL loadedChunkAt
''')
method('IIiLil111L1Li1LIiL11','''
ill1LIL1111lLiLiI1iI decode
lLil1LLiiIillLLL1iil encode
''')
method('ILIiiLLiilII11IIlli1','''
l1I1iL11iIIIl1i1I1i1 clampUnit
IiL1LLIilIIiliLLiLII materialTransform
ILiLiI11LiL1lLL1llI1 fromSkyAngles
iiI1L1IIliIILiLiII11 transform
''')
method('ILLli1II1iiIlL1Ll1lI','''
I1LI1illlLII1LiIL1IL corner
''')
method('IlIIL1Ll111IIL1LL1il','''
ilIIlIlLI1LiLl1liL11 weaponMountTransform
''')
method('IliL11L1LlilillLi1ii','''
lLI11IL1iiLlLILIIl1L neutral
''')
method('Ill1LILL1ILii1iLLILi','''
IlLiILL1L1Lil1l1Lili canAnimate
ILiiIliL1I1iiIl1llIi empty
''')
method('i1llliLl1LLiiillIili','''
IlilL1IilllLlIILllIi capture
illlIILiILLi11l1IllL restore
''')
method('iII1lLl1LlIiiILiLIlL','''
iLL1lli1L11l1iIILL11 effectUniformValues
IlilI11ili1ILi11lILI transformValues
iLIlillliIlIiLlIlLiI uniformValues
''')
method('iIIiIiiiLLII1lI1lIi1','''
ILLLII1ILiIIIiiiI1li totalTime
''')
method('iLLL11liLIIllilIIII1','''
l1iiiILLilL1lii1L1LI read
''')
method('ii1Lil11Ll11lI11iiii','''
lLI11iiIlI1I1LlillLl copy
II1LLlil11LlilIiIili interpolate
''')
method('iiII1Ll1iI1i1lILLLI1','''
lLil1LLiiIillLLL1iil encode
lIL1LiLLlIl11lLilI1l decode
''')
method('lIIiIILLI1LiLiIiIlLi','''
Illiiii1I1Il1LI1LIIl withWeaponInspectSelection
lILil1IiLiL1111LILIL weaponInspectSelection
iiil11L1lII11ILIiiL1 merge
lI1iL1llLi1LIIIiILli withMedicalForm
ILlILllL1Li1i11lilli withFirstPersonScale
il1IlIILliiiii11l1Ll withRenderQuality
II1i1ILL1LIi11Li1lli medicalForm
iILLIi1IL1li1ILI1lLi withGlassBreaking
I1IIlllIiiiL1lLIliIi withHandScale
''')
method('lIlLLLLII111liLILIil','''
liiIIILiill1lLilLIli withIndices
IlliILl1L1i1iI1iIIIL positionAt
iIIl1I11IILlIIlIl1lI toRenderMesh
Il1I1IIL11LL1L1iiLiI normalAt
''')
method('lLlLlLilii1ll1ILIiil','''
lL11I1iI11i1Li1i1liI toMatrix
''')
method('ll11L1LiLl1lILLLL1l1','''
lLIIiIi1iLLlLiIiili1 attackDamages
I1IIiLiIliLl11iIiIiI attack
ll1liL1lLiII1IL1iLil applyAttackTimings
lLLI1i1IlLll1Iii1ii1 attackSummary
Il1il1iLLilLlLL1liI1 attackIntervals
''')
method('ll11l11liLLLII1L1lII','''
iLI1iIilLi1Ill1i1lLL interpolate
''')
method('ll1iIIlL1iL1l1IilLl1','''
ilIIILiILi1lIIi11IIi scale
IlIilLIIILil1LL11l11 add
''')
method('llLLiIlLiliLLLl1I1LI','''
IiI1iiLLIliLllliliI1 fromImage
lLl1ll11LiLLIlILLill bilinearColor
IIL11LLlLLiLLli1l1iL sample
I1LI111ILl1I1ilLll11 wrapCoordinate
''')
method('l11IilIlLlILlL1LI1L1','''
ilIIlLIlIIlIil1lLLIL updateCrawlingPose
l1iiL11ilI1ll11l1Ll1 setCrawling
i1IiiIllLIi1lI1LLLLI isCrawling
I1ilLl1I111iiLLl11ll stopCrawlingOnWeaponAction
''')
method('l11iIi1LIiIliI11lII1','''
iIILIIi111iLLIl1l1ii suppressWeaponViewBobbing
''')
method('l1llLLl11lILiiLL11LL','''
IlI1ILilL1iLILLLlIIL appendWeaponTooltip
''')
method('lIIL1LLiliIIIiIIiLIL','''
llL1Li1I1I1illiLI1I1 applyAnimatedCamera
''')
method('lLlLl1lii1liLiiIIiii','''
llLliii11lliIiLlilll renderAnimatedHandsAndItems
''')
method('lilIiiLiiIL1Li1111IL','''
iLlLLiLII1iL1iiilill renderAnimatedWeapon
''')
method('I11Ii1iIIIlII1LILLlI','''
iIlLILllIlLIL1l1llI1 meshDetailScale
I1IilILl11LL1liILlI1 usesMaterialEffects
IiiILiiLl11iLIiIII1i level
IL1Li1lLi1llIIlIiL1I next
ilI11liILLIL1ii1iILL usesDynamicTextures
''')
method('I11Ii1illLi111I1Ii1I','''
i1llLiLlii11lliiLIL1 applyBladeGeometry
''')
method('I1IlLlL1LiIIlIlIl1Ii','''
iIlL1liL1lIlI1LllL1i updateWeaponSounds
i11liLlIiILLiLIiIl1l stopSounds
il1lIilL1llI1li1Lill updateSequenceSounds
I1lL1lIL11iIL1ili1iL handleInput
iiiiLiIlLIIi111IlIIL playClipSound
i11II1ilLlI11Ll1iL1l expireSounds
''')
method('I1Ll1LLlL1l1LiIlL11l','''
lLL1iLIlIIi11iIIi1II identifierForPath
i11LlI1il1LLLlIillLi hasResource
II1LiiI1I1L1lLIiLii1 wrap
IliIlI1lIiiLLliLiLl1 isWrapped
Il1lLLLLLLLIlIlIliLi hasProtectedResource
l11lI1lL1l1IiLl111II loadMaterialResource
IiIILIIll1iLl1iILiIL supportsResource
lLLiIiIilLL1LL11llII listGeneratedResources
''')
method('I1LliIiL1l1ll1i1LI1I','''
I1il1LIIlllILiiLliii register
''')
method('IILi1iilllli1I1IlI1I','''
ii1LiLIliLil1lL1IlII encodePng
IllilliLI1iiI1I1LlIL parseMaterialPath
lIi11LLL1LLLlLLi11LI textureRoot
iiiIILlliILIL1LIlILl colorByte
lL1iI1i1IiLiIlIliLlL emptyTexture
IIlII1LIiIlii1LIl1iL readImagePixels
III1iiLlLII1L1lIlLii texturePath
ILliLiILLIiLLIiLLIll checkImageSize
IL1llii1LLIIiiLlL1I1 readImageOrFill
II11Ll1ilILiLLL1Liii needsScreenTexture
iLIillll1IiI1i1iLILI resizeImage
I11iiLliILLllL1Lllil packedMaterialColor
ilIi1lIll1Ll111illLI materialSpecularColor
IIIIIIL1IliLlIi1L1iL isWeaponTexturePath
IiLL1lILlLilIiI1ilLI channelValue
il1LL1Ii1I1L1iLIiiII shaderPackTexturePath
Il1Ll1iiIiIiiIiLlIIl materialNormalColor
il1i1Ll1lIllIIlL1I11 createImage
Ili11l1iiiLii1L1i1li generatedTexturePaths
IlLLlILi1i11IlLIII1i collectTexturePaths
ilIIiiiLL1lliLII11li clamp
l1iILiliL1iI1iIllILL readRequiredImage
''')
method('IILliLLllIi11lii11Ii','''
Il1ILLLLLll11LIIllLI emitFrontFaces
ILIIll1IlLiLIlLiIII1 emitBackFaces
IiL1LiILiiLIiLIi1il1 emit
''')
method('IIiiilLLI1iiiL1LL1ll','''
IiiI1I1LilII111l11ll synchronizeHealth
''')
method('IIlI1lIliIL1Iil1l11l','''
iLii1LlLILLii11L11LI createPipeline
lL1IiIliiIL1Iili1i1i compatibleRenderType
iiL1LilIIil11llll11l pipelinesForMaterial
iLl11IiIlLILL1LILIii weaponRenderSetup
i1Ll1LL1iilLllLl1IIL materialRenderSetup
iIilIIiiI1lL1LLi1Lii playerModel
ilLIl1i1lliliILL11Il usesTriangles
l11LIlIl1i1iILllI1lL preloadWeaponPipelines
IlLii1il1iillLi1lL1i specialRenderSetup
ilIil1ililLLiI1LilLI specialPipeline
illiilIILii11LLILilI bindTexture
Iil1iLiiiLiiLLiL1Ill samplerLayout
''')
method('IIliiI1iililiLIlIiLl','''
IllLli111lI11llliiiI clampUnit
I1iIiI1i1IiiIiILIi1I positivePower
ILLlIIii1L1ilIiILLli positiveRatio
i1l11ilI1iL1lL1lIlli tint
lLILi1L1i1l1liLLIlI1 scrollingPhase
l1lLIiiLii1lIIlili1I interpolateScalar
iL1l1ii11lIII1iillI1 srgbToLinear
l11IlLLil1I1Ll1LiiIL patternTexture
ll1l1lI1111l1LIi11il channelByte
II11I1Ll11i1LLiLLLi1 effectForMaterial
IiiIllllLiilIiillILl baseTexture
l11l1IILIIi1iLLLiLll linearColorTable
ilLIillIiLLILiIiiIli sampleEffectTint
Ii1llIIi11LIiLliLI1L renderTexture
I1lii11ilL1I1l1iI1il blendColors
Ili1llLLllL1iLI1I1lI smoothUnit
Ii11lILLLiLiilIIlILl colorByte
iIiiL1lLILliIlI1LIii signedColorByte
III1Ii1L11lLILl1lIlI normalizedChannel
I1L1iLLiILLiI11lllIL smoothStep
ililI11lIIiLiIlLll1I srgbColorTable
I1lIliLIlIil1IiI1LIl sinePulse
IILiLiLIl11llIL1LL1i packColor
lill1IiliL1LIii1II1L luminanceChannel
li11IL1lIlLlLLlliLiI requiredTextures
lII1IlILiIlLIlLil1II hasMaterialEffect
''')
method('ILiLLLLiLLLL1111ii1l','''
iIiIlliilLiIiLlIiL1l wrap
ll1iLILiI1ll1L1I1Lli wrapResource
''')
method('ILlI1iL11I1IIi1illll','''
l1ILIIi111IlIIIii11I treatmentTicks
iIlIi1IIIlIilLiLL1Ii healAmount
I1iiLLiIlIi1lLl111lL preparationTicks
lillL1iL1L11IL1iLiLi itemId
l1iiiLlilLiL1i111Ili identifier
iLIl1i1iLiLL1L1LLLi1 preparationDuration
lIiiLli1LIILiILLii1L formCount
lLLLlLLiiiL1ILliIIlL treatmentDuration
i1iIi1iLilIillLLIILl forIdentifier
iI1II1lllL1ll11llIL1 saturation
''')
method('ILlLil1lLI1lLiIi1ll1','''
iIlIilllLiL1LL1L11II trace
''')
method('IiliiiillIIll1IIIIIi','''
ii1li1Ii1iILii1i1iIi input
iIILIIiLlII1li1ll1ll attackDown
liLLLIIiLIiiiILil1ll sendAnimationRequest
iLiLi1l11l1l1ilI1lL1 stopSound
llLlILli1i1I1I11liLL inspectDown
ILi1iLIil1iL1lIl1Il1 sendAttackRequest
I1l1LII1l11iiLI1Li1I selectForm
lIiLIl1LlLILiLiLliIl playSound
lI11IIiL1i1I1LiIiIIi synchronizeAnimation
I1i11Ll1il1i1lLLlLil playSequenceSound
l1I111l1IIl111l1LiiL equipDown
lIIL1i1IIliliiL1LiIL selectedForm
iIlILLlll1IiiLil11iI currentPlayer
I1ILiL1i1ilILI1LI1li preloadSounds
i1LLlLiLIlII1iiLlLii resolveEquippedItem
IiI1L1lllLllIIIiILil resolveWeapon
''')
method('IlLiilLL1liLlLI1lLLI','''
i1LlL1iii1iILiIiLILL deleteEffect
i1i1i1li1Lll1LILiLi1 checkAlError
IL1lli1LiIL11iiIiIll releaseSource
l1LLIl11Lli11liliilI releaseAll
llIlIi11L1lLIii1I11L reset
Ilil1l1Ii1I11IIIlll1 applyEnvironment
iiIIiLLLLIlLIIliiLiL updateEffects
llLiIiL1lLl1ii1l1iiI detachSource
''')
method('i1I1i1LlIiI1iiIilLli','''
i1lIiLlIiIiLiIl1LL1I reset
iIIl1Ii1LiiiIiLIL11L sampleWeapon
li1lliIllI1iII1lIlli sampleCamera
I1Ii1l1I1LLL1IlliLLI handleInspectInput
ILL1ilLl1lLLII1I1l1L hasActiveWeapon
ILL1iIilIiLiLIlIILII cancelInspect
Iili11Iili1L1i1i1LLi applyAttackResponse
lIIilil11LiiLiiilIL1 handleWeaponInput
IlIILi1IiililIIliL1L equipProgress
ll11IIIl1iLIiLILllII suppressVanillaAttack
liLLIL11I1I1l1l11llL selectedForm
i1Li1lLI1i1iil1ll1IL animationTime
I1iIL1LLLLiiiIillIii attack
''')
method('i1ILliIIIIiLILllLlil','''
Il1lIl111l11lliLilLi updatePlayerMedicalPose
lII11i1LilILIIIILIli updatePlayerPose
ilLIlllLILi1LLL1L1li updatePlayerState
l1LiIllL1I1iI1liL1lL updatePlayerWeaponPose
''')
method('i1Ii11ii11I11iLi1iL1','''
Ili1Llli1i11iiL1Ili1 applyDisplayTransform
liI11IIiiL1lILilii1L applyScaledTransform
li1iLII1il1IiiL11L1I applyHandTransform
''')
method('i1i1llLiIliIiIL1L1LI','''
lIil1lil1iLL1Ili1LI1 open
''')
method('i1iilIiI1IiLL111iIiI','''
lLLIIiLILllIL11Li1lL performMeleeAttack
lIiil1I1IILILlIilliI updateCombat
liliiLiLi1i1IiI1ILLI playerCombat
ILliILL1LlIiIL1L1L1L tickPlayer
Il1ii1i1LIll11i1ilLl requestAttack
''')
method('i1l1111i1iiiLlL1illl','''
IlilLllII1IiiIiIL1Li synchronizeForm
ll1I1I1lliIiIlllIL1i updatePlayer
IlIii1IIL1iLiL1iILIL instanceId
iilLLI11IliLIl1i1ILi ensureIdentity
IIi1LilIillILil1IiLi setInstanceId
iILLiliI1IIliiLIILiL playerFormState
l11IIliiIL1IlLiiiii1 form
llLiLIIiIL11iIiLLiIi setForm
ilLL1lIiLiII1LILlLLl isWeaponStack
IL1I1li1lLil1liilLIL removePlayer
''')
method('i1lIl1l11IL1iLlLIlIi','''
iIL1IllIl1lii1IIIiiL shouldHandleWeaponInput
lLl1liIIlLLiLl1liLL1 isWeaponStack
''')
method('iI1iii1lii11iIliL1li','''
iiLIiI11LLiIIIl1iill renderWeapon
l11li1IlLIlilLiilLI1 renderPlayerWeapon
li1L1liiI1llLiILIiLl renderArm
Ili1Ii1i1LilllLiIiLi renderMedicalItem
''')
method('iI1lI1lI1LLIl1liL1Li','''
i11I1Lii1l1LIliILLLL itemIdentity
lIiIlliI1iiL1iii1iLl isWeaponStack
liIlilL1l1il1iiLIlLL tickPlayer
IlLILiLiILlI11l1iilL handleAttackRequest
ll1lii1l1I11lIllIIIl updatePlayerState
''')
method('iILlIlLLlI1ILLi1i1i1','''
ilil1Ll11IILLLIii1li inspectModeLabel
lIl1l11L1IL1lill11LI saveSettings
iiiL1i1IIIliLIilIL1i addButton
iiILlli1I1IlIl1LlLIL addLabel
i1L1iLIIILIII1l11iLl addNumericInput
iiI1Lill1iLilLliL11I resetKeyBindings
iL1ilLiII11LIiIILLl1 setKeyBinding
''')
method('iIl11ILLlIliL1liIIii','''
l11lI1ilililiLlI1lil ensureIdentity
l1iiL1iLIIIL1II1LlLi setIdentity
ILiilIL1i1LLIIlLl1Li instanceId
llIIL1ILLI1LLL1i1L11 isWeaponStack
''')
method('iIlLliIlI1IlIiiLlIiI','''
IiLLlI1lllIl1llL1iLI clipVertices
iIiLiI1Il1lLlILl11LI splitAtJoints
iiLLLiIilIlILI1i11i1 splitMeshes
i1Llll1i1IiL11lIIIl1 filterVertices
iLliL11liL1III11iLLi splitDefault
il1LI111Li1lll1llI1L intersectPlane
''')
method('iLiLI1l1I1lIli1iliii','''
IIiLLil1I11LiiL1IlLI next
''')
method('iLlLliLi111LilLllIli','''
i1liiLLiIIlIIlLI1LLi sample
''')
method('ii1iIl1iiillIIL11i1I','''
ll1lIl1liLIiLIii1ll1 isScreen
li1l1ILi11L1LiL1IIll isEffectTexture
IiIILi1LIlIIllIiLll1 needsGeneratedTexture
iL11II1lLIl11lL1lIiI openTexture
iLlLlII1lLliliiIliII builtinTexturePath
iiIlLlLl1L1lLlLIiLLl isGenerated
iiLLll1ILL1LlliLLi1I texturePath
lil1lL11LiLilii1LIli requiredTexturePaths
Ill111l1liLIIiLilliI sourceTexturePath
''')
method('iiILLI111iiLi1LlIIil','''
Ii1liI1iLl1lllii1Lil renderMeshes
''')
method('iiiLLilL1ILLLIILLLL1','''
IiiilLIiILILilIiiL11 sample
IlL1iIIlLILil1ILLlIL medicalItem
IIiLI11iL1IILliiLiL1 applyTreatmentMotion
lL1iil1llLLliI1I1i1l reset
l1llIiLiI111LLLIiLIL sampleHands
l1llli1lliLliIiLliL1 isActive
liIiLLilLIliLiil11II sampleBones
ili11iLLliIiilLLliII updateEquippedItem
l1LiIlll1lLILLlLlLI1 phaseAt
lL1lL1L1i1LIIllLLILL sequenceDuration
lli11iILlLLiLi1L111i updateMedicalAction
il1L1lillL1iL11li1ll blendIdleHands
l111ilIILI1liLlIII1l phaseTime
lllli1lllIllIlLliL1l transformHands
IlLiLLLlL1LI1I1i1iiI isTreatmentActive
iiI11Li1lLII1IiiIIl1 treatmentStage
''')
method('iillLII1lLiI1i1iLIiL','''
IIL1I11Iil1Li11LLIiI isWeaponStack
ilLiILllII1IlLlLLI1L instanceId
IIlIILLli1IiiI1iiLl1 setIdentity
llIl1L1l1IIiIlLIIIL1 ensureIdentity
''')
method('ilI1L1IiLiLlIII1LIli','''
I111iL1IliLIIi111llI updateActiveSounds
i11LLilll1lLiIIIiIli expirePlayerSounds
lil1lliLLlLI1Lil1IIl stopPlayerSounds
lLLLiIlliiIIi1ILIl11 updateWeaponSounds
iL1lIiIiiLl111LiilIL resetWorld
iilLiLLIliLI11I1II1l applyAnimationState
iLlIilIiIllIlI1L11IL updateMedicalSounds
ILIl1lIi1IiILLIl1ILL requireFiniteTime
iiilIlliLLI11IIlL1Ii applyMedicalState
iiI1llll1111l1ILi1LI retainPlayers
IL1I1Ili1LIIiIIiI1Li expireWeaponSounds
''')
method('ilLllilLI1IIlLL1iL1i','''
IILIiIiiiL11IlLlIlLl acceptSequence
lI11l1LIilliIllLLIiI expireRequests
i1lL1Il1LlLllii1ILll forgetSource
lilL1iiI1lLlIliLlLll acceptSourceRequest
I1lLLl1iliLL11iIii1i clear
''')
method('ili1I1LLI1IILlIilli1','''
ili1IiILlII11l1lLlLL decodeProtectedStream
IiIl1I1I1I1iLi1l1LI1 openResource
lII1iilLLI1IiliIIlii isProtectedPath
''')
method('ili1Iiiii1l1IlIi1i11','''
ii1illIIiIILLIlLl1ll estimateFilter
''')
method('iliIil11L11i1l1I1Ill','''
llLllL1IlliLiIlIl1i1 renderMesh
IilIiiLLlLILllI1LlLL renderDeformedLimb
''')
method('iliLL1L1Ilill1ii11lL','''
ILl11iiI1i1IllIlil1I samplePropBones
''')
method('illilLiill1LlIlLiLII','''
ii1i1lL1l1ilILiI1Lii weaponForStack
II1Il1IiiLliLilLIi11 playerState
i11I1ILlLLL1iLli1LLi handleSlotChange
l1iIiiLlIi1LIlL11IIL handleAnimationRequest
IilIlLiIllLIILiLliLI tickPlayer
i11iIli1Lil11l1lLiI1 synchronizeTrackedPlayers
''')
method('l1Ili1I1IIIi1l1IL1l1','''
iIiiLLIliL11iILI1Ill jointRotation
lLlllIlIIli1i11l1IIi copyBoneChannels
i1I1LIIiILi1ilIlII11 resolveClip
lIIIiLlIIIIlLill1lil composePoses
iiI1lLllliIiI1ilL1iI boneMatrices
i11i1lLiLLIiilI11ILI applyShoulderOffsets
lLLL11LLI1llILIlIILL readClipName
li1IlII1LliL1IlIL1IL packedVector
liLilLLlLIi1IILiL1Ll handMountTransform
lIiIlIlIl1IIlLl1IIII boneIndex
iLII1iIiI1Il11LIiiiL composeUpperBodyPose
iiLI1LliLiiiIilIill1 instance
l11IiiIlL1lIi111I11i interpolatePose
ii1li11IlLiiLili1LIL boneCount
IliI1l1li11i1IIl1I11 clipSettings
IiiLl1II1lLIIl1lLLil composeJointPose
I11ILLlLiIi1I1l11l1L checkedCount
iIlIii1lIIILIL1il1il hasClip
I11IiilIIii1LL1I11LL duration
i1LIl1lLIILLLLLiIL1L clipDuration
IIIIiLlLllIILIIll1Ii applyReferencePose
iii1LLiIliI11liL1liI clipCount
i1iiIliLLLi1LIllllli containsClip
lI1l11IlIliiLiil1l1i sample
ill1lliiLiIlIiIi1iIL packedRotation
''')
method('l1iLLI1l111IlIiI1ill','''
i1iI1lLLiLlILILliL1i mountProp
i11lI1iI1IlLII11LiLL mountedPropPoses
lLLli1l1I11lI1iLlLIi applyPropMeshes
II1LLil1L1liii11lI11 propMeshes
''')
method('l1iii1LliL11Ll1ill1l','''
IlILlIlLl111lIIIIl1I bodyTransform
i1IiiliI1iL1LiLLlllI rightArmTransform
l1l11llLiIL1L1LLlIlL weaponId
illLiLIlLlLLLi1liIIL leftArmTransform
I1lLiLI1l1LiiiilIiiI headTransform
iL111ilLiLLiIli1L1li rightHandMatrix
IiLliILiil1LiLLiLl1L form
Il1ILLi1LLLlLll11iLl hipsTransform
lli1lLlIiilLIil1iLii limbTransform
I1LLliIIILi111L1iLI1 leftHandMatrix
ILIlL1LILiIilil1LlLL copyTransform
lIIIl1iIiL1iLlIiIliL clip
l1lIilll1iIlLL1l1li1 copy
II11LI1ILllIlIiLllii time
illIlL1liiIIi1lLiILI rightLegTransform
iILliiLLl1lILIL11llI leftLegTransform
iiIIli1lilliiLliILiL blend
''')
method('l1ilLIllllL1IL11lil1','''
iIIILLlLIIIi1iiLllL1 renderMeshes
lILi1lIlLliiL11iILli renderMaterialMeshes
ilLILIlLIli1LLiLIiII emitVertices
iLLLiilili1iLIllLlIL emitTintedVertices
IlI1iI1IL11i1I1IiIi1 renderWeapon
I1IiiLLII1LlLIlLL1Il submitMesh
''')
method('lI1Il1Ll1I1lI1i11Ill','''
IIiILi111llL1IIIIlL1 intersectsBlockShape
lll1i1IIIlLlLi111il1 blocksInVolume
IiIl1LI1lIiLIiiLLLLi canBreakGlass
ILIliLILLlii1lL1Liil breakGlassInVolume
''')
method('lI1i1i11liiLilLIli11','''
ll1IIIlLL1llIi1ILil1 duration
''')
method('lIILiiI1lIl1iL1L1lI1','''
I1IIlilLii1LI1lLiLli sendAnimationRequest
lIILLILiI1iI1Ii11IiL medicalItemForPlayer
lI1iILiILiIiIIIIIiLl weaponRenderState
IiiI1lLiIi11iilII11I attack
IlL1LIIiiLLI11l1llLi synchronizeAnimation
lI1I1iLl1lLLIIl11Iii resetWorldState
iiIL1i1I1LiLL1ilILLI mayUseMedicalItem
lIilllIi11IiiiLi11Li tick
ILi1ilLllliiiI1IlllL receiveAnimationState
lIIilillL11liLLiLlLL initializeDefaultBindings
I1ILIlLLL1liLI11lill weaponForPlayer
i11lI1LL1liLiIiilll1 handleKeyBindings
''')
method('lIIlI111LLiLlL1LLiLi','''
i1IiiIllLIi1lI1LLLLI isCrawling
l1iiL11ilI1ll11l1Ll1 setCrawling
''')
method('lllllIli1lil1LiIll1i','''
IIiliLI1liLill1liiil play
ILliLIiLlIiLLLILILI1 stop
''')
method('lIiLIi1iiI1IlIiIILII','''
IliLIlli1Llllll111ii applyArmPose
iIi1I1l1I11I1Ii1LliI bindPair
ILL1Ili1IliIILiIlLII readFloat
Iii1iL1LIiLil1lli1ll findArmBind
lil1lLI1li1ilL1iI1ll bindMatrix
''')
method('lIl11iilIilLIIiil1ll','''
iLliII1llliLLIII1LlI renderArm
''')
method('lIl1I11Li1LI1L1L1Ll1','''
iiI1Il1iiIIlllliIlLI sendForm
lL1illI1iI1i1L11I1Ll supportsAnimationProtocol
iiilLI1ILiIll1IIllll registerNetworking
l1IiliL1LI1LL1LLiiLI sendAnimationState
''')
method('lLII1LIIi1iL1IlLiLl1','''
lill1LIil1IL1LlIiiiI renderLimbMesh
I1il1II1LL1lilLI1iIL renderLimbPair
''')
method('lLliiLi1ilLIII1il1IL','''
lIlILl1lLiiLIil1ILIi appendPolygon
i1l11llLIilI1LLiI1I1 build
iIlilILiIIlLLLlLi1Ii toFloatArray
''')
method('liI1ILIl1lLll1LiI11i','''
iLl1ililL1iIlLl11iLI backend
ilLlI1llIILlllII1LIl playFollowingSound
I1lL1Ili1LiL1iIL1Li1 vector
I1IlL11LIlli1illll1l traceAcoustics
iLiIl1l111IlILlLILII filterForSound
lLI1LLIlllli1IIIilIi stopSound
IiIilLll1ii1ii1l1111 initialize
liilIllilI1LlliLlLI1 updateSoundEnvironment
ILIiIlLLliLI1ILIiiLl playLocalSound
''')
method('liIil1LlII1lil11Lil1','''
lLl1LiLiILLI1iIL1L1i finiteNumber
iiLL1LLl1Il1l1LLLIIi sampleHandOffset
i11LILI1iLi11ilLll1l handScale
illlliI1iill1lL1i1Il parseCollisionSettings
iiLL1iliiLl11ilIiILI withAliases
lIii1il1Li11i1iilili applyTrailOffset
IILIIL1L1IiiiLLIi1li applyActiveTrails
I1l1LI11llii1lliiiIl parseVector
li1i1Ii1LiiI1i1Il1Il read
llI1lLL1l1ILllI1IL11 readTrails
iLiIlIi1iI11lLlIl1II clampUnit
iliLlliIiIiIi1llili1 sampleOffset
ii1iliL1L1LlilIilI1L vectorOrDefault
IILILilli1LliIillIlI number
''')
method('liIlll1LILil11i1IIIL','''
ILLll1iIlLIlliLL1Il1 sampleCamera
lilLl11iLII1I1IIL1I1 transformHands
iiLlLiIiLlL111IIILi1 sampleIdleMotion
iILlII1LiIII11LLIIii play
iILlII1LllliIiIILlLL sampleHandsWithMovement
l1LlllI1LlIlIILLLIli approximatelyEqual
iI1IIi1iLLLL11lIlLLL sampleHands
liiiiIllllI1IlIliLIl copyHands
lLLLLIi1illI1liLILlL handMatrix
''')
method('liiliiL1LLLlILIil1lL','''
lll11L1IlliilL1LlLi1 applyPose
IL1llLL1l1lii1Ii1iII modelForEntity
iILI11ILilILliIii1Ll applyReflectivePose
lLiIlLlIL1ii1iIlLiii applyDefaultPose
lilliiL1iLLLlLIL1Ill applyWeaponPose
lILlli1l1Ll1iL111i1I logFailure
''')
method('liliI1LIllllIIILilll','''
IliLiIi1Ii1Il11I11i1 updatePosition
IILLi1llliIL1iLiLL1L hasTrackedPlayer
''')
method('llLLll1LIlll1liIlLL1','''
iil1liiliiLIiL1iIIIL registerSound
iLLlLL1LLl1lli1l1iI1 registerWeapon
''')
method('llilILlllIIILliiIilL','''
il111iIl1lllLIliIil1 normalizeBoneName
IiLLiiiIill1lIiLi11l boneMatrix
iILILiLLlLIIiiiIiLl1 alignChildBone
ILLLIIIiLl1LIlLilLLI readFloat
ILL1i1lILL1i1ILl1LIl solveTwoBoneChain
iiLlll11iLLii1II1IIi findBone
II1111ILiL11l1LLLilL assignPlayerBone
ILliI111LIl11LLl1ILl inspectSkeleton
I1i1lLlLiLIILLli1iIi relativeBoneMatrix
iIl1LlLi11iliILllI1i checkedPoseOffset
l1i1iIllli11Llll1Lli applyBoneRotation
lIl1LILliiLiLlLI1i1l solvePose
iiiILLIiILL1lL11llli hasPoseOverrides
lLIil1I1liiLLI1lili1 linkBoneChain
iL1LlI1llI1IliIi1Ll1 coordinateRotation
l1Li1ili1ILL1iLLll11 rotationForPlayerBone
''')
method('lll1illI1lil11Ili1LI','''
lilLLiiI1LII11LILil1 enabled
IILII1lLliii1ilIILi1 updateEquippedWeapon
i1LILlLIil1iIIiLliLI synchronizedState
ILIi1iLIlIlL1IiilLl1 requestAnimation
I1LLlIiII1Il11Ll111l update
ILi1iIlLIliIILlll1iI beginAttackStage
lLLIliIL1I1L1IILIILl requireFiniteTime
iiIi1i11IL1iLL1iliIl revision
lii11LliLl1LlLI1iIll playClip
''')
method('i1Illl1LLilliLIILIi1','''
illLLi1iLIlIiiI111l1 renderScrollbar
I111lLlilIllL1IiiiiI scrollToMouseY
Il1I1L111iLLlIilL1LI isScrollbarHovered
l1IilI1IilLLlL11Il1i quitGame
illlLILiLL1iiLILIiIi contentTop
ILII1iIlIlI1iiiil1lI panelWidth
ll1lLI1l11ilL1iLIL1I updateScrollDragging
IiIIIiiII1ILL1IL1iLi textContentHeight
II1iIlIIIIlIlLliILLi panelBottom
lIIiIL1LIl11LlIIl1iL panelLeft
li1lIllIllLLIlILLI11 panelHeight
lLII1lLlLIIILLI1IL1I maxScroll
liIlii1lI1LLliLLILlL renderContent
iL1iliLILIILLl1liLl1 acceptAndContinue
lLiLL1l11iIIi1i1iII1 panelRight
Ii111Lli1iI1iLILll11 scrollbarThumbHeight
i1iillL11iIIil1lLILi panelTop
IlLLLIl1lLiil111iiII headingBottom
''')
method('lliiLilLL1il1liiLli1','''
lIIl1L1Ii111IiILILll shadeHologram
iIlllIILIL1IillI1Il1 shadePearl
ILIii1liIliLLIi1Ll1I shadeGem
IiiIiIll1Il1iLILiILL shadeIridescent
Ii111Li1lL1LL1IliLIi shadeBlood
i1IiLl1I1Lil11IiILI1 shadePixel
iIliLii1LiIi1IiiiIIl shadeElegy
lilLIl1Iii1IliiLll1L shadeStarfield
ilII1LILlIilLiI1IL1I shadeJade
lIlI1LL1iiI1IIlli111 shadeScreen
ILIlLii1L11l1L1iii1l shadeVolume
IIlI1l1iIllLLiilII1L shadeOcean
IlI1Lil111LIL1Iii1IL shadeEnergy
lI111i1l111I11llI1il textureForMaterial
''')
automatic_fields()
automatic_accessors()
method('lIlLLLLII111liLILIil','''
lIiLiIlI1LiI11lLIlii vertexCount
iI1l1ill1LlllIII1Lil indexCount
''')
propagate_overrides()

def load_field_overrides():
    for filename in ['field-overrides-resources.tsv','field-overrides-native.tsv']:
        path=OUT/filename
        if not path.exists():continue
        for line in path.read_text(encoding='utf-8-sig').splitlines():
            parts=line.split('\t',5)
            if len(parts)!=6 or parts[0].lower()!='field':continue
            kind,owner,original,desc,readable,evidence=parts
            assert owner in by_name,(filename,owner)
            assert any(f['name']==original and f['desc']==desc for f in by_name[owner]['fields']),(filename,owner,original)
            members[('FIELD',owner,original,desc)]=(readable,evidence)

load_field_overrides()
field('IllIILIlLll1IL1l1il1','''
IiLiLiI11Li1llILIILi disclaimerShown
''')

def write():
    lines=['kind\towner\toriginal\tdescriptor\treadable\tevidence']
    for key,(name,why) in sorted(members.items()): lines.append('\t'.join(key+(name,why)))
    (OUT/'member-mappings.tsv').write_text('\n'.join(lines)+'\n',encoding='utf-8')
    unresolved=[]
    for c in classes:
        if c['name'].startswith(('dev/jnic/','IiLIL')):continue
        row={'name':c['name'],'readable':cm[c['name']],'fields':[],'methods':[]}
        for kind,key,items in [('FIELD','fields',c['fields']),('METHOD','methods',c['methods'])]:
            for x in items:
                if not obf(x['name']) or x['access']&4096 or x['name'] in CRYPTO_FIELDS:continue
                if (kind,c['name'],x['name'],x['desc']) not in members:row[key].append(x)
        unresolved.append(row)
    (OUT/'unmapped-members.json').write_text(json.dumps(unresolved,ensure_ascii=False,indent=2),encoding='utf-8')
    print('members',len(members),'methods',sum(k[0]=='METHOD' for k in members),'fields',sum(k[0]=='FIELD' for k in members))

if __name__=='__main__':write()
