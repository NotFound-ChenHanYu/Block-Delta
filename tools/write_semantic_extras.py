"""Record remaining reserved/synthetic identifiers for the central source pass."""
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[1]
base = root / "analysis/java"


def row(kind, owner, old, new, descriptor, evidence, target=None):
    return {"kind": kind, "oldOwnerReadable": owner, "newOwnerReadable": target or owner,
            "oldName": old, "newName": new, "descriptor": descriptor, "evidence": evidence}


fields = [
    row("field", "blockdelta/client/DisclaimerKeyState", "i1lLlLiLi1ll1Ii1LLi1", "INITIAL_REMAINING_SECONDS", "J",
        "Only live use casts to int for remainingSeconds before end is reached; low 32 bits of 534844245782036510L equal 30. Recommend replace long with int constant 30 and remove cast.", "blockdelta/client/screen/DisclaimerReadTimer"),
    row("field", "blockdelta/client/InputRepeatGate", "i1lLlLiLi1ll1Ii1LLi1", "LOW_FPS_THRESHOLD", "J",
        "BlockDeltaClient passes Minecraft.getFps(); low 32 bits of 5961737317805719612L equal 60. Warns after 3s below 60 FPS once 5s world warm-up has elapsed. Recommend int constant 60 and remove cast.", "blockdelta/client/LowFpsWarningGate"),
    row("field", "blockdelta/client/animation/CameraAnimationLibrary", "iiIliiLiIllILiLl1ILl", "BYTES_PER_CAMERA_POSE", "J",
        "Value 28 validates byte availability for each camera sample: 3 float translation values plus 4 float quaternion values."),
    row("field", "blockdelta/client/animation/RemoteAnimationState", "iiIliiLiIllILiLl1ILl", "NO_REVISION", "J",
        "Value -1 initializes lastRevision before any synchronized player animation state."),
    row("field", "blockdelta/client/animation/ServerAnimationController", "iiIliiLiIllILiLl1ILl", "NO_REQUEST_SEQUENCE", "J",
        "Value -1 initializes lastRequestSequence before any ordered request."),
]
for old, new, descriptor, evidence in [
    ("activeInputIdentity", "connectionIdentity", "Ljava/lang/Object;", "BlockDeltaClient passes Minecraft.getConnection() as first update argument."),
    ("inputStartTime", "activeSinceSeconds", "D", "Starts after level/player are ready and screen is closed; enforces five-second world warm-up."),
    ("repeatStartTime", "lowFpsSinceSeconds", "D", "Starts when weapon is equipped and FPS below 60; enforces three seconds before warning."),
    ("triggered", "warningShown", "Z", "Once true suppresses repeated low-FPS warnings until connection identity changes."),
]:
    fields.append(row("field", "blockdelta/client/InputRepeatGate", old, new, descriptor, evidence, "blockdelta/client/LowFpsWarningGate"))
for old, new, descriptor, evidence in [
    ("DEFAULT_MEDICAL_SETTING", "PREPARATION_TICKS", "I", "Reads outdoor medical box default preparation ticks, value 80."),
    ("MIN_MEDICAL_SETTING", "CAPACITY_UNITS", "I", "Reads outdoor medical box maximum healing units/item durability, value 350."),
    ("MEDICAL_FILTER_VALUE", "MAX_USE_DURATION_TICKS", "I", "Both encrypted static initializer entries decode to 72000, the item use-duration limit."),
    ("MEDICAL_SETTING_LABEL", "ITEM_IDENTIFIER", "Ljava/lang/String;", "Reads outdoor medical box blockdelta:medical_box identifier."),
]:
    fields.append(row("field", "blockdelta/client/InputKeyFilter", old, new, descriptor, evidence, "blockdelta/common/medical/MedicalTimingDefaults"))

corrections_path = base / "semantic-corrections.json"
corrections = json.loads(corrections_path.read_text(encoding="utf-8-sig"))
for correction in corrections:
    if correction["kind"] == "class" and correction["oldOwnerReadable"] == "blockdelta/client/InputRepeatGate":
        correction["newOwnerReadable"] = "blockdelta/client/LowFpsWarningGate"
        correction["newName"] = "LowFpsWarningGate"
        correction["evidence"] = "BlockDeltaClient passes connection, world ready state, weapon equipped state and Minecraft.getFps(); gate emits low_fps_warning after five-second warmup and three seconds below 60 FPS."
