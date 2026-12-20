"""Readable repairs for specific Procyon expressions, with original algorithms preserved."""
import collections
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parents[1]
SRC = ROOT / 'src/main/java/blockdelta/client'

def edit(relative, transform):
    path = SRC / relative
    path.write_text(transform(path.read_text('utf-8')), 'utf-8')

def main():
    mappings = collections.defaultdict(set)
    for row in (ROOT / 'analysis/java/member-mappings.tsv').read_text('utf-8').splitlines()[1:]:
        parts = row.split('\t')
        mappings[parts[2]].add(parts[4])
    older = (ROOT / 'analysis/java/procyon2-source/blockdelta/client/animation/WeaponAssets.java').read_text('utf-8')
    method = re.search(r'(?ms)^    public static List<RenderMesh> loadMeshParts\(.*?^    }', older).group(0)
    method = re.sub(r'\b[iIlL1]{18,24}\b', lambda m: next(iter(mappings[m[0]])) if len(mappings[m[0]]) == 1 else m[0], method)
    method = method.replace('].bind;', '].bind();')
    edit('animation/WeaponAssets.java', lambda t: re.sub(r'(?ms)^    public static List<RenderMesh> loadMeshParts\(.*?^    }', lambda m: method, t))
    edit('animation/WeaponAssets.java', lambda t: t.replace('((Map)this.cameraClipAliases).getOrDefault(s, s)', 'this.cameraClipAliases.getOrDefault(s, s)').replace('(Iterator<Map.Entry>)iterator', '(Iterator)iterator').replace('((Map)map3).put', 'hashMap.put'))
    edit('animation/PlayerAnimationLibrary.java', lambda t: t.replace('Map.Entry<K, JsonElement>', 'Map.Entry<String, JsonElement>'))
    for name in ('PlayerPose.java', 'PlayerPoseController.java'):
        edit('animation/' + name, lambda t: t.replace('(Class<K>)', '(Class)'))
    edit('animation/PropPoseSampler.java', lambda t: re.sub(r'(?m)^        final WeaponDefinition weaponDefinition = .*?;$', '        final WeaponDefinition weaponDefinition = WeaponRegistry.weapons.stream().filter(definition -> definition.weaponId().equals(playerPose.form())).findFirst().orElse(null);', t))
    edit('animation/ReflectiveSkeletonPoseSolver.java', lambda t: t.replace('assignPlayerBone(((Map)hashMap).get(', 'assignPlayerBone((ReflectiveSkeletonBone)((Map)hashMap).get(').replace('        return false;\n        b = true;\n        return b;', '        return false;'))
    edit('animation/WeaponAnimationController.java', lambda t: t.replace('this.transition() =', 'this.transition ='))
    def fix_timing(text):
        lines = text.splitlines()
        for i, line in enumerate(lines):
            if 'new ClipTiming(finiteParameter,' in line and 'Double.valueOf(Double.valueOf' in line:
                lines[i] = '''                    double recoveryStart = ((Number)hashMap.getOrDefault(entry.getKey(), finiteParameter(asJsonObject3, "recoveryStart", 0.0))).doubleValue();
                    double restartStart = ((Number)hashMap2.getOrDefault(entry.getKey(), finiteParameter(asJsonObject3, "restartStart", finiteParameter / 2.0))).doubleValue();
                    clips.put((String)entry.getKey(), new ClipTiming(finiteParameter, finiteParameter(asJsonObject3, "blendIn", 0.0), finiteParameter(asJsonObject3, "blendOut", 0.0), recoveryStart, restartStart, asJsonObject3.has("damageDelay") ? finiteParameter(asJsonObject3, "damageDelay", 0.0) : -1.0, asJsonObject3.has("attackInterval") ? finiteParameter(asJsonObject3, "attackInterval", 0.0) : -1.0, sounds));'''
        return '\n'.join(lines) + '\n'
    edit('animation/WeaponAnimationController.java', fix_timing)
    edit('ProneCompatibility.java', lambda t: t.replace('Iterator<Class>', 'Iterator<Class<?>>').replace('Map<Object, Integer>', 'Map'))
    edit('screen/DisclaimerScreen.java', lambda t: t.replace('(GuiEventListener)', ''))

if __name__ == '__main__':
    main()
