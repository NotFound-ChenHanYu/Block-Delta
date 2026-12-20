"""Extract and statically inventory the JNIC PE without loading native code."""
import argparse
import hashlib
import json
from pathlib import Path
import struct
import zipfile

import pefile


def sha256(path):
    digest = hashlib.sha256()
    with path.open('rb') as stream:
        for data in iter(lambda: stream.read(1024 * 1024), b''):
            digest.update(data)
    return digest.hexdigest()


def inspect(sample, destination):
    destination.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(sample) as archive:
        entries = [item for item in archive.infolist()
                   if item.filename.startswith('dev/jnic/lib/') and item.filename.endswith('.dat')]
        if len(entries) != 1:
            raise ValueError(f'Expected one native payload, found {len(entries)}')
        entry = entries[0]
        payload = destination / Path(entry.filename).name
        payload.write_bytes(archive.read(entry))
    pe = pefile.PE(str(payload))
    base = pe.OPTIONAL_HEADER.ImageBase
    registrations = []
    for section in pe.sections:
        data = section.get_data()
        for offset in range(0, len(data) - 24, 8):
            name, descriptor, function = struct.unpack_from('<QQQ', data, offset)
            if not (base < name < base + 0x23000
                    and base < descriptor < base + 0x23000
                    and base < function < base + pe.OPTIONAL_HEADER.SizeOfImage):
                continue
            name = pe.get_string_at_rva(name-base)
            descriptor = pe.get_string_at_rva(descriptor-base)
            if not descriptor.startswith(b'(') or not all(32 <= x < 127 for x in name+descriptor):
                continue
            table = section.VirtualAddress + offset
            if table < 0x1c660:
                owner = 'IIllLiIIiIIl1iLilILI'
                semantic = 'ResourceCrypto'
            elif table < 0x1c740:
                owner = 'iLIl1I11IiiI1lllLiLi$Entry'
                semantic = 'ResourceArchiveEntry'
            elif table < 0x1cbc0:
                owner = 'I1LIl1Ii1LI1LliILliI$State'
                semantic = 'ResourceArchiveState'
            elif table < 0x1d5e0:
                owner = 'iLIl1I11IiiI1lllLiLi'
                semantic = 'ResourceArchiveReader'
            elif table < 0x1da90:
                owner = 'I1LIl1Ii1LI1LliILliI'
                semantic = 'ProtectedResources'
            else:
                owner = 'liLLlILLi11III11llLI'
                semantic = 'ResourceArchiveFormat'
            registrations.append({'table_rva': hex(table), 'owner': 'IiLIL1LiIilLliii1I11/'+owner,
                                  'semantic_owner': semantic, 'name': name.decode(),
                                  'descriptor': descriptor.decode(), 'function_rva': hex(function-base)})
    result = {
        'sample': sample.name, 'sample_sha256': sha256(sample),
        'payload_entry': entry.filename, 'payload_bytes': payload.stat().st_size,
        'payload_sha256': sha256(payload), 'machine': hex(pe.FILE_HEADER.Machine),
        'image_base': hex(base), 'entrypoint_rva': hex(pe.OPTIONAL_HEADER.AddressOfEntryPoint),
        'raw_pe': payload.read_bytes()[:2] == b'MZ',
        'sections': [{'name': s.Name.rstrip(b'\0').decode(), 'rva': hex(s.VirtualAddress),
                      'virtual_bytes': s.Misc_VirtualSize, 'raw_bytes': s.SizeOfRawData,
                      'entropy': s.get_entropy(), 'characteristics': hex(s.Characteristics)}
                     for s in pe.sections],
        'exports': [{'name': e.name.decode() if e.name else None, 'rva': hex(e.address)}
                    for e in pe.DIRECTORY_ENTRY_EXPORT.symbols],
        'imports': {i.dll.decode(): [x.name.decode() if x.name else x.ordinal for x in i.imports]
                    for i in pe.DIRECTORY_ENTRY_IMPORT},
        'registered_method_count': len(registrations), 'registrations': registrations,
        'native_execution_on_host': False,
        'scope': 'PE static inventory; resource KDF/AAD recovered separately with offline CPU emulation',
    }
    (destination/'native-inventory.json').write_text(json.dumps(result, indent=2), encoding='utf8')
    (destination/'registrations.json').write_text(json.dumps(registrations, indent=2), encoding='utf8')
    print(json.dumps({k:result[k] for k in ('payload_bytes','payload_sha256','registered_method_count')},indent=2))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('sample', type=Path)
    parser.add_argument('destination', type=Path)
    arguments = parser.parse_args()
    inspect(arguments.sample, arguments.destination)
