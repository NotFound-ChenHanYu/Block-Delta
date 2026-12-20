"""Audit a rebuilt mod JAR without loading its classes or native code.

Usage: python tools/verify_artifact.py build/libs/blockdelta-deobf-1.1-deobf.jar
The report is written to analysis/final-artifact-verification.json. A nonzero
exit status means at least one structural, metadata or resource check failed.
"""
from __future__ import annotations

import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import re
import struct
import sys
import zipfile

ROOT = Path(__file__).resolve().parents[1]
OBFUSCATED = re.compile(r'(?<![A-Za-z0-9_$])[iIlL1]{18,24}(?![A-Za-z0-9_$])')
ALLOWED_BOOTSTRAPS = {
    'java/lang/invoke/LambdaMetafactory',
    'java/lang/invoke/StringConcatFactory',
    'java/lang/invoke/ConstantBootstraps',
    'java/lang/runtime/ObjectMethods',
    'java/lang/runtime/SwitchBootstraps',
    'java/lang/runtime/TemplateRuntime',
}
REWRITTEN_METADATA = {
    'fabric.mod.json', 'blockdelta.mixins.json', 'blockdelta.compat.mixins.json',
    'META-INF/MANIFEST.MF',
}


class Reader:
    def __init__(self, data: bytes):
        self.data, self.pos = data, 0

    def take(self, size: int) -> bytes:
        if size < 0 or self.pos + size > len(self.data):
            raise ValueError(f'Truncated class at {self.pos}, size {size}')
        value = self.data[self.pos:self.pos+size]
        self.pos += size
        return value

    def u1(self): return self.take(1)[0]
    def u2(self): return struct.unpack('>H', self.take(2))[0]
    def u4(self): return struct.unpack('>I', self.take(4))[0]


def parse_class(data: bytes) -> dict:
    reader = Reader(data)
    if reader.u4() != 0xCAFEBABE:
        raise ValueError('Not a JVM class file')
    minor, major = reader.u2(), reader.u2()
    pool = [None] * reader.u2()
    index = 1
    while index < len(pool):
        tag = reader.u1()
        if tag == 1:
            # JVM modified UTF-8; ASCII identifiers/descriptors have identical
            # encodings. Decode NUL and preserve valid supplementary surrogates.
            value = reader.take(reader.u2()).replace(b'\xc0\x80', b'\0').decode('utf8', 'surrogatepass')
        elif tag in (3, 4): value = reader.take(4)
        elif tag in (5, 6): value = reader.take(8)
        elif tag in (7, 8, 16, 19, 20): value = reader.u2()
        elif tag in (9, 10, 11, 12, 17, 18): value = (reader.u2(), reader.u2())
        elif tag == 15: value = (reader.u1(), reader.u2())
        else: raise ValueError(f'Unknown constant pool tag {tag}')
        pool[index] = (tag, value)
        index += 2 if tag in (5, 6) else 1

    def utf(index):
        entry = pool[index]
        if entry is None or entry[0] != 1:
            raise ValueError(f'Invalid UTF8 index {index}')
        return entry[1]

    def class_name(index):
        return utf(pool[index][1]) if index else None

    def attributes():
        return [(utf(reader.u2()), reader.take(reader.u4())) for _ in range(reader.u2())]

    access, name, superclass = reader.u2(), class_name(reader.u2()), class_name(reader.u2())
    interfaces = [class_name(reader.u2()) for _ in range(reader.u2())]

    def members():
        output = []
        for _ in range(reader.u2()):
            member_access, member_name, descriptor = reader.u2(), utf(reader.u2()), utf(reader.u2())
            attrs = attributes()
            output.append({'name': member_name, 'descriptor': descriptor,
                           'access': member_access, 'native': bool(member_access & 0x100),
                           'attributes': [key for key, _ in attrs]})
        return output

    fields, methods, attrs = members(), members(), attributes()
    if reader.pos != len(data):
        raise ValueError('Trailing class data')
    bootstrap_methods = []
    for key, value in attrs:
        if key != 'BootstrapMethods':
            continue
        bootstrap_reader = Reader(value)
        for _ in range(bootstrap_reader.u2()):
            handle_index = bootstrap_reader.u2()
            arguments = [bootstrap_reader.u2() for _ in range(bootstrap_reader.u2())]
            tag, (kind, target_index) = pool[handle_index]
            if tag != 15:
                raise ValueError('Bootstrap reference is not a MethodHandle')
            _, (owner_index, signature_index) = pool[target_index]
            _, (method_name_index, descriptor_index) = pool[signature_index]
            bootstrap_methods.append({'owner': class_name(owner_index), 'name': utf(method_name_index),
                                      'descriptor': utf(descriptor_index), 'kind': kind,
                                      'arguments': arguments})
    dynamic_entries = []
    for entry in pool:
        if entry and entry[0] in (17, 18):
            bootstrap_index, signature_index = entry[1]
            _, (method_name_index, descriptor_index) = pool[signature_index]
            if bootstrap_index >= len(bootstrap_methods):
                raise ValueError('Invalid bootstrap index')
            dynamic_entries.append({'kind': 'condy' if entry[0] == 17 else 'invokedynamic',
                                    'name': utf(method_name_index), 'descriptor': utf(descriptor_index),
                                    'bootstrap': bootstrap_methods[bootstrap_index]})
    utf8 = [value for entry in pool if entry is not None for tag, value in [entry] if tag == 1]
    return {'name': name, 'access': access, 'major': major, 'minor': minor,
            'superclass': superclass, 'interfaces': interfaces, 'fields': fields,
            'methods': methods, 'utf8': utf8, 'dynamic_entries': dynamic_entries}


