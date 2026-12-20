"""Repair Procyon source artifacts in the resource and mixin packages.

Usage: python tools/resource_source_repair.py <Java source root>
Only source-level typing/capture repairs are performed; mod logic is retained.
"""
from pathlib import Path
import re
import sys

root = Path(sys.argv[1])
changed = []
for package in ("blockdelta/mixin", "blockdelta/resources"):
    for path in (root / package).glob("*.java"):
        text = path.read_text("utf-8")
        original = text
        if package.endswith("mixin"):
            text = re.sub(r"\(([A-Za-z_$][\w.$<>?]*)\)this\b", lambda match: match.group(0) if match.group(1) == "Object" else "(" + match.group(1) + ")(Object)this", text)
            text = re.sub(r"(?:\(Object\)){2,}", "(Object)", text)
            text = text.replace("(" + path.stem + ")(Object)this", "this")
            text = text.replace("this instanceof final DeformedArmorModel", "(Object)this instanceof final DeformedArmorModel")
            text = text.replace("entity != this", "entity != (Object)this")
            text = text.replace("appendWeaponTooltip(this,", "appendWeaponTooltip((ItemStack)(Object)this,")
            text = text.replace("setReturnValue((Object)", "setReturnValue(")
        text = text.replace(".getKey((Object)", ".getKey(")
        text = text.replace(".accept((Object)identifier, (Object)", ".accept(identifier, ")
        text = text.replace("(Iterator<Map.Entry>)", "(Iterator<?>)")
        if path.name == "SoundEngineMixin.java":
            text = re.sub(
                r"channelHandle\.execute\(channel -> \{\s*final FollowingSoundInstance followingSoundInstance;\s*followingSoundInstance\.environment\(\);\s*\(\(EnvironmentalAudioChannel\)channel\)\.applyEnvironment\(acousticFilterParameters\);\s*\}\);",
                "channelHandle.execute(channel -> ((EnvironmentalAudioChannel)channel).applyEnvironment(((FollowingSoundInstance)soundInstance).environment()));",
                text)
        if path.name == "MinecraftMixin.java":
            text = text.replace("setReturnValue(0)", "setReturnValue(false)")
        if path.name == "ProtectedPackResources.java":
            start = text.find("private byte[] ")
            end = text.find("public IoSupplier<InputStream> getRootResource", start)
            if start >= 0 and end >= 0:
                body = text[start:end]
                body = body.replace("materialDefinition2", "materialDefinition").replace("ioSupplier2", "ioSupplier")
                body = re.sub(
                    r"(\(\(ResourceProvider\).*?\.getResource\(\(Identifier\)identifierForPath\(s2\)\));\s*final Optional optional;",
                    r"final Optional<Resource> optional = \1;", body)
                text = text[:start] + body + text[end:]
            text = text.replace("(Stream<Object>)", "(Stream<String>)").replace("hasProtectedResource(packType2,", "hasProtectedResource(packType,")
            text = text.replace("loadMaterialResource(materialDefinition2, (IoSupplier<InputStream>)(IoSupplier)ioSupplier2)", "loadMaterialResource(materialPath, (IoSupplier<InputStream>)(IoSupplier)resource2)")
            text = text.replace("return (IoSupplier<InputStream>)((((MaterialDefinition)materialPath).kind() == MaterialTextureKind.SPECULAR) ? null : ShaderPackTextureGenerator::emptyTexture);", "return ((MaterialDefinition)materialPath).kind() == MaterialTextureKind.SPECULAR ? null : ShaderPackTextureGenerator::emptyTexture;")
        if text != original:
            path.write_text(text, encoding="utf-8")
            changed.append(str(path.relative_to(root)))
print(f"Repaired {len(changed)} files")
print("\n".join(changed))
