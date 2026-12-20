"""Evidence-based semantic class names. Original source names are unavailable."""
import json
import pathlib

ROOT=pathlib.Path(__file__).resolve().parents[1]
OUT=ROOT/'analysis/java'
classes=json.loads((OUT/'inventory.json').read_text(encoding='utf-8'))
mapping={}

def add(package, entries, reason):
    for line in entries.strip().splitlines():
        old,new=line.split()
        matches=[c for c in classes if c['name'].rsplit('/',1)[-1]==old]
        assert len(matches)==1,(old,matches)
        mapping[matches[0]['name']]=('blockdelta/'+package+'/'+new,reason)

add('mixin', '''
IIIIL1l1IL1lll1i111l ServerGamePacketListenerMixin
IIlIli1iliIIiiliiiL1 AvatarRendererMixin
IIlLLIiLi1I1l1lLi111 ModelMixin
IIliIIlI1LllLi1IL1li HumanoidArmorLayerMixin
IL1l11LlILIIlILIiIii LivingEntityRendererInvoker
IilliL1LiLLl1IiLillL AvatarRenderStateMixin
IliIiililIIlLL1ILlII SoundEngineMixin
IllIILIlLll1IL1l1il1 TitleScreenMixin
IlliilLLIilL11iiIiiL MinecraftMixin
i1IIiL1LilliiIiI1Ll1 ProtectedResourceFallbackMixin
i1lIliLiLLiLIlllll1L ServerPlayerMixin
iL11I11LiL11iilLLLiL AbstractContainerMenuMixin
ii1I1LL11IlLLiLiiii1 PlayerModelMixin
iiIIII1liIllIILiLI11 HudMixin
iiLill1LLIil1lLlil1L ShaderResourceFallbackMixin
l11IilIlLlILlL1LI1L1 PlayerCrawlingMixin
l11iIi1LIiIliI11lII1 GameRendererMixin
l1llLLl11lILiiLL11LL ItemStackTooltipMixin
lIIL1LLiliIIIiIIiLIL CameraMixin
lLlLl1lii1liLiiIIiii FirstPersonHandsAndItemsRendererMixin
lilIiiLiiIL1Li1111IL PlayerItemInHandLayerMixin
''','Mixin target descriptor and injected method signatures; two fallback roles inferred from body call graph')

add('client/animation', '''
I11llLliIii11iLiillI InspectSelection
I1ILl11LIii11LIlILII PalmRigSettings
I1Ii1I1LliilIILLIill SkinnedBladeSegment
I1IlIl1L1li1L1LlLiIL BoneTransform
I1li1IL1Lil11lIL1IiI MountedBonePose
II11I1IL1ililLIIlILI TrailSettings
III1l11lILLI1I1iIILI TwoBoneIkSolution
IIIiLL1lli1L1I1l11L1 ScalarCurve
IIiI1iLlL1LIlLiLiiLI SkinnedPoint
IIili11llI111lLII11L ScalarKeyframe
Ii1iIL1il1LlILilLIL1 TransformSampleTrack
IiI1LI1i1liIIi1i1iL1 ScalarSampleTrack
IiIi1L1ll1llIi1lIlIi SkeletonBone
Il11LlLL1I1liILiLIIL ArmMatrices
IlIIL1Ll111IIL1LL1il PoseFrame
IlLlLII1iILili1lI1ll InverseBoneBind
IliL11L1LlilillLi1ii LocomotionInput
i1ilLI1LLI1iLI1iILil ClipTransition
i1llI1ll11lLiLill1lI FrameInterpolation
i1llliLl1LLiiillIili ModelPartSnapshot
iI1I1lIiILi1ILii1lIi FirstPersonHandPose
iL1li1iiII1Li1I1IllL ArmBindPair
iLi11IIIILi1IiILl1l1 CameraPoseTrack
iLliiilIIli11LlILLIL LimbTrackPair
ii1Lil11Ll11lI11iiii CameraPose
ilil1lLlL1111lL1iL1l PoseTransition
l1LL1IIllLLLIlIIiLLL BoneChannel
lI1iLLIII1111I1IlLLL TimeRange
lIiIillI111I1IlLiIli TranslationKeyframe
lLlLlLilii1ll1ILIiil TransformComponents
li1L1L1LilL1l1l1iLIi TimeSamples
lilLi1I1LilLlLl1ilI1 BonePoseTrack
lliLlI1Ll1LI1IiLIlIL AnimationSnapshot
llilI1i1lLLLLllI1lLi ClipTiming
''','Record component names and component descriptors; descriptive role inferred from components')

