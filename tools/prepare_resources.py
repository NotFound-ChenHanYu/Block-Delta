"""Assemble verified plaintext assets and UTF-8 Fabric metadata with consistent names."""
import json
import pathlib
import shutil
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[1]
SAMPLE = ROOT.parent / 'blockdelta-fabric-26.3-1.1-windows-x86_64.jar'

def main():
    mappings = {}
    for row in (ROOT / 'analysis/java/class-mappings.tsv').read_text('utf-8-sig').splitlines():
        parts = row.split('\t')
        if len(parts) >= 2 and '/' in parts[0]:
            mappings[parts[0]] = parts[1]
    target = ROOT / 'src/main/resources'
    target.mkdir(parents=True, exist_ok=True)
    for name in ('plain-resources', 'recovered-resources'):
        shutil.copytree(ROOT / 'analysis/resources' / name, target, dirs_exist_ok=True)
    with zipfile.ZipFile(SAMPLE) as archive:
        metadata = json.loads(archive.read('fabric.mod.json'))
        metadata['version'] = '1.1-deobf'
        metadata['description'] = 'Block Delta：为 Minecraft 提供近战武器、医疗物品、动画与渲染内容。'
        metadata['entrypoints'] = {kind: [mappings[item.replace('.', '/')].replace('/', '.') for item in entries]
                                   for kind, entries in metadata['entrypoints'].items()}
        metadata['custom'] = {'blockdelta:reconstruction': 'Semantic names inferred from bytecode; resources authenticated against original bundle.'}
        (target / 'fabric.mod.json').write_text(json.dumps(metadata, ensure_ascii=False, indent=2) + '\n', 'utf-8')
        for filename in metadata['mixins']:
            config = json.loads(archive.read(filename))
            old_package = config['package'].replace('.', '/')
            groups = {key: [mappings[old_package + '/' + item] for item in config[key]]
                      for key in ('client', 'mixins', 'server') if key in config}
            packages = [item.rsplit('/', 1)[0].split('/') for group in groups.values() for item in group]
            common = []
            for segments in zip(*packages):
                if len(set(segments)) != 1:
                    break
                common.append(segments[0])
            package = '/'.join(common)
            config['package'] = package.replace('/', '.')
            for key, items in groups.items():
                config[key] = [item[len(package) + 1:].replace('/', '.') for item in items]
            (target / filename).write_text(json.dumps(config, ensure_ascii=False, indent=2) + '\n', 'utf-8')
    print('Resource files:', sum(p.is_file() for p in target.rglob('*')))
    print('Entrypoints:', metadata['entrypoints'])

if __name__ == '__main__':
    main()
