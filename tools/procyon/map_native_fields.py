"""Reviewed field-role overrides from Procyon output, keyed by original owners."""
import csv
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[2]
SHARD = json.loads((ROOT/'tools/procyon/field-shard.json').read_text(encoding='utf8'))
NAMES = {
0: 'poseInitialized',
1: 'lastLevel',
2: 'lastSelectedSlot lastPlayer offHandAnimation mainHandAnimation requestSequence lastLevel inspectWasDown PROTECTION_NOTICE',
3: 'initialized',
4: 'localPlayerIdSupplier currentLevel currentDimension',
5: 'TRANSFORM_TOLERANCE_UPPER TRANSFORM_TOLERANCE_LOWER',
6: 'MIN_SCALE_MULTIPLIER MAX_SCALE_MULTIPLIER PROTECTION_NOTICE',
7: 'CONTENT_PADDING BUTTON_GAP BOTTOM_PADDING COMMUNITY_INVITE_URL MIN_PANEL_WIDTH footerLines draggingScrollbar developmentPreview disclaimerLines scrollOffset SUPPORT_INVITE_URL',
8: 'requestKey lastRequestTick',
9: 'thirdPersonAssets firstPersonAssets displayAssets',
10: 'KEY_FILTER_SCHEMA DEFAULT_MEDICAL_SETTING MIN_MEDICAL_SETTING MEDICAL_FILTER_VALUE MEDICAL_SETTING_LABEL',
11: 'resourceRootsByForm animationSettingsByForm clipNamesByForm soundNamesByForm',
12: 'INSTANCE_TAG_KEY FORM_TAG_KEY',
13: 'boundsMin boundsMax jointIndices',
14: 'splitMeshCache defaultMeshCache',
15: 'wasEquipped lastSelectedSlot lastFormRevision',
16: 'usingServerConfiguration TAB_COUNT selectedMedicalItem glassBreakingEnabled selectedTab statusTranslationKey',
17: 'lastLevel',
18: 'attackStage nextAttackTime lastRequestSequence equipReadyTime attackStartTime',
19: 'currentRequestKey acceptedCount MAX_DUPLICATE_REQUESTS',
20: 'GENERATED_TEXTURE_PATHS',
21: 'indicesByQualityAndMesh meshesByQuality originalMeshes',
22: 'lastClipName equipStartTime entryHandPose exitBonePose lastSampledItem selectedItem usingMedicalItem exitHandPose exitStartTime activeItem selectedSlot itemIdentity wasProne ownerIdentity entryBonePose equipTransitionPending useStartTime TRANSITION_DURATION',
23: 'currentLevel currentDimension SOUND_EVENT_GRACE_SECONDS',
24: 'parentIndices resourcePath',
25: 'crawlingPlayers setProneMethod compatibilityInitialized setPronePartMethod pronePartValues',
26: 'lastTick remainingBudget MAX_REQUESTS_PER_TICK',
27: 'REFERENCE_MAGIC',
28: 'REVERB_RAY_COUNT UPDATE_INTERVAL_TICKS RAY_DISTANCE',
29: 'W07 W01 W05 W12 W06 W09 W13 W19 W15 W14 W16 W17 W18 W08 W04 W03 W11 W10 W02 MOD_ID PROTECTION_NOTICE',
30: 'lastRevision equipSoundPlayed loopingSound serverElapsed clipName clipStartTime activeClipSounds playedSoundEventIndices medicalStartTime previousClipName fadingSounds lastUpdateTime medicalClipName medicalActive',
31: 'loopingClips MAX_VERTEX_VALUES MAX_MESHES MAX_VERTICES bladeBoneTracks MAX_ANIMATION_FRAMES resourceRoot handBoneTracks clipAliases MAX_RESOURCE_BYTES MAX_JOINT_INFLUENCES MAX_BONES cameraClipAliases PROTECTION_NOTICE',
32: 'parentIndices boneIndices upperBodyMask boneNames',
33: 'rightLegTransform weaponTransform rightArmTransform clipName elapsedSeconds leftArmTransform bodyTransform offHandWeaponTransform weaponId formId leftLegTransform hipsTransform headTransform',
34: 'textureU textureV positionY positionX positionZ',
35: 'pendingClip medicalEquipStartTime sampledMedicalItem pendingForm animationEnabled medicalElapsedOffset pendingOffhand medicalDurationTicks lastMedicalElapsed lastMedicalClip exitMedicalItem medicalExitStartTime medicalClipStartTime usingMedicalItem displayForm lastMedicalProne lastRevision selectedSlot lastServerTime pendingWeaponId pendingAnimation selectedMedicalItem wasUsingMedicalItem offhand pendingClipStartTime',
36: 'BLOCK_BREAK_EVENT',
37: 'sourceNormal sourcePosition transformedVector',
38: 'lastConnection serverSupportsAnimations lastLevel requestSequence',
39: 'unsupportedModels',
40: 'halfWidth halfDepth center EPSILON axisY axisZ axisX halfHeight',
41: 'MAX_ENTRY_BYTES MAX_CACHE_BYTES entries cachedBytes',
42: 'argbColor alpha bandWidth intensity bandCenter rgbColor',
43: 'equippedInstance formId levelIdentity lastRequestSequence selectedSlot PROTECTION_NOTICE',
44: 'rightLegMesh slimModel leftLegMesh',
45: 'positions normals textureCoordinates triangleIndices',
46: 'filenameSuffix',
47: 'textureKeys',
48: 'currentLevel disabledSupplier lastReverbUpdateTick',
49: 'leftHandRadius leftHandTrack rightHandTrack leftClipCollisions MAX_TRACK_SAMPLES clipAliases MAX_HAND_BONES rightClipCollisions',
50: 'idleHandPose requestedClip initialized movementReferencePose SHOULDER_ALIGNMENT_COSINE useProneClips activeClip proneHandPose clipStartTime transitionFromPose mirrorHands',
51: 'REACH_MULTIPLIER VOLUME_MULTIPLIER',
52: 'unsupportedModels compatibilityDisabled',
53: 'targetAcoustics interpolationEndTick followingEntity spatialAudioEnabled currentAcoustics baseVolume interpolationStartTick',
54: 'MATERIAL_ASSET_IDS',
55: 'scales translations',
56: 'circuitTexture screenPrimaryTexture energyPatternTexture primaryEffectColor effectParameters alphaCutout flowPatternTexture primaryEffectParameter hasBaseTexture noisePatternTexture secondaryEffectParameter detailEffectParameter maskChannel colorMaskChannel secondaryEffectColor specialMaskTexture depthEffectParameter screenSecondaryTexture bladeTexture baseTexture emissiveMaskChannel spaceTexture',
57: 'leftForearm leftUpperArm rightHand rightUpperArm leftHand modelScale rightForearm rootBone',
58: 'offHand activeClip lastUpdateTime equippedInstance animationEnabled levelIdentity initialized clipStartTime accepted equipInterrupted lastRequestSequence clipEndTime revision previousClip formId clipFormId equipStartTime revisionSupplier',
59: 'textureCoordinates normals positions triangleIndices',
}