add('common/network', '''
IIi111LLI1IL1LLILL1I WeaponAttackRequestPayload
IIiLil111L1Li1LIiL11 AnimationStatePayload
ii1i1lLIIliL1Ll1i1ii CrawlingPayload
iiII1Ll1iI1i1lILLLI1 AnimationRequestPayload
ill111LlLiLiilILIIi1 WeaponFormPayload
lII1iLi1lLiLilLLliLL ActionResponsePayload
il11I11LIIi1Ll1I1il1 PlayerAnimationState
liLL11illiLL11IIL1li RevisionTimestamp
''','CustomPacketPayload interface and record components / referenced network state')

add('client/model', '''
IilL1ILlL1LLl1IiLL1i WeaponRenderData
IilLliilI1ILIliiLlIl ModelJsonKeys
Il1i1iIlilILiIILlLLi MeshFace
iilILLL1llIIiiilLILL WeaponModelKey
iliIl1IlILiL1Ili11I1 MedicalRenderData
l111ILlLlLli1i11IilL TexturedVertex
lIlLLLLII111liLILIil SkinnedMesh
lL1ILI1LLliIIIL1LliL WeaponAnimationAssets
llLLiIlLiliLLLl1I1LI TexturePixels
''','Record component names and component descriptors')

add('client/render', '''
ILIiiLLiilII11IIlli1 CelestialLighting
Ii1L1lILILl1iIiLlLIi PropRenderSettings
Ilii1IiIlIlLliLIill1 BladeSweep
i1illl11ililIlIILILl MaterialHistory
iII1lLl1LlIiiILiLIlL MaterialAnimationState
iIiiI1IILillIIiIiLII WeaponDisplayState
iLIillii1Iii1IIi1II1 ItemRenderContext
ii1iIl1iiillIIL11i1I MaterialDefinition
iiIli11lLLlLL1iilL1I PlayerWeaponRenderState
l1Lil1ilLLLL1L1iI1Ll ShaderPackReflection
l1lLLl1IiilL11l1IIii HandCollisionSettings
lI1LI1l1LLIi1ii11lL1 PlayerSkinContext
lIiiIiLilLILI1lIiLLl PipelinePair
lLIl1iL1I11LIlLiL11i WeaponFormKey
lLLlLLi11l1I1Ii1Iiil WeaponMaterialKey
ll1iIllLl1iLL1lllLli WeaponRenderIdentity
''','Record components identify render state, materials, transforms, shader API reflection and caches')

add('client/sound', '''
IiIiIl1LLl1iiiliIiIi TimedSequenceSound
IiIiLI1LILLIILllllil SlottedSound
i1lL1iiILIl11IiIl1i1 TimedWeaponSound
iII11lIL1Illi1IlIIl1 AcousticRayResult
iiILiiiiLI1LI1l1IIlI ReverbParameters
iiLiLL1LLlii1iiIl1iL OpenAlEffectLease
liLl1IIIliI11l1LL1Il SoundEventWindow
ll11l11liLLLII1L1lII AcousticFilterParameters
''','Record components identify sound lifetimes, acoustic propagation, OpenAL effects and reverb')

add('common/weapon', '''
I1Li11IL11IlIil1l1LL WeaponProfiles
ILLlLLL1LIIIL1I1LlLi EquippedItemState
IlI1IillII1Il1IiL1LL PendingMeleeAttack
IlLI1ILi1IilllLli1Ii ActionAcceptance
Ill1LILL1ILii1iLLILi PlayerInputState
iIIiIiiiLLII1lI1lIi1 MeleeAttackDefinition
iLLL11liLIIllilIIII1 WeaponAnimationSettings
ll11L1LiLl1lILLLL1l1 WeaponGameplayDefinition
''','Record components identify weapon configuration, input, request scheduling and gameplay')

