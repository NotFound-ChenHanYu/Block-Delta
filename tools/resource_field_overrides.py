"""Evidence-backed field naming overrides for the uppercase-I class shard."""
import json
from pathlib import Path

BASE = Path(__file__).resolve().parents[1] / "analysis" / "java"
NAMES = {
    "WeaponAnimationController": {
        "IIiIiIiIiiI1111ll11l": "lastAttackTime", "liIilI1IllIii1lI1iiI": "attackCooldownEndTime",
        "llLLi1lllLiiLliiL1il": "currentBlendDuration", "iIlI1iiILLiI1ILI1Ll1": "clipStartTime",
        "I1lIlLLIIliL1iliiiLL": "attackVariantCount", "Ill1IiiLIiIl1lilLiiI": "currentClipName",
        "il11iLL1I1iLlILiiIll": "bufferedAttackExpiresAt", "IIilLiL1IIIIll1111Ii": "equipStartTime",
        "llILl1IILi1LLillliiL": "nextAttackIndex", "Il1LiLIIl1illi1lIIlI": "TIME_EPSILON",
        "l1lLLII1iLlllLlLLLI1": "bufferedAttackIndex", "llI1IllIlIIilI1lI11l": "DEFAULT_RECOVERY_SECONDS",
        "lL11ILIl11lL1iiLIIIl": "equipReadyTime", "I1lIIi1iIIIi1IiiIIl1": "restartAttackChain",
        "i1ilill1llllll1iILLi": "animationSerial",
    },
    "MedicalUseController": {
        "I1IIiill111l1LlLiiII": "totalTreatmentSeconds", "lI1ilLlL111I1IIiL1LL": "remainingTreatmentSeconds",
        "liLlL1Liil1iliL1LlII": "activeItem", "I1IL1IiILIII1LillIii": "lastUseTicks",
        "IILl1LiLiLLIlI1liil1": "preparationTicks", "IliIIiLIIiLLlLIL111I": "activeLevel",
        "i1lliiiliIIlILLlilLi": "treatmentEndTick", "iiLI1111IIllii1ILlIi": "treatmentProgress",
        "IlI1I11LLiiiIIlIlIII": "selectedSlot", "ILIiilIi11ilIiiL1i11": "activePlayer",
    },
    "PalmRigSettings": {
        "iLLL1ILLlIlIILLiLi11": "DEFAULT_LEFT_PALM_OFFSET", "iLi1IIlilIiL1II1IIii": "DEFAULT_RIGHT_PALM_OFFSET",
    },
    "WeaponFormSelection": {
        "iliiIL1LlLILL1i1IIi1": "lastFormChangeRequestId", "liLlLlIL1lLlLiIilLIL": "equippedItemIdentity",
        "lIi1lLl1l1LLILIlIIll": "activeLevel", "i11ILl1LILiiIIIlill1": "formChangeStage",
        "IlIIli1iL1LIiLil1I1I": "activePlayer", "l1iLLILlIl1LIIiILILI": "selectedForm",
        "iiL1lilIll111II1Ll1L": "synchronizedRequestId",
    },
    "WeaponInputController": {
        "IiIiL1Iiiii1lLl1i1li": "attackStartTime", "II1il1ili1l1liLiIi11": "clipPlayerForm",
        "I1Li1iLLliLIliIl11ll": "itemIdentity", "liil1i1iiIL1lLIIll1L": "attackAccepted",
        "il1LliLLIiI1iLIIiLlL": "playedSoundEventIndices", "IlLII1Ii1IllIIiILl1i": "equipStartTime",
        "lIil1iL1liiliilILiii": "inspectOnEquip", "i1i1l1iLi1lLLLIliLIi": "lastSoundAnimationSerial",
        "I1L1iliI1LiliILL1LL1": "displayForm", "I1I1lILILii1IL1LII1I": "damageRequestSent",
        "II11Liiiiil1ll11iL1L": "activeAttackIndex", "ll1lILiIliILiIiL1IlL": "attackRequestId",
    },
    "ItemInstanceState": {
        "liilL1ILi1IilI1IlL11": "drawn", "Ilii1i1LII11I1liIl1i": "lastRequestId",
        "lILi11iLIlIlI11i1IlI": "scheduledDrawTime",
    },
    "DisclaimerKeyState": {"l1i1iiLIiL1i1IIlILii": "currentTimeMillis", "iiL11liIli1liilLillL": "ACCEPTANCE_DELAY_MILLIS"},
    "ProtectedPackResources": {"iLI1iLIIlIlLLiI1l1I1": "containsProtectedBundle"},
    "ModKeyBindings": {
        "lliI1illIlIli1iiLLil": "FINE_ANIMATIONS", "i1llI1lLLlLiIi1iILll": "CRAWL", "liI11L1LL1liLiIl111I": "INSPECT",
    },
    "InputRepeatGate": {
        "IL1l1iii11lI1l1i1LlI": "activeInputIdentity", "iiI1Li1i1111ilIl1lll": "inputStartTime",
        "IiL11L1iIiLLLLli1IL1": "repeatStartTime", "lLILl1il1I11LlI11ii1": "triggered",
    },
    "WeaponItemModel": {
        "l1llliIiLi11LiILIli1": "thirdPersonExtents", "IiiiIliL1llLlLLlil1i": "firstPersonExtents",
        "IilL1ILIiiLIIi1iiI1L": "inventoryExtents",
    },
    "WeaponFormGeometry": {
        "iI1LiLL1LiIIl1lli1iL": "INVENTORY_DEPTH_MARGIN", "i1llliLiiIIiiliIL11L": "SQRT_HALF",
        "iliIIILiIi11IIliLLi1": "DISPLAY_MODEL_SCALE",
    },
    "FormCycleState": {"ILiLIlii1Ill1LIiiiLi": "availableForms", "iilllLi1LLlLI1l1IIll": "selectedFormIndex"},
    "ShaderPackTextureGenerator": {
        "ILLIiIilillILli11IL1": "SHADERPACK_PATH_SEGMENT", "i1il1LIlI1lilLIllLlL": "MAX_TEXTURE_DIMENSION",
        "lLL1LiliLL1l1L11IILL": "BLURRED_TEXTURE_METADATA", "I1LiiiLli1IIliLIlii1": "MIN_TRANSLUCENT_ALPHA",
        "IIlLiillLli1iiLIiL11": "MIN_TRANSLUCENT_ALPHA_BYTE", "li1LiI1i1L1IIi1ill1L": "WEAPON_TEXTURE_PREFIX",
    },
    "ReflectiveSkeletonBone": {
        "I1IllILIl1iI1LLl1lil": "hierarchyDepth", "liIILiLILLILlLl11L1i": "name",
        "i1l11i1IIlliLllLiI1l": "poseArrayOffset", "lLiIIiI11IilIliliIIi": "bindRotation",
        "lII11IllILi1L11Ilill": "bindPivot",
    },
    "WeaponRenderPipelines": {"IlIll1iiL1iLllL11l1I": "MATERIAL_SAMPLER_LAYOUT", "llIlLLLI1LiL1l1lll1l": "SCREEN_SAMPLER_LAYOUT"},
    "MaterialEffectRenderer": {
        "ILIIliLll1ILi1LiLLii": "FLOW_PATTERN_TEXTURE", "iLILilLlii1Li1L1IILi": "DEFAULT_PURPLE_ENERGY_COLOR",
        "iiliI1ili1IIilil1iil": "SRGB_TO_LINEAR", "IIiLlliIlIiiLLll1ILi": "NOISE_PATTERN_TEXTURE",
        "iil1IIlllI1lLIiiIILi": "SPECIAL_MASK_TEXTURE", "liiiIii1Ii11IiIILLli": "TWO_PI",
        "iIiILL1iilIlLIIlIiii": "ENERGY_PATTERN_TEXTURE", "IIiI1IIiLLl11IlIilii": "DEFAULT_CAUSTICS_COLOR",
        "l1I1liii1iLil1LiiLiI": "DEFAULT_GEM_COLOR", "ii1IlilL1lli11iLLi1I": "DEFAULT_CYAN_ENERGY_COLOR",
        "iIiIl1l1LiI1LliliL11": "WHITE_COLOR", "iLl1iLliiiL1iL1iIl1l": "LINEAR_TO_SRGB", "ll1lIiLL1l1ILI1lLLii": "WHITE_RGB",
    },
    "EquippedItemController": {
        "iL1LliLiliIIII1Il1Ll": "selectedSlot", "Iil1iIL1LIlLll1I1lI1": "offhandItemState",
        "iLI1ii1LLlIli11IiiiL": "activeOwnerIdentity", "I11lIlLlillL1lL1llil": "initialized",
        "i1IIiiII1lL1IiLlll1L": "initialDrawnState",
    },
    "DisclaimerAcceptance": {"lilLLII1LL1i1ii1I1Li": "ACCEPTANCE_FILE_NAME", "i1Ili1iI1il1LILILi11": "DISCLAIMER_PARAGRAPHS", "lllI1lI1ll1LlLLIIIii": "DISCLAIMER_TITLE"},
    "PlayerPoseController": {
        "iil1lLIiI1iIIiii11LL": "actionDuration", "Ii1LILllLLILiii1Ll1l": "weaponPoseBlendStartTime",
        "iiLILilL1l1IIii1iii1": "actionClip", "IliLl1liLiILlLilILLI": "rightHandBoneIndices",
        "IllLLi1LlliL1LLi1Ii1": "locomotionBlendSource", "l1I1lLi1iIIiiLLIiLLl": "locomotionTransitionClip",
        "lLliLIiiIilLliLlilIL": "postureBlendStartTime", "lLI1iIiILi1iiLl1LiIl": "locomotionClipStartTime",
        "iLlL1ilIILIiL111il11": "locomotionTransitionStartTime", "ililIIIll1IIi1Il1Il1": "lastLocomotionUpdateTime",
        "Il1illlIL1lL1Li1Ll1l": "postureBlendSource", "lLl11IIILlili11IIL11": "weaponForm",
        "iL1LL1l1IiLlIliiiLIL": "locomotionPhaseStartTime", "iL1lLiIiLLlLIii11LlI": "locomotionClip",
        "IIIllIIiil1lILiILI1i": "actionName", "lIIILlLILl1i1lIi1111": "locomotionBlendStartTime",
        "I1iL111li11I1I1l1LII": "actionStartTime", "illIIIli1il1I111llIi": "actionPlaybackRate",
        "l1iLLIIllIilI11lLiLl": "armScale", "ILILiII1ILIIL1li1L1L": "weaponIdentifier",
        "lIILlii1II1ILlIl1iI1": "referenceBodyPose", "II1iLiILlLiiiIii1IlI": "specialPoseUpdateTime",
        "ILl11LLLIIL1lllLIiil": "DIRECTION_SUFFIXES",
    },
    "MedicalItemType": {
        "liLL1iLillIILli1lIlL": "HEALTH_POINTS_PER_UNIT", "i1II1IL1111Ii1Lii11I": "preparationTicks",
        "i11lLiI11lLl1l11i11L": "healingRatePerSecond", "l1iiILLIiiILIllI1IiL": "capacity",
        "lLI111IIiI1lliiLLlI1": "useAnimationVariant", "iLLll1I1LII1I11lILIi": "itemPath",
        "IiiIlLLll1lILiILI1IL": "MAX_USE_DURATION_TICKS", "lLLIli1LlLLlllil1iIi": "PROTECTION_NOTICE",
    },
    "PropPoseSnapshot": {"ILi1LlII1I1LILllIiLI": "propPoses", "lli11L1L1IllliLIL1il": "mirroredPropPoses"},
    "OpenAlEnvironmentalEffects": {
        "IliilIlLLLIlI11IiiLi": "failed", "iLLi1li1IIl1lL1iiIIL": "auxiliaryEffectSlot",
        "lLLI1IliIILLLiILlllI": "audioContext", "ii1llLILllI1I11Iilil": "reverbEffect",
        "lIL1I1LllLilI1LlIL1L": "lowPassFilter", "l1l111Li11L1lIIllIii": "reverbDecaySeconds",
        "lI1liiIIIi1liiI11il1": "reverbLeaseAcquired", "lLllLLI1i1IiIL1iIL1i": "auxiliarySendsAvailable",
    },
}

rows = []
for cls in json.loads((BASE / "unmapped-members.json").read_text("utf-8")):
    if not cls["name"].startswith("iLlLlIi11ILiilIi1l1i/") or not cls["name"].split("/")[-1].startswith("I"):
        continue
    names = NAMES.get(cls["readable"].split("/")[-1], {})
    for field in cls["fields"]:
        if field["name"] in names:
            rows.append("\t".join(["field", cls["name"], field["name"], field["desc"], names[field["name"]],
                "Role inferred from Procyon method bodies, constructor arguments, call sites and constant values in " + cls["readable"]]))
(BASE / "field-overrides-resources.tsv").write_text("\n".join(rows) + "\n", encoding="utf-8")
print(f"Wrote {len(rows)} field overrides")
