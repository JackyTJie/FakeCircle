"""Check tag matches the built version and prepare installable release assets."""
import hashlib
import json
import pathlib
import re
import shutil
import sys

root = pathlib.Path(__file__).resolve().parents[1]
tag = sys.argv[1]
if not re.fullmatch(r"v\d+\.\d+\.\d+(?:-[A-Za-z0-9.-]+)?", tag):
    raise SystemExit("Invalid version tag")
metadata = json.loads((root / "app/build/outputs/apk/release/output-metadata.json").read_text())
output = metadata["elements"][0]
if output["versionName"] != tag[1:]:
    raise SystemExit(f"Tag {tag} does not match APK version {output['versionName']}")
source = root / "app/build/outputs/apk/release" / output["outputFile"]
if "unsigned" in source.name:
    raise SystemExit("Refusing to publish an unsigned APK")
dist = root / "dist"
dist.mkdir(exist_ok=True)
target = dist / f"FakeCircle-{tag}.apk"
shutil.copyfile(source, target)
(dist / "SHA256SUMS.txt").write_text(f"{hashlib.sha256(target.read_bytes()).hexdigest()}  {target.name}\n")
print(f"Prepared {target.name} ({target.stat().st_size:,} bytes)")