add('common/world', '''
IIiIil1LllliLl1lLiii ServerCollisionView
ILLli1II1iiIlL1Ll1lI BoundingBox
iLiLLlIIlIiILi1LIiLl BlockSnapshot
ll1iIIlL1iL1l1IilLl1 Vector3dValue
''','Record components and BlockGetter interface')

add('common/medical', '''
IIiL1I11iIILi1li1l1L HealingProgress
ILlI1iL11I1IIi1illll MedicalItemType
IIiiilLLI1iiiL1LL1ll MedicalItem
''','Progress components; medical enum constants; Item subclass with ClientboundSetHealthPacket')

add('common/config', '''
lIIiIILLI1LiLiIiIlLi ModConfiguration
I11Ii1iIIIlII1LILLlI RenderQuality
iLiLI1l1I1lIli1iliii InspectMode
''','Record configuration components and enum constant field names')

add('client/animation', '''
IIiIl1ii1lLi1llI1Lil LimbBone
lLilLllILIiILi1Iili1 PlayerBone
''','Enum constants identify body and limb bones')

add('client/render', '''
lLllLLI1lLL1IlLiiILL MaterialTextureKind
li1IIl1Ill1I1i1LlIl1 MaterialEffect
I111LIL1I11II1lIiIIi WeaponRenderTypes
IIlI1lIliIL1Iil1l11l WeaponRenderPipelines
iLlLliLi111LilLllIli CelestialLightingSampler
''','Enum constants or RenderType/RenderPipeline setup / environment sun and moon sampling calls')

add('client/screen', '''
iI1IIIlIIL1iIIill1li PositionedText
i1Illl1LLilliLIILIi1 DisclaimerScreen
iILlIlLLlI1ILLi1i1i1 ConfigurationScreen
''','Positioned Component record; Screen superclass and GUI callbacks; disclaimer/configuration call graph')

add('client', '''
i1lIl1l11IL1iLlLIlIi BlockDeltaClient
IilL11LLiLL1IiIiILlI BlockDeltaModMenu
I1LliIiL1l1ll1i1LI1I ModKeyBindings
''','Fabric client entrypoint, ModMenuApi interface or KeyMapping constructor')

add('common', '''
llLLll1LIlll1liIlLL1 BlockDeltaMod
''','Fabric main entrypoint and ModInitializer interface')

add('resources', '''
I1LIl1Ii1LI1LliILliI ProtectedResources
I1LIl1Ii1LI1LliILliI$State ProtectedResources$State
IIllLiIIiIIl1iLilILI ResourceCrypto
iLIl1I11IiiI1lllLiLi ResourceBundleReader
iLIl1I11IiiI1lllLiLi$Entry ResourceBundleReader$Entry
IlL1LILlIiL1Il1iL1iI ChunkedResourceInputStream
liLLlILLi11III11llLI ResourceFormat
ili1I1LLI1IILlIilli1 ProtectedResourceAccess
I1Ll1LLlL1l1LiIlL11l ProtectedPackResources
ILiLLLLiLLLL1111ii1l ShaderPackResources
''','Native resource method names and BDR2 signatures / PackResources interface / protected access exception string')

add('internal', '''
li1LIIiIiII1IiiiiLII ObfuscatedLinkageBootstrap
''','Reflection dispatch, bootstrap signatures and NoSuchMethodException/NoSuchFieldException messages')

add('mixin', '''
lIiL1iilLLIilIi11Il1 AudioLibraryMixin
liI1LiLiLIi11lI11LL1 AudioChannelMixin
''','Mixin target descriptors com/mojang/blaze3d/audio/Library and Channel')