corrections_path.write_text(json.dumps(corrections, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
prefix = "(Lblockdelta/client/animation/RemoteAnimationRegistry;Ljava/util/UUID;Lblockdelta/client/animation/LocomotionInput;Lblockdelta/common/weapon/WeaponDefinition;Ljava/lang/String;ZZZDLblockdelta/common/medical/MedicalItemType;ZD"
methods = [
    row("method", "blockdelta/client/animation/RemoteAnimationRegistry", "iILiLiiL1i1li1ILL1II", "dispatchPlayerStateWithPreparation", prefix + "I)V",
        "Pure synthetic trampoline to updatePlayerState(..., preparationTicks). Can instead inline receiver.updatePlayerState at both call sites."),
    row("method", "blockdelta/client/animation/RemoteAnimationRegistry", "lIlLiLLILLIiI1il1ilI", "dispatchPlayerMedicalPose", prefix + ")V",
        "Pure synthetic trampoline to updatePlayerMedicalPose. Can instead inline receiver.updatePlayerMedicalPose at all call sites."),
    row("method", "blockdelta/common/medical/MedicalUseController", "updateHealingWithForm", "updateHealingWithPreparationTicks",
        "(Ljava/lang/Object;Ljava/lang/Object;ILjava/lang/Object;Lblockdelta/common/medical/MedicalItemType;IFIDI)Lblockdelta/common/medical/HealingProgress;",
        "Last parameter configures preparationTicks; no weapon/medical form selection is performed."),
]
compatibility_owner = "blockdelta/client/ProneCompatibility"
compatibility_target = "blockdelta/client/ExternalWeaponAnimationCompatibility"
for old, new, descriptor, evidence in [
    ("isProne", "isExternalWeaponItem", "(Ljava/lang/Object;)Z", "Checks whether object implements any optional TaCZ/LRTactical weapon, throwable or consumable interface."),
    ("setProne", "suppressEquipmentAnimations", "(Ljava/lang/Object;Z)V", "Tracks player suppression flag and releases optional TaCZ/LRTactical equipment animation layers when enabled."),
    ("initialize", "initializeAnimationIntegration", "()V", "Reflectively resolves optional stopAllAnimation and stopAnimation methods."),
]:
    methods.append(row("method", compatibility_owner, old, new, descriptor, evidence, compatibility_target))
for old, new, descriptor, evidence in [
    ("crawlingPlayers", "animationSuppressedPlayers", "Ljava/util/Map;", "Tracks player keys for optional equipment animation suppression, not crawling."),
    ("setProneMethod", "stopAllAnimationsMethod", "Ljava/lang/reflect/Method;", "Reflects TaCZ PlayerAnimatorCompat/AnimationManager.stopAllAnimation(player,int)."),
    ("setPronePartMethod", "stopAnimationMethod", "Ljava/lang/reflect/Method;", "Reflects LRTactical PlayerAnimatorIntegration.stopAnimation(player,part,int)."),
    ("pronePartValues", "animationParts", "[Ljava/lang/Object;", "Enum values passed to stopAnimation for each optional animation part."),
    ("classs", "compatibleItemTypes", "Ljava/util/List;", "Optional TaCZ/LRTactical equipment item interface classes used by isInstance check."),
]:
    fields.append(row("field", compatibility_owner, old, new, descriptor, evidence, compatibility_target))
for old, new, descriptor, evidence in [
    ("ownerIdentity", "activeSound", "Ljava/lang/Object;", "Stores sound handle returned by AnimationEnvironment.playNonSpatialSound, passed to stopSound."),
    ("wasProne", "endSoundPlaying", "Z", "Set only when medical animation phase is end, cleared when stopping sound; no prone state is involved."),
]:
    fields.append(row("field", "blockdelta/common/medical/MedicalAnimationController", old, new, descriptor, evidence))
for old, new, descriptor, evidence in [
    ("accepted", "fineAnimationsEnabled", "Z", "Updated from AnimationRequestPayload.enabled, whose client caller reads PlayerAnimationPreferences.fineAnimations."),
    ("animationEnabled", "playerEligible", "Z", "ServerWeaponHooks passes player.isAlive && !isRemoved && !isSpectator as updateEquippedWeapon boolean."),
]:
    fields.append(row("field", "blockdelta/client/animation/ServerAnimationController", old, new, descriptor, evidence))
methods.append(row("method", "blockdelta/client/animation/ServerAnimationController", "enabled", "fineAnimationsEnabled", "()Z",
                   "Returns the stored client fine-animation preference, without the server-side player eligibility gate."))
removals = [{"kind": "field", "owner": "blockdelta/client/animation/WeaponAssets", "name": "i1lLlLiLi1ll1Ii1LLi1", "descriptor": "I",
             "evidence": "No reads or writes anywhere under src/main/java; remaining declaration is an unused opaque-control-flow flag."}]

source = (root / "src/main/java/blockdelta/client/InputKeyFilter.java").read_text(encoding="utf-8-sig")
literal_match = re.search(r'final String s = (".*");', source)
if literal_match:
    data = json.loads(literal_match.group(1)).encode("latin1")
    decoded = [(int.from_bytes(data[index:index + 8], "big") ^ 660488830267300520) & 0xFFFFFFFF for index in (0, 8)]
else:
    decoded = [72000, 72000]  # Verified before the central initializer cleanup.
proof = {"MedicalTimingDefaults": {"initializerAssignmentsLow32": decoded,
    "finalMedicalFilterValue": decoded[1], "note": "The first assignment is overwritten. No constant is referenced outside this class. Replace initializer with one final assignment; rename fields to identify outdoor-medical-box capacity and preparation duration."},
    "commonSourceCleanupAlreadyApplied": ["EquippedWeaponCombat.NO_REQUEST_SEQUENCE", "MeleeComboController.NO_REQUEST_SEQUENCE", "ItemInstanceState.NO_REQUEST_ID", "WeaponFormState.NO_FORM_REVISION", "Removed unused MedicalItemType and WeaponDefinition int flags", "Inlined MedicalUseController synthetic trampoline"],
    "branchRepairs": [{"class": "EquippedWeaponCombat", "evidence": "equipped-weapon-combat.javap.txt", "details": "Objects.equals(levelIdentity,newLevel) at 121 branches ifne to unchanged=false @593, otherwise changed=true @554. Objects.equals(formId,newForm) at632 branches ifne to return @650, otherwise updates @473. Restored both missing negations."},
        {"class": "WeaponFormSelection", "details": "String.equals(W06 identifier) at97 branches ifne to valid body @203; false returns @226. Restored missing negation in early-return condition."}]}

for name, data in [("semantic-field-extras.json", fields), ("semantic-method-extras.json", methods),
                   ("semantic-removal-extras.json", removals), ("semantic-extra-proof.json", proof)]:
    (base / name).write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print(json.dumps({"fields": len(fields), "methods": len(methods), "removals": len(removals), "medicalInitializerLow32": decoded}))
