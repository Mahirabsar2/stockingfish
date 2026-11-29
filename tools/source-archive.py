#!/usr/bin/env python3
"""Create a source-only archive from the committed release tree, never workspace bytes."""
from pathlib import Path, PurePosixPath
import hashlib
import subprocess
import sys
import tarfile
import zipfile

root = Path(__file__).resolve().parents[1]
out = Path(sys.argv[1]) if len(sys.argv) > 1 else root / 'dist/stockingfish-3.0.0-preview.2-source.zip'
out = out.resolve()
revision = subprocess.check_output(['git', 'rev-parse', 'HEAD'], cwd=root, text=True).strip()
forbidden = {'.git', '.harness', 'node_modules', '.deps', 'build', 'dist'}
blocked = ('.apk', '.aab', '.jks', '.keystore', '.pass', '.dex', '.class', '.so', '.aar', '.jar')
out.parent.mkdir(parents=True, exist_ok=True)
prefix = 'stockingfish-3.0.0-preview.2-source/'
count = 0
process = subprocess.Popen(['git', 'archive', '--format=tar', revision], cwd=root, stdout=subprocess.PIPE)
try:
    with zipfile.ZipFile(out, 'w', compression=zipfile.ZIP_DEFLATED, compresslevel=6) as archive:
        with tarfile.open(fileobj=process.stdout, mode='r|') as tree:
            for member in tree:
                if member.isdir():
                    continue
                name = member.name
                path = PurePosixPath(name)
                if (not member.isfile() or path.is_absolute() or '..' in path.parts
                        or forbidden.intersection(path.parts) or name.endswith(blocked)):
                    raise SystemExit('Refusing non-source tracked entry: ' + name)
                archive.writestr(prefix + name, tree.extractfile(member).read())
                count += 1
        archive.writestr(prefix + 'SOURCE_REVISION.txt', revision + '\n')
    if process.wait() != 0:
        raise SystemExit('git archive failed')
finally:
    process.stdout.close()
    if process.poll() is None:
        process.terminate()
        process.wait()
print(f'Source archive: {out} ({count} tracked files, revision {revision})')
print('SHA256:', hashlib.sha256(out.read_bytes()).hexdigest())