add('client/animation', '''
I11111L1il11Iil1lii1 WeaponAnimationController
I1IlLlL1LiIIlIlIl1Ii WeaponInputController
I1LILl111L1LL1Li1ILL FirstPersonPoseSampler
ILiLLii11lLiLlliLI11 PlayerPoseController
Il1ILii1LlilIiL1iil1 PropPoseSnapshot
IlLlILIi1il11LiilILl BonePose
i1I1i1LlIiI1iiIilLli ClientAnimationController
i1ILliIIIIiLILllLlil RemoteAnimationRegistry
i1l1I1iIL1ILLII11LLl PronePoseTransform
i1LLIl1Il1Ll11LiIll1 MedicalAnimationAssets
iI1llLLLll1I11iLLLLL SkeletonMeshData
ilII1LiILIl1Ll1II11l SkeletonAnimationTiming
l1Il1Iiiii1l11IILlLI WeaponAssets
l1Ili1I1IIIi1l1IL1l1 PlayerAnimationLibrary
l1iLLI1l111IlIiI1ill PropPoseSampler
l1iii1LliL11Ll1ill1l PlayerPose
l1ilLLL1i11IiIiLLlLL CameraAnimationLibrary
lIiLIi1iiI1IlIiIILII ReflectiveArmPoseAdapter
liIil1LlII1lil11Lil1 HandCollisionTracks
liIlll1LILil11i1IIIL FirstPersonClipPlayer
liLi1L1lI1I1IlI11LLI PlayerAnimationLibraryHolder
liiliiL1LLLlILIil1lL ReflectivePlayerPoseAdapter
lliI11LiLLlILlLiIiIL SkeletonPoseArrays
llilILlllIIILliiIilL ReflectiveSkeletonPoseSolver
lll1illI1lil11Ili1LI ServerAnimationController
IIiii1iIiLiIIliILIlL ReflectiveSkeletonBone
I11LIiliLLillilLilII PoseOverrideAccess
li1IL1IlllLIIIiII1LI WeaponRenderStateAccess
lIIlI111LLiLlL1LLiLi CrawlingStateAccess
lI1i1i11liiLilLIli11 ClipDurationProvider
''','Inferred descriptive role from method parameter/return types, component fields and callers; not an original debug name')

add('client/model', '''
I11Ii1illLi111I1Ii1I BladeGeometryCache
I1ilIIllllliLLilLli1 WeaponItemModel
IIILiI11IIi1iL11I1Il WeaponFormGeometry
IILliLLllIi11lii11Ii MeshVertexEmitter
IiLilLL1li1i1ilI11Ll MedicalItemModel
iIIIIl1i1IIIii1L1iii ModelPartMeshExtractor
iIlLliIlI1IlIiiLlIiI LimbMeshSplitter
iLiiL11lLilI1ilIliLl CpuMeshSkinner
iiiIIiLlliIIiiil1l11 MeshLevelOfDetail
iliLL1L1Ilill1ii11lL WeaponMeshSequence
l1li1llLiI1IllLIlILl MeshCapturingVertexConsumer
lII1LLl1lI1Li1iL1ILI MeshSkinningContext
lIlL1llLl11IlL1IiL1I MeshVertexConsumer
lLliiLi1ilLIII1il1IL MeshBuilder
lllII1IilILi1lilliiL RenderMesh
''','Mesh arrays, vertex consumers, baking interfaces, geometry emission and transform signatures')

add('client/render', '''
IIL1ILIiILi1ilLIi1II MaterialProperties
IILi1iilllli1I1IlI1I ShaderPackTextureGenerator
IIliiI1iililiLIlIiLl MaterialEffectRenderer
i1ILILIlIIllllilIILl WeaponSpecialModelRenderer
i1Ii11ii11I11iLi1iL1 ItemDisplayTransforms
iiII1Llli1liLlIiLlIl MaterialLibrary
iiILLI111iiLi1LlIIil MedicalSpecialModelRenderer
iliIil11L11i1l1I1Ill PlayerWeaponLayer
l1ilLIllllL1IL11lil1 WeaponMeshRenderer
l1lLL1i111IlilIIiLLI ShaderMaterialUniforms
lIl11iilIilLIIiil1ll PlayerArmRenderer
lL1Ll1lLIiliiill1il1 MaterialEffectTint
lLII1LIIi1iL1IlLiLl1 DeformedArmorModel
lLL11Ll1IliIliIIIiL1 IrisShaderIntegration
lliiLilLL1il1liiLli1 MaterialTextureRasterizer
''','Rendering interfaces/call graph; material JSON parsing; shader uniforms, software textures and Iris reflection signatures')

