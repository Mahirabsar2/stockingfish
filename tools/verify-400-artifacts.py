#!/usr/bin/env python3
"""Verify the exact signed 4.0.0 APK and matching committed source archive.

This checks artifact integrity, not installation, device UX or universal recognition.
Use: python3 tools/verify-400-artifacts.py APK SOURCE EXPECTED_COMMIT OUTPUT_DIR
"""
from pathlib import Path, PurePosixPath
import hashlib
import json
import mmap
import re
import struct
import subprocess
import sys
import tarfile
import zipfile

ROOT = Path(__file__).resolve().parents[1]
CERT = "d7626c72454a840c431843c5271cc0b30c0ae9bc351134586a9c48d9ee49064f"
NETWORK = "684d0e60e71dc6a995cc5026fa623d46b96ae52931894609e981914cf3dd3d94"


def digest(path):
    with Path(path).open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def validate_badging(badging):
    assert "package: name='dev.stockingfish.rebuild' versionCode='40000' versionName='4.0.0'" in badging
    # Newer aapt2 calls the minimum minSdkVersion; older versions use sdkVersion.
    assert re.search(r"^(?:minSdkVersion|sdkVersion):'26'$", badging, re.MULTILINE)
    assert re.search(r"^targetSdkVersion:'35'$", badging, re.MULTILINE)
    assert "launchable-activity: name='dev.stockingfish.app.NativeActivity'" in badging
    assert "application-debuggable" not in badging
    assert "android.permission.INTERNET" not in badging
    assert "android.permission.MANAGE_EXTERNAL_STORAGE" not in badging


def verify(apk_path, source_path, revision, output):
    apk_path, source_path, output = Path(apk_path), Path(source_path), Path(output)
    output.mkdir(parents=True, exist_ok=True)
    signature = subprocess.check_output(["apksigner", "verify", "--verbose", "--print-certs", str(apk_path)], text=True)
    assert "Verified using v2 scheme (APK Signature Scheme v2): true" in signature
    assert "Verified using v3 scheme (APK Signature Scheme v3): true" in signature
    assert CERT in signature, "Existing release certificate must be preserved"
    (output / "APK-SIGNATURE.txt").write_text(signature)
    badging = subprocess.check_output(["aapt2", "dump", "badging", str(apk_path)], text=True)
    validate_badging(badging)
    (output / "APK-BADGING.txt").write_text(badging)
    with zipfile.ZipFile(apk_path) as package:
        names = package.namelist()
        assert len(names) == len(set(names)) and package.testzip() is None
        for required in ["classes.dex", "assets/models/chess-tiles-v2.onnx", "assets/openings-v4.tsv",
                         "assets/Stockfish-400-PROVENANCE.txt", "lib/arm64-v8a/libstockfish.so",
                         "lib/arm64-v8a/libenginepipe.so", "lib/arm64-v8a/libonnxruntime.so",
                         "lib/arm64-v8a/libonnxruntime4j_jni.so"]:
            assert required in names, required
        assert not any("stockfish-lite" in name.lower() and name.endswith(".so") for name in names)
        resource = package.getinfo("resources.arsc")
        assert resource.compress_type == zipfile.ZIP_STORED
        with apk_path.open("rb") as stream:
            stream.seek(resource.header_offset + 26)
            name_length, extra_length = struct.unpack("<HH", stream.read(4))
        assert (resource.header_offset + 30 + name_length + extra_length) % 4 == 0
        libraries = {}
        for name in names:
            if name.startswith("lib/") and name.endswith(".so"):
                assert name.startswith("lib/arm64-v8a/"), name
                destination = output / Path(name).name
                with package.open(name) as src, destination.open("wb") as dst:
                    while block := src.read(1024 * 1024):
                        dst.write(block)
                with destination.open("rb") as stream:
                    header = stream.read(64)
                assert header[:6] == b"\x7fELF\x02\x01" and struct.unpack_from("<H", header, 18)[0] == 183, name
                libraries[destination.name] = {"bytes": destination.stat().st_size, "sha256": digest(destination)}
    network = ROOT / "vendor/stockfish-400/src/nn-684d0e60e71d.nnue"
    assert digest(network) == NETWORK
    with network.open("rb") as net, (output / "libstockfish.so").open("rb") as binary:
        prefix = net.read(64)
        with mmap.mmap(binary.fileno(), 0, access=mmap.ACCESS_READ) as mapped:
            offset = mapped.find(prefix)
            assert offset >= 0, "Pinned full NNUE is not embedded"
            assert hashlib.sha256(mapped[offset:offset + network.stat().st_size]).hexdigest() == NETWORK
    prohibited = {".git", ".harness", ".setup", "build", "dist", ".deps", "node_modules", "__pycache__", ".gradle", "secrets"}
    blocked = (".apk", ".aab", ".jks", ".keystore", ".pass", ".pem", ".key", ".p12", ".pfx", ".dex", ".class", ".pyc", ".so", ".aar", ".jar")
    prefix = "stockingfish-4.0.0-source/"
    with zipfile.ZipFile(source_path) as archive:
        names = archive.namelist()
        assert len(names) == len(set(names)) and archive.testzip() is None
        for name in names:
            path = PurePosixPath(name)
            assert name.startswith(prefix) and not path.is_absolute() and ".." not in path.parts
            assert not prohibited.intersection(path.parts) and not name.lower().endswith(blocked), name
            assert not any(p == ".env" or p.startswith(".env.") for p in path.parts), name
        assert archive.read(prefix + "SOURCE_REVISION.txt").decode().strip() == revision
        process = subprocess.Popen(["git", "archive", "--format=tar", revision], cwd=ROOT, stdout=subprocess.PIPE)
        expected = {prefix + "SOURCE_REVISION.txt"}
        count = 0
        try:
            with tarfile.open(fileobj=process.stdout, mode="r|") as tree:
                for member in tree:
                    if member.isdir():
                        continue
                    assert member.isfile(), member.name
                    name = prefix + member.name
                    assert name in names, member.name
                    assert hashlib.sha256(tree.extractfile(member).read()).digest() == hashlib.sha256(archive.read(name)).digest(), member.name
                    expected.add(name)
                    count += 1
            assert process.wait() == 0
        finally:
            process.stdout.close()
            if process.poll() is None:
                process.terminate()
                process.wait()
        assert set(names) == expected, "Archive contains missing or extra source entries"
        assert archive.read(prefix + "src/dev/stockingfish/app/DeepAnalysis.java")
        assert archive.read(prefix + "tools/fetch-400-network.sh")
    result = {"revision": revision, "apk": {"file": str(apk_path), "bytes": apk_path.stat().st_size,
              "sha256": digest(apk_path), "version": "4.0.0", "version_code": 40000,
              "package": "dev.stockingfish.rebuild", "signature_v2": True, "signature_v3": True,
              "certificate_sha256": CERT, "debuggable": False, "resources_aligned": True,
              "network_sha256": NETWORK, "libraries": libraries},
              "source": {"file": str(source_path), "bytes": source_path.stat().st_size,
                         "sha256": digest(source_path), "tracked_files_exactly_matched": count,
                         "zip_integrity": "passed", "private_generated_exclusions": "passed"},
              "device_installation": "unverified", "physical_startup": "unverified"}
    (output / "VERIFIED.json").write_text(json.dumps(result, indent=2) + "\n")
    print(json.dumps(result, indent=2))
    return result


if __name__ == "__main__":
    verify(*sys.argv[1:])
