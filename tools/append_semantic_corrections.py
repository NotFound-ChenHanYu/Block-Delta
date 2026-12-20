"""Append bytecode/source-reviewed semantic naming corrections for central remapping."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
base = ROOT / "analysis/java"
changes = json.loads((base / "semantic-corrections.json").read_text(encoding="utf-8-sig"))
fields = json.loads((base / "semantic-field-corrections.json").read_text(encoding="utf-8-sig"))


def add(kind, owner, old, new, descriptor=None, evidence="", target=None):
    row = {"kind": kind, "oldOwnerReadable": owner,
           "newOwnerReadable": target or owner, "oldName": old, "newName": new}
    if descriptor:
        row["descriptor"] = descriptor
    row["evidence"] = evidence
    collection = fields if kind == "field" else changes
    key = (kind, owner, old, descriptor)
    if not any((c["kind"], c["oldOwnerReadable"], c["oldName"], c.get("descriptor")) == key for c in collection):
        collection.append(row)


owner = "blockdelta/client/animation/PlayerPose"
transform = "()Lblockdelta/client/animation/TransformComponents;"
for old, new in [("bodyTransform", "leftLegTransform"),
                 ("rightArmTransform", "headTransform"),
                 ("leftArmTransform", "rightArmTransform"),
                 ("headTransform", "rightLegTransform"),
                 ("hipsTransform", "bodyTransform"),
                 ("rightLegTransform", "hipsTransform"),
                 ("leftLegTransform", "leftArmTransform")]:
    add("method", owner, old, new, transform, "Returns the already-reviewed " + new + " backing field.")
for old, new in [("weaponId", "clipName"), ("form", "weaponId"), ("clip", "formId")]:
    add("method", owner, old, new, "()Ljava/lang/String;", "Returns the already-reviewed " + new + " backing field.")
add("method", owner, "time", "elapsedSeconds", "()D", "Returns elapsedSeconds field.")
add("method", owner, "copy", "mirrored", "()Lblockdelta/client/animation/PlayerPose;", "Swaps left/right limb bones, negates translation X and quaternion Y/Z, and mirrors both weapon matrices.")
add("method", owner, "copyTransform", "mirrorTransform", "(Lblockdelta/client/animation/TransformComponents;)Lblockdelta/client/animation/TransformComponents;", "Negates translation X and quaternion Y/Z to mirror across the YZ plane.")
add("method", owner, "blend", "withTransition", "(Lblockdelta/client/animation/PlayerPose;FLblockdelta/client/animation/PropPoseSnapshot;)Lblockdelta/client/animation/PlayerPose;", "Returns the same pose values with a new PoseTransition; does not numerically blend bones.")
add("method", owner, "rightHandMatrix", "weaponTransform", "()Lorg/joml/Matrix4f;", "Returns a defensive copy of weaponTransform.")
add("method", owner, "leftHandMatrix", "offHandWeaponTransform", "()Lorg/joml/Matrix4f;", "Returns a defensive copy of offHandWeaponTransform.")

owner = "blockdelta/client/animation/SkeletonMeshData"
add("method", owner, "boundsMin", "boundsMax", "()Lorg/joml/Vector3f;", "Returns boundsMax field.")
add("method", owner, "boundsMax", "boundsMin", "()Lorg/joml/Vector3f;", "Returns boundsMin field.")
add("field", owner, "boneCount", "bones", "[Lblockdelta/client/animation/SkeletonBone;", "Array stores skeleton bones; boneCount() correctly returns its length.")
add("method", "blockdelta/common/medical/MedicalAnimationController", "treatmentStage", "selectedSlot", "()I", "Returns selectedSlot field, not a medical treatment stage.")

environment_names = [
    ("currentPlayer", "currentLevel", "()Ljava/lang/Object;", "Implementation returns Minecraft.level."),
    ("equipDown", "canSendAttackRequests", "()Z", "Implementation checks connection and ClientPlayNetworking.canSend(WeaponAttackRequestPayload.TYPE)."),
    ("resolveWeapon", "playOneShotSound", "(Ljava/lang/String;)Ljava/lang/Object;", "Implementation delegates to non-spatial sound playback with looping=false."),
    ("playSound", "heldItemIdentity", "(Ljava/lang/String;Z)Ljava/lang/Object;", "Implementation returns ServerAttackRequests.itemIdentity for main/offhand stack."),
    ("resolveEquippedItem", "playSound", "(Ljava/lang/String;ZZ)Ljava/lang/Object;", "Implementation plays a registered sound, with looping and spatial-audio flags."),
    ("playSequenceSound", "playNonSpatialSound", "(Ljava/lang/String;Z)Ljava/lang/Object;", "Implementation delegates sound playback with spatial=false."),
    ("preloadSounds", "preloadTextures", "(Lblockdelta/common/weapon/WeaponDefinition;Ljava/util/Set;)V", "Implementation resolves weapon texture paths and loads each through TextureManager."),
    ("inspectDown", "shadersDisabled", "()Z", "Implementation returns !IrisShaderIntegration.shadersEnabled()."),
    ("attackDown", "isPrivateSingleplayer", "()Z", "Implementation delegates private, unpublished integrated-server check."),
    ("sendAnimationRequest", "onAttackDamageTime", "(Ljava/lang/String;ZIJ)V", "Called once when an accepted attack reaches damageDelay; implementation applies the pending drawn-form state, with no network send."),
]
for owner in ["blockdelta/client/sound/AnimationEnvironment", "blockdelta/client/MinecraftAnimationEnvironment"]:
    for old, new, descriptor, evidence in environment_names:
        add("method", owner, old, new, descriptor, evidence + " Rename the full interface/implementation override group.")
add("method", "blockdelta/common/weapon/WeaponFormSelection", "applyFormSelection", "applyDrawnFormAtDamageTime", "(Ljava/lang/String;ZIJ)V", "Handles stage-three damage-time callback, validates request and held item identity, then writes drawn form.")

for old_owner, new_owner, old, new in [
    ("blockdelta/client/animation/InspectSelection", "blockdelta/common/config/EquipSelection", "InspectSelection", "EquipSelection"),
    ("blockdelta/common/config/InspectMode", "blockdelta/common/config/EquipMode", "InspectMode", "EquipMode"),
    ("blockdelta/client/screen/UserAcceptancePreferences", "blockdelta/client/PlayerAnimationPreferences", "UserAcceptancePreferences", "PlayerAnimationPreferences"),
]:
    add("class", old_owner, old, new, evidence=("ConfigurationStore serializes this selection under equip and uses specialEquipProbability."
        if old != "UserAcceptancePreferences" else "Persists fineAnimations and sdlDefaultsMigrated in config/blockdelta.json; unrelated to disclaimer acceptance."), target=new_owner)

owner = "blockdelta/common/config/ModConfiguration"
add("method", owner, "withWeaponInspectSelection", "withEquipSelection", "(Lblockdelta/common/weapon/WeaponDefinition;Lblockdelta/client/animation/InspectSelection;)Lblockdelta/common/config/ModConfiguration;", "Updates selection serialized under equip, used by requestEquip().")
add("method", owner, "weaponInspectSelection", "equipSelection", "(Lblockdelta/common/weapon/WeaponDefinition;)Lblockdelta/client/animation/InspectSelection;", "Reads special equip selection, not inspect animation selection.")

owner = "blockdelta/common/config/ConfigurationStore"
config_type = "Lblockdelta/common/config/ModConfiguration;"
for old, new, evidence in [("load", "current", "Returns current in-memory configuration without file I/O."),
                           ("configuration", "defaultConfiguration", "Returns immutable default configuration."),
                           ("defaults", "createDefaults", "Constructs default settings and equip selections.")]:
    add("method", owner, old, new, "()" + config_type, evidence)
add("field", owner, "load", "currentConfiguration", config_type, "Volatile current in-memory settings.")
add("field", owner, "configuration", "defaultConfiguration", config_type, "Static final default settings.")

owner = "blockdelta/common/config/EffectiveConfiguration"
for old, new, evidence in [("isClientConfigured", "isPrivateSingleplayer", "Checks integrated server exists and is neither dedicated nor published."),
                           ("glassBreakingEnabled", "canEditGameplaySettings", "ConfigurationScreen passes this as applyConfiguration first boolean to permit changing medical/equip gameplay settings."),
                           ("usesServerConfiguration", "canEditGlassBreaking", "ConfigurationScreen passes this as applyConfiguration second boolean to permit changing glass-breaking setting.")]:
    add("method", owner, old, new, "()Z", evidence)

owner = "blockdelta/client/screen/UserAcceptancePreferences"
target = "blockdelta/client/PlayerAnimationPreferences"
for kind, old, new, descriptor, evidence in [
    ("method", "accepted", "fineAnimations", "()Z", "Reads fineAnimations JSON setting and controls fine_animations_on/off overlay."),
    ("method", "setAccepted", "setFineAnimations", "(Z)V", "Updates fineAnimations JSON setting."),
    ("method", "acknowledged", "sdlDefaultsMigrated", "()Z", "Reads sdlDefaultsMigrated JSON setting."),
    ("method", "acknowledge", "markSdlDefaultsMigrated", "()V", "Sets sdlDefaultsMigrated JSON setting true after the one-time key migration."),
    ("field", "accepted", "fineAnimations", "Z", "Stores fineAnimations JSON setting."),
    ("field", "acknowledged", "sdlDefaultsMigrated", "Z", "Stores sdlDefaultsMigrated JSON setting."),
]:
    add(kind, owner, old, new, descriptor, evidence, target)

for filename, value in [("semantic-corrections.json", changes), ("semantic-field-corrections.json", fields)]:
    (base / filename).write_text(json.dumps(value, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
print(f"{len(changes)} class/method corrections; {len(fields)} field corrections")