add('client', '''
I1LilLilI1lilIlIIIlL DisclaimerKeyState
I1iILIi1iil1LlLiiIII InputRepeatGate
i1IIIl1I1i1ILIlLl1ll ClientRuntimeRegistration
i1Ll1lL1liLLIilIL1il InputKeyFilter
iI1iii1lii11iIliL1li FirstPersonItemRenderer
iILii1LIllllIlil1iIL WeaponTooltipFormatter
ilLI1ililIIlIL1iLilL ProneCompatibility
lIILiiI1lIl1iL1L1lI1 ClientPlayerHooks
lLIIiILLil11iII1ilii WeaponHudRenderer
lili111lLLLilIli1L1i MinecraftClientAccess
l1IiilLL1LI11IillL1l MinecraftAnimationEnvironment
''','Client API call graph, GUI/event signatures, tooltips, key handling and first-person render callbacks')

add('common/weapon', '''
I1Ii1LILiLiLIIilLil1 WeaponFormSelection
I1LLII1LlIL11LilIIl1 ItemInstanceState
IIIiI1llLIIILIiiillL FormCycleState
IL1i1ilLlLIl1lIlII1i EquippedItemController
Illl1IilLliL1lLiL11l WeaponInventoryGuard
i1iI1Ii1il1Ili1l1lIi WeaponDefinition
i1iilIiI1IiLL111iIiI ServerMeleeCombat
i1l1111i1iiiLlL1illl WeaponItemIdentity
iI1lI1lI1LLIl1liL1Li ServerAttackRequests
iIIli1L1LI1IIiiiiI11 WeaponFormState
iL1II1liL11iiilil1l1 ServerPlayerWeaponState
iLi1IillIliL11l1iLIl MeleeComboController
iLllLi1lIll1IillIl1L WeaponItem
iiI1lI1ii1LIilLiIl1L RequestReplayWindow
ilLllilLI1IIlLL1iL1i AttackRequestGate
iliIliI1LilILiI11lI1 WeaponRegistry
illilLiill1LlIlLiLII ServerWeaponHooks
lIl1I11Li1LI1L1L1Ll1 ServerAnimationRequests
lL1lLLILIlLiI1liLlll EquippedWeaponCombat
liL11iliLiiI1LLLilLi WeaponGameplayProfiles
llIl1lLLLLLiIl1li1Ll ServerItemSynchronizer
iillLII1lLiI1i1iLIiL ItemIdentityAdapter
iIl11ILLlIliL1liIIii MinecraftItemIdentityAdapter
''','Weapon and server request signatures, weapon definitions/configuration call graph, item stack identity and inventory methods')

add('common/config', '''
IIi11lL11IilLIilLLil ServerConfigurationAccess
i1IlillLiLiiI11iLlil ConfigurationStore
lLiILLiLLI1IIilLiil1 EffectiveConfiguration
''','ModConfiguration return values and read/write/synchronization signatures')

add('common/medical', '''
I1IL1llL1Li1iI1lllIi MedicalUseController
iiiLLilL1ILLLIILLLL1 MedicalAnimationController
''','MedicalItemType and HealingProgress method types / MedicalRenderData sampling')

add('client/sound', '''
I1IlLlL1LiIIlIlIl1Ii WeaponInputController
ILlLil1lLI1lLiIi1ll1 AcousticRayTracer
IiliiiillIIll1IIIIIi AnimationEnvironment
IlLiilLL1liLlLI1lLLI OpenAlEnvironmentalEffects
iLiILiLIl1ll1llIllil EnvironmentalAudioChannel
ilI1L1IiLiLlIII1LIli RemoteWeaponAudio
ili1Iiiii1l1IlIi1i11 ReverbEstimator
l1ILIiLllLiL1IiIl1II RemoteAudioState
lIIlllLIL1lL1LlLILII MinecraftSpatialAudioBackend
liI1ILIl1lLll1LiI11i SpatialAudioRuntime
liLLILililLl1li1L1Ll ListenerPositionProvider
liliI1LIllllIIILilll FollowingSoundInstance
lllllIli1lil1LiIll1i SpatialAudioBackend
''','Audio environment interfaces, sound instances, UUID tracking, OpenAL effect structures and acoustic ray method types')

