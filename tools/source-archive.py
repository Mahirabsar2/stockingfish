#!/usr/bin/env python3
"""Create a source-only archive from the committed release tree, never workspace bytes."""
from pathlib import Path, PurePosixPath
import hashlib
import os
import subprocess
import sys
import tarfile
import tempfile
import zipfile

root = Path(__file__).resolve().parents[1]
out = Path(sys.argv[1]) if len(sys.argv) > 1 else root / 'dist/stockingfish-4.0.0-source.zip'
out = out.resolve()
revision = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=root, text=True).strip()
forbidden = {'.git', '.harness', 'node_modules', '.deps', 'build', 'dist', '.setup', 'secrets',
             '.venv', '__pycache__', '.gradle', '.pytest_cache', '.mypy_cache', '.ruff_cache', '.cache', '.superpowers'}
blocked = ('.apk', '.aab', '.jks', '.keystore', '.pass', '.pem', '.key', '.p12', '.pfx', '.dex', '.class', '.pyc', '.pyo', '.so', '.aar', '.jar')

def is_private_or_generated(path):
    if forbidden.intersection(path.parts):
        return True
    if path.name == '.env' or path.name.startswith('.env.'):
        return True
    if path.name == 'settings.local.json' and '.claude' in path.parts:
        return True
    if '.obsidian' in path.parts and (path.name in {'workspace.json', 'workspace-mobile.json'} or 'plugins' in path.parts):
        return True
    return False

out.parent.mkdir(parents=True, exist_ok=True)
prefix = 'stockingfish-4.0.0-source/'
count = 0
fd, temporary_name = tempfile.mkstemp(prefix='.' + out.name + '.', suffix='.tmp', dir=out.parent)
temporary = Path(temporary_name)
process = None
try:
    with os.fdopen(fd, 'w+b') as destination:
        process = subprocess.Popen(['git', 'archive', '--format=tar', revision], cwd=root, stdout=subprocess.PIPE)
        with zipfile.ZipFile(destination, 'w', compression=zipfile.ZIP_DEFLATED, compresslevel=6) as archive:
            with tarfile.open(fileobj=process.stdout, mode='r|') as tree:
                for member in tree:
                    if member.isdir():
                        continue
                    name = member.name
                    path = PurePosixPath(name)
                    if (not member.isfile() or path.is_absolute() or '..' in path.parts
                            or is_private_or_generated(path) or name.lower().endswith(blocked)):
                        raise SystemExit('Refusing non-source tracked entry: ' + name)
                    archive.writestr(prefix + name, tree.extractfile(member).read())
                    count += 1
            archive.writestr(prefix + 'SOURCE_REVISION.txt', revision + '\n')
        if process.wait() != 0:
            raise SystemExit('git archive failed')
        destination.flush()
        os.fsync(destination.fileno())
    # Same-directory replacement publishes only a completely validated archive.
    os.replace(temporary, out)
finally:
    if process is not None:
        process.stdout.close()
        if process.poll() is None:
            process.terminate()
            process.wait()
    temporary.unlink(missing_ok=True)
print(f'Source archive: {out} ({count} tracked files, revision {revision})')
print('SHA256:', hashlib.sha256(out.read_bytes()).hexdigest())
