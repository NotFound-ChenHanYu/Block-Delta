"""Inventory the BDR2 resource container without executing the sample.

All sizes, paths, nonces and plaintext hashes are in the clear. Ciphertexts
remain encrypted; this tool does not claim to recover their plaintext.
"""
from __future__ import annotations

import argparse
import collections
import hashlib
import json
from pathlib import Path, PurePosixPath
import struct
import zipfile

BUNDLE = "assets/blockdelta/.blockdelta-res.bdr2"
CHUNK_BYTES = 262144


def read_exact(stream, length):
    value = stream.read(length)
    if len(value) != length:
        raise ValueError(f"Truncated bundle at {stream.tell()}")
    return value


def inspect_bundle(stream):
    magic = read_exact(stream, 8)
    if magic != b"BDR2RES2":
        raise ValueError(f"Unknown magic: {magic!r}")
    version, count, chunk_bytes = struct.unpack(">III", read_exact(stream, 12))
    if version != 2 or not (0 <= count <= 100000) or chunk_bytes != CHUNK_BYTES:
        raise ValueError("Invalid BDR2 header")
    salt = read_exact(stream, 16)
    entries = []
    for index in range(count):
        header_offset = stream.tell()
        path_length, = struct.unpack(">I", read_exact(stream, 4))
        if not (0 < path_length <= 4096):
            raise ValueError(f"Invalid path length at {header_offset}")
        path = read_exact(stream, path_length).decode("utf-8")
        if ".." in PurePosixPath(path).parts or path.startswith(("/", "\\")):
            raise ValueError(f"Unsafe resource path: {path!r}")
        plain_length, encrypted_length = struct.unpack(">QI", read_exact(stream, 12))
        nonce = read_exact(stream, 12)
        plain_sha256 = read_exact(stream, 32)
        payload_offset = stream.tell()
        chunks = max(1, (plain_length + chunk_bytes - 1) // chunk_bytes)
        if encrypted_length != plain_length + 16 * chunks:
            raise ValueError(f"Unexpected ciphertext size for {path}")
        if nonce != struct.pack(">III", 2, index, 0):
            raise ValueError(f"Unexpected entry nonce for {path}")
        remaining = encrypted_length
        digest = hashlib.sha256()
        while remaining:
            block = read_exact(stream, min(1024 * 1024, remaining))
            digest.update(block)
            remaining -= len(block)
        entries.append({
            "index": index, "path": path,
            "header_offset": header_offset, "payload_offset": payload_offset,
            "plain_length": plain_length, "encrypted_length": encrypted_length,
            "chunks": chunks, "nonce_hex": nonce.hex(),
            "plain_sha256": plain_sha256.hex(),
            "cipher_sha256": digest.hexdigest(),
        })
    if stream.read(1):
        raise ValueError("Trailing data after the final resource")
    return {"magic": magic.decode(), "version": version,
            "chunk_bytes": chunk_bytes, "salt_hex": salt.hex(),
            "entry_count": count, "entries": entries}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("sample", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(args.sample) as archive:
        with archive.open(BUNDLE) as stream:
            inventory = inspect_bundle(stream)
        asset_entries = [item for item in archive.infolist()
                         if item.filename.startswith("assets/") and item.filename != BUNDLE]
        placeholders = [item.filename for item in asset_entries if item.file_size == 8]
        inventory["jar_asset_count"] = len(asset_entries)
        inventory["placeholder_count"] = len(placeholders)
        inventory["placeholder_samples"] = {
            item: archive.read(item).hex() for item in placeholders[:10]}
        inventory["extensions"] = dict(collections.Counter(
            Path(item["path"]).suffix for item in inventory["entries"]))
    (args.output / "bundle-index.json").write_text(
        json.dumps(inventory, ensure_ascii=False, indent=2), encoding="utf-8")
    (args.output / "protected-resource-paths.txt").write_text(
        "\n".join(item["path"] for item in inventory["entries"]) + "\n", encoding="utf-8")
    print(json.dumps({key: value for key, value in inventory.items()
                      if key not in ("entries", "placeholder_samples")}, indent=2))


if __name__ == "__main__":
    main()
