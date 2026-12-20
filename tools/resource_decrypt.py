"""Recover BDR2RES2 assets, verifying GCM tags and stored plaintext SHA-256.

The seed/KDF were recovered by static PE analysis and offline CPU emulation of
the native openChunk routine. No sample native code is loaded into this process.
Requires: pip install cryptography
"""
from __future__ import annotations

import argparse
import hashlib
import hmac
import json
from pathlib import Path, PurePosixPath
import struct
import zipfile

from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from resource_inventory import BUNDLE, CHUNK_BYTES, read_exact

MASTER_SEED = bytes.fromhex(
    "5cf0142ea2c38ba2d38cd8269c04e8f02574cad46ecc43d648cef6a1fab18fb7")
KDF_LABEL = b"Block Delta resource archive v2"


def recover(sample, output, report):
    output = output.resolve()
    output.mkdir(parents=True, exist_ok=True)
    verified = []
    with zipfile.ZipFile(sample) as archive, archive.open(BUNDLE) as stream:
        if read_exact(stream, 8) != b"BDR2RES2":
            raise ValueError("Invalid BDR2 magic")
        version, count, chunk_bytes = struct.unpack(">III", read_exact(stream, 12))
        if version != 2 or chunk_bytes != CHUNK_BYTES or count > 100000:
            raise ValueError("Invalid BDR2 header")
        salt = read_exact(stream, 16)
        key = hmac.digest(MASTER_SEED, KDF_LABEL + salt, "sha256")
        cipher = AESGCM(key)
        for index in range(count):
            path_length, = struct.unpack(">I", read_exact(stream, 4))
            if not (0 < path_length <= 4096):
                raise ValueError("Invalid protected resource path length")
            path_bytes = read_exact(stream, path_length)
            path = path_bytes.decode("utf-8")
            parts = PurePosixPath(path)
            if parts.is_absolute() or ".." in parts.parts or "\\" in path:
                raise ValueError(f"Unsafe resource path: {path!r}")
            target = output.joinpath(*parts.parts).resolve()
            if not target.is_relative_to(output):
                raise ValueError("Resource escaped the output folder")
            length, encrypted_length = struct.unpack(">QI", read_exact(stream, 12))
            entry_nonce = read_exact(stream, 12)
            expected_hash = read_exact(stream, 32)
            chunks = max(1, (length + CHUNK_BYTES - 1) // CHUNK_BYTES)
            if encrypted_length != length + 16 * chunks:
                raise ValueError(f"Invalid ciphertext length for {path}")
            if entry_nonce != struct.pack(">III", 2, index, 0):
                raise ValueError(f"Invalid entry nonce for {path}")
            resource_aad = struct.pack(">I", path_length) + path_bytes + struct.pack(">Q", length) + expected_hash
            target.parent.mkdir(parents=True, exist_ok=True)
            temporary = target.with_name(target.name + ".verifying")
            actual_hash = hashlib.sha256()
            written = 0
            with temporary.open("wb") as destination:
                for chunk_index in range(chunks):
                    plain_length = min(CHUNK_BYTES, length - chunk_index * CHUNK_BYTES)
                    ciphertext = read_exact(stream, plain_length + 16)
                    nonce = entry_nonce[:8] + struct.pack(">I", chunk_index)
                    aad = resource_aad + struct.pack(">III", 2, chunk_index, plain_length)
                    plaintext = cipher.decrypt(nonce, ciphertext, aad)
                    if len(plaintext) != plain_length:
                        raise ValueError(f"Plaintext chunk length mismatch for {path}")
                    actual_hash.update(plaintext)
                    written += len(plaintext)
                    destination.write(plaintext)
            if written != length or actual_hash.digest() != expected_hash:
                temporary.unlink()
                raise ValueError(f"Plaintext SHA-256 mismatch for {path}")
            temporary.replace(target)
            verified.append({"path": path, "bytes": written,
                             "sha256": actual_hash.hexdigest(), "verified_gcm_chunks": chunks})
            if (index + 1) % 100 == 0:
                print(f"Authenticated {index + 1}/{count} resources", flush=True)
        if stream.read(1):
            raise ValueError("Trailing bundle data")
        plain_resources = 0
        for entry in archive.infolist():
            if entry.is_dir() or entry.filename == BUNDLE:
                continue
            if entry.filename.startswith("assets/") and entry.file_size != 8 or entry.filename.startswith("data/"):
                target = output.joinpath(*PurePosixPath(entry.filename).parts).resolve()
                if not target.is_relative_to(output):
                    raise ValueError("Plain resource escaped output folder")
                target.parent.mkdir(parents=True, exist_ok=True)
                target.write_bytes(archive.read(entry))
                plain_resources += 1
    result = {"status": "verified", "protected_resources": len(verified),
              "plain_resources": plain_resources,
              "plaintext_bytes": sum(entry["bytes"] for entry in verified),
              "verified_gcm_chunks": sum(entry["verified_gcm_chunks"] for entry in verified),
              "resources": verified}
    report.parent.mkdir(parents=True, exist_ok=True)
    report.write_text(json.dumps(result, indent=2, ensure_ascii=False), encoding="utf-8")
    print(json.dumps({key: value for key, value in result.items() if key != "resources"}, indent=2))


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("sample", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--report", type=Path, required=True)
    args = parser.parse_args()
    recover(args.sample, args.output, args.report)