def main():
    sources = {str(p.relative_to(ROOT)):p.read_text(encoding='utf8').splitlines()
               for p in (ROOT/'tools/procyon/ec-source').rglob('*.java')}
    inventory = {c['name']:c for c in json.loads((ROOT/'analysis/java/inventory.json').read_text(encoding='utf8'))}
    rows=[]
    for index,c in enumerate(SHARD):
        names=NAMES[index].split()
        assert len(names)==len(c['fields']),(index,len(names),len(c['fields']))
        assert len(set(names))==len(names),(index,'duplicate names')
        old_names={f['name'] for f in c['fields']}
        existing={f['name'] for f in inventory[c['name']]['fields']} - old_names
        for field,name in zip(c['fields'],names):
            if name in existing:
                # The readable declaration already owns this role name. Keep a
                # descriptive storage name rather than inventing a numeric suffix.
                name=name+'Value'
            hits=[(path,i,line.strip()) for path,lines in sources.items() for i,line in enumerate(lines)
                  if field['name'] in line and not line.strip().startswith('//')]
            usage=[h for h in hits if ('=' in h[2] or 'return ' in h[2]) and 'PROTECTION_NOTICE' not in h[2]]
            if usage:
                path,line,_=usage[-1]
                evidence=f'Inferred from Procyon receiver/assignment usage: {path}:{line+1}; semantic role {name}'
            elif hits:
                path,line,_=hits[0]
                evidence=f'Inferred from Procyon declaration/initializer: {path}:{line+1}; semantic role {name}'
            else:
                evidence=f'Inferred from class role {c["readable"]}, descriptor {field["desc"]}, constructor position'
            rows.append(['field',c['name'],field['name'],field['desc'],name,evidence])
    output=ROOT/'analysis/java/field-overrides-native.tsv'
    with output.open('w',encoding='utf8',newline='') as stream:
        writer=csv.writer(stream,delimiter='\t',lineterminator='\n')
        writer.writerow(['kind','owner','original','descriptor','readable','evidence']);writer.writerows(rows)
    print(f'{len(rows)} reviewed field overrides -> {output}')

if __name__=='__main__':main()