def file_hash(path: Path):
    digest = hashlib.sha256()
    with path.open('rb') as stream:
        for chunk in iter(lambda: stream.read(1024*1024), b''):
            digest.update(chunk)
    return digest.hexdigest()


def entry_hash(archive: zipfile.ZipFile, name: str):
    digest = hashlib.sha256()
    count = 0
    with archive.open(name) as stream:
        for chunk in iter(lambda: stream.read(1024*1024), b''):
            digest.update(chunk)
            count += len(chunk)
    return digest.hexdigest(), count


def audit(jar: Path, report_path: Path):
    errors = []
    report = {'schema_version': 1, 'artifact': str(jar.resolve()),
              'artifact_bytes': jar.stat().st_size, 'artifact_sha256': file_hash(jar),
              'sample_execution': False, 'errors': errors}
    with zipfile.ZipFile(jar) as archive:
        infos = archive.infolist()
        names = {item.filename for item in infos}
        duplicates = [name for name, count in Counter(item.filename for item in infos).items() if count > 1]
        if duplicates:
            errors.append({'check': 'duplicate_zip_entries', 'entries': duplicates})
        forbidden = sorted(name for name in names if
                           re.search(r'(?:^|/)(?:dev/jnic|jnic)(?:/|$)|\.dat$|\.bdr2$|\.vmp\w*$', name, re.I)
                           or '/internal/jnic/' in name.lower())
        if forbidden:
            errors.append({'check': 'forbidden_native_protection_entries', 'entries': forbidden})

        classes = []
        class_records = []
        native_methods = []
        obfuscated_constants = []
        protection_references = []
        custom_bootstraps = []
        bootstrap_counts = Counter()
        package_counts = Counter()
        method_count = field_count = 0
        for name in sorted(item for item in names if item.endswith('.class')):
            data = archive.read(name)
            try:
                parsed = parse_class(data)
            except Exception as failure:
                errors.append({'check': 'class_parse', 'entry': name, 'error': str(failure)})
                continue
            classes.append(parsed)
            if name != parsed['name'] + '.class':
                errors.append({'check': 'class_name_matches_entry', 'entry': name, 'internal_name': parsed['name']})
            package = parsed['name'].rsplit('/', 1)[0].replace('/', '.')
            package_counts[package] += 1
            method_count += len(parsed['methods'])
            field_count += len(parsed['fields'])
            natives = [member for member in parsed['methods'] if member['native']]
            native_methods.extend({'owner': parsed['name'], **member} for member in natives)
            for constant in parsed['utf8']:
                tokens = OBFUSCATED.findall(constant)
                if tokens:
                    obfuscated_constants.append({'owner': parsed['name'], 'tokens': tokens,
                                                 'constant': constant[:500]})
                if re.search(r'dev[/\.]jnic|JNICLoader|\$jnicLoader|\.bdr2|\.vmp\d', constant, re.I):
                    protection_references.append({'owner': parsed['name'], 'constant': constant[:500]})
            for dynamic in parsed['dynamic_entries']:
                bootstrap = dynamic['bootstrap']
                bootstrap_counts[bootstrap['owner']+'.'+bootstrap['name']] += 1
                if bootstrap['owner'] not in ALLOWED_BOOTSTRAPS:
                    custom_bootstraps.append({'owner': parsed['name'], **dynamic})
            class_records.append({'entry': name, 'sha256': hashlib.sha256(data).hexdigest(),
                                  'bytes': len(data), 'major': parsed['major'],
                                  'methods': len(parsed['methods']), 'fields': len(parsed['fields'])})
        for check, values in [('native_methods', native_methods), ('obfuscated_identifiers_in_constant_pool', obfuscated_constants),
                              ('custom_bootstraps', custom_bootstraps), ('native_protection_references', protection_references)]:
            if values:
                errors.append({'check': check, 'count': len(values), 'items': values})
        class_names = {parsed['name'] for parsed in classes}
        metadata_results = []

        def validate_class_reference(reference, location):
            reference = reference.split('::', 1)[0]
            internal = reference.replace('.', '/')
            exists = internal in class_names
            metadata_results.append({'location': location, 'class': reference, 'exists': exists})
            if not exists:
                errors.append({'check': 'metadata_class_exists', 'location': location, 'class': reference})

        try:
            mod = json.loads(archive.read('fabric.mod.json'))
            if mod.get('schemaVersion') != 1:
                errors.append({'check': 'fabric_schema', 'actual': mod.get('schemaVersion')})
            for kind, entries in mod.get('entrypoints', {}).items():
                for item in entries:
                    value = item if isinstance(item, str) else item['value']
                    validate_class_reference(value, f'fabric.mod.json entrypoints.{kind}')
            for item in mod.get('mixins', []):
                config_name = item if isinstance(item, str) else item['config']
                config = json.loads(archive.read(config_name))
                package = config.get('package', '')
                for side in ('mixins', 'client', 'server'):
                    for mixin in config.get(side, []):
                        validate_class_reference(package+'.'+mixin if package else mixin, f'{config_name} {side}')
                if config.get('plugin'):
                    validate_class_reference(config['plugin'], f'{config_name} plugin')
                refmap = config.get('refmap')
                if refmap and refmap not in names:
                    errors.append({'check': 'mixin_refmap_exists', 'entry': refmap})
            for key in ('icon', 'accessWidener'):
                value = mod.get(key)
                if value and value not in names:
                    errors.append({'check': 'fabric_resource_exists', 'key': key, 'entry': value})
        except Exception as failure:
            errors.append({'check': 'metadata_parse', 'error': str(failure)})
            mod = {}
        for name in sorted(item for item in names if item.endswith('.json')):
            if name in REWRITTEN_METADATA or name.endswith('.mixins.json'):
                text = archive.read(name).decode('utf8')
                if OBFUSCATED.search(text):
                    errors.append({'check': 'metadata_obfuscated_names', 'entry': name})

        verification_path = ROOT/'analysis/resources/decryption-verification.json'
        verification = json.loads(verification_path.read_text(encoding='utf8'))
        protected_results = []
        for expected in verification['resources']:
            name = expected['path']
            if name not in names:
                errors.append({'check': 'protected_resource_exists', 'entry': name})
                protected_results.append({'entry': name, 'verified': False})
                continue
            actual_hash, size = entry_hash(archive, name)
            verified = actual_hash == expected['sha256'] and size == expected['bytes']
            protected_results.append({'entry': name, 'bytes': size, 'sha256': actual_hash, 'verified': verified})
            if not verified:
                errors.append({'check': 'protected_resource_hash', 'entry': name,
                               'expected_sha256': expected['sha256'], 'actual_sha256': actual_hash})
        plain_root = ROOT/'analysis/resources/plain-resources'
        plain_results = []
        for source in sorted(item for item in plain_root.rglob('*') if item.is_file()):
            name = source.relative_to(plain_root).as_posix()
            if name in REWRITTEN_METADATA:
                plain_results.append({'entry': name, 'rewritten_metadata': True})
                continue
            if name not in names:
                errors.append({'check': 'plain_resource_exists', 'entry': name})
                plain_results.append({'entry': name, 'verified': False})
                continue
            actual_hash, size = entry_hash(archive, name)
            expected_hash = file_hash(source)
            verified = actual_hash == expected_hash and size == source.stat().st_size
            plain_results.append({'entry': name, 'bytes': size, 'sha256': actual_hash, 'verified': verified})
            if not verified:
                errors.append({'check': 'plain_resource_hash', 'entry': name,
                               'expected_sha256': expected_hash, 'actual_sha256': actual_hash})
        if len(protected_results) != 1906:
            errors.append({'check': 'protected_resource_count', 'expected': 1906, 'actual': len(protected_results)})
        if len(plain_results) != 55:
            errors.append({'check': 'plain_resource_count', 'expected': 55, 'actual': len(plain_results)})

    source_root = ROOT/'src/main/java'
    source_records = []
    source_counts = Counter()
    source_obfuscation = []
    source_artifact_missing = []
    for source in sorted(source_root.rglob('*.java')):
        relative = source.relative_to(source_root).as_posix()
        source_counts[relative.rsplit('/', 1)[0].replace('/', '.')] += 1
        text = source.read_text(encoding='utf8')
        tokens = OBFUSCATED.findall(text)
        if tokens:
            source_obfuscation.append({'source': relative, 'tokens': sorted(set(tokens))})
        if relative[:-5] not in class_names:
            source_artifact_missing.append(relative)
        source_records.append({'source': relative, 'bytes': source.stat().st_size, 'sha256': file_hash(source)})
    if source_obfuscation:
        errors.append({'check': 'source_obfuscated_names', 'items': source_obfuscation})
    if source_artifact_missing:
        errors.append({'check': 'source_top_level_class_in_artifact', 'items': source_artifact_missing})
    report.update({
        'status': 'verified' if not errors else 'failed',
        'zip_entries': len(infos), 'class_count': len(classes),
        'class_major_versions': dict(Counter(parsed['major'] for parsed in classes)),
        'method_count': method_count, 'field_count': field_count,
        'native_method_count': len(native_methods), 'custom_bootstrap_count': len(custom_bootstraps),
        'obfuscated_constant_count': len(obfuscated_constants), 'native_protection_reference_count': len(protection_references),
        'forbidden_entry_count': len(forbidden), 'bootstrap_counts': dict(bootstrap_counts),
        'class_counts_by_package': dict(sorted(package_counts.items())), 'classes': class_records,
        'source_count': len(source_records), 'source_counts_by_package': dict(sorted(source_counts.items())),
        'sources': source_records, 'metadata': {'id': mod.get('id'), 'version': mod.get('version'),
                                               'class_references': metadata_results},
        'protected_resources': {'expected': 1906, 'verified': sum(item.get('verified', False) for item in protected_results),
                                'plaintext_bytes': sum(item.get('bytes', 0) for item in protected_results),
                                'evidence_sha256': file_hash(verification_path), 'entries': protected_results},
        'plain_resources': {'expected': 55, 'verified': sum(item.get('verified', False) for item in plain_results),
                            'rewritten': sum(item.get('rewritten_metadata', False) for item in plain_results),
                            'entries': plain_results},
    })
    report_path.parent.mkdir(parents=True, exist_ok=True)
    # ensure_ascii avoids surrogate-pair problems in modified UTF-8 constants.
    report_path.write_text(json.dumps(report, ensure_ascii=True, indent=2)+'\n', encoding='utf8')
    print(json.dumps({key: report[key] for key in ('status', 'artifact_sha256', 'class_count', 'source_count',
                                                  'native_method_count', 'custom_bootstrap_count',
                                                  'obfuscated_constant_count', 'forbidden_entry_count')}, indent=2))
    print(f'Protected resources: {report["protected_resources"]["verified"]}/1906; '
          f'plain resources: {report["plain_resources"]["verified"]}/55; errors: {len(errors)}')
    print(f'Report: {report_path}')
    return 0 if not errors else 1


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('jar', type=Path)
    parser.add_argument('--report', type=Path, default=ROOT/'analysis/final-artifact-verification.json')
    args = parser.parse_args()
    if not args.jar.is_file():
        parser.error(f'JAR does not exist: {args.jar}')
    return audit(args.jar, args.report)


if __name__ == '__main__':
    sys.exit(main())