add('common/world', '''
lI1Il1Ll1I1lI1i11Ill GlassBreaking
lIlILlIili11iIl1lL11 MeleeAttackVolume
''','Block snapshots/collision raycasts and bounding volume construction with attack definition')

add('resources', '''
i1i1llLiIliIiIL1L1LI ResourceStreamProvider
l1i1LLLIIL111ll1l1LL ResourceBytesSupplier
lIlLiLLlIli1lilLL1Ll ResourceByteCache
iiLllLLlI1L11i1i1ll1 ShaderPackTexturePaths
''','Functional interfaces returning resource streams/bytes and synchronized resource byte cache')

add('common/weapon', '''
i1LLIi1llllII1iiI1I1 AttackRequestEntry
''','Queued request entry with Object identity and long timestamp; AttackRequestGate IdentityHashMap/ArrayDeque use')

add('client/screen', '''
ILIiiILLlILLIlli1iil DisclaimerAcceptance
iiiLL1i1LL11iLili11L UserAcceptancePreferences
''','disclaimer-accepted.txt string and path/boolean persisted preferences methods')

add('internal', '''
IlIIllIi1Ii1L1i1lil1 MaterialKindSwitchTable
iiIlILlI1lLliiiiLIiI MaterialEffectSwitchTable
lIiLLiLIIii1lILlIliL LimbBoneSwitchTable
''','Compiler synthetic class with static int[] enum switch table; specific enum inferred from field initialization')

add('client/animation', '''
IIiii1iIiLiIIliILIlL ReflectiveSkeletonBone
''','Skeleton hierarchy, parent pointer, translation/rotation/scale and PlayerBone mapping fields')

add('client', '''
ILlLil1lLI1lLiIi1ll1 AcousticRayTracer
''','Functional acoustic ray interface; returns distance/reflectivity/transmission')

add('client/animation', '''
lI11liILlLliili11liL RemoteAnimationState
''','Remote player animation state fields: weapon, medical item, timeline, player pose controller, synced animation')

add('client/render', '''
ili1lLL1iiIiLllL1LIL ColorRgba
lli1liLliIllLIlIi11L MaterialDefinitionRegistry
''','Static singleton List and material effect/texture definition call graph')

add('internal/jnic/lzma', '''
y LzmaDecoder
f LiteralProbabilityModel
H LzmaState
O LiteralDecoder
l LiteralSubdecoder
x LiteralContext
P LengthProbabilityModel
E LzmaProbabilityModel
z RangeDecoder
I LengthDecoder
h LzDictionary
S BufferedRangeDecoder
''','Recognized XZ LZMA decoder structure: probability arrays, range decode, literal/length models and dictionary')

add('internal/jnic', '''
JNICLoader Lzma2NativeLibraryLoader
''','InputStream implementing LZMA2 blocks and embedded native library extraction/init')

def write():
    lines=['original\treadable\tevidence']
    for original,(readable,reason) in sorted(mapping.items()):
        lines.append(original+'\t'+readable+'\t'+reason)
    (OUT/'class-mappings.tsv').write_text('\n'.join(lines)+'\n',encoding='utf-8')
    unresolved=[c for c in classes if c['name'] not in mapping]
    (OUT/'unmapped-classes.json').write_text(json.dumps(unresolved,ensure_ascii=False,indent=2),encoding='utf-8')
    print('mapped',len(mapping),'unmapped',len(unresolved))
    for c in unresolved:
        inbound=[mapping[x['name']][0].removeprefix('blockdelta/') for x in classes if x['name'] in mapping and any(r['owner']==c['name'] for r in x['references'])]
        out=[mapping[r['owner']][0].removeprefix('blockdelta/') for r in c['references'] if r['owner'] in mapping]
        print(c['name'].split('/')[-1],'in:',','.join(dict.fromkeys(inbound)),'out:',','.join(dict.fromkeys(out)))

if __name__=='__main__': write()
