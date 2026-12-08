#!/usr/bin/env python3
"""Stage all 75 verified artwork files from the user archive or exact source URLs.
No login; no runtime network; fail rather than silently ship partial art.
"""
import hashlib, io, json, os, re, tempfile, urllib.request, zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from PIL import Image

ROOT=Path(__file__).resolve().parents[2]
BASE=ROOT/"android/app/src/main"
CAT=BASE/"java/dev/peanuts/achievements/VaultCatalog.java"
OUT=BASE/"assets/vault_achievements"
MANIFEST=Path(__file__).with_name("vault-achievement-art-manifest.json")
entries=json.loads(MANIFEST.read_text())["entries"]
pairs=dict((k,t.replace(r'\"','"')) for k,t in re.findall(r'new Entry\("[^"]+","([^"]+)","((?:\\.|[^"\\])*)"',CAT.read_text()))
if len(entries)!=75 or {e["key"]:e["title"] for e in entries}!=pairs or len({e["image_id"] for e in entries})!=75:
    raise RuntimeError("Artwork/catalog mismatch")
archive=os.environ.get("VAULT_ARTWORK_ZIP")
def load(e):
    if archive:
        with zipfile.ZipFile(archive) as z:
            info=z.getinfo("icons/"+e["image_id"]+".png")
            if info.file_size>262144: raise ValueError("oversized icon")
            b=z.read(info)
    else:
        expected="https://m.exophase.com/steam/awards/s/"+e["image_id"]+".png?d958ac00ab458fcf0189bd98449df248"
        if e["url"]!=expected or not re.fullmatch("[a-z0-9]{7}",e["image_id"]):raise ValueError("unexpected artwork source")
        req=urllib.request.Request(expected,headers={"User-Agent":"Mozilla/5.0"})
        with urllib.request.urlopen(req,timeout=20) as response:b=response.read(262145)
    if len(b)>262144 or hashlib.sha256(b).hexdigest()!=e["sha256"]:raise ValueError("Image hash mismatch: "+e["key"])
    with Image.open(io.BytesIO(b)) as im:
        if im.format!="PNG" or im.size!=(64,64):raise ValueError("Unexpected icon geometry")
        im.load()
    return e["key"]+".png",b
# Validate complete set before changing app assets.
with ThreadPoolExecutor(max_workers=4) as pool: files=list(pool.map(load,entries))
OUT.mkdir(parents=True,exist_ok=True)
for name,b in files:
    with tempfile.NamedTemporaryFile(dir=OUT,delete=False) as tmp:
        tmp.write(b);temp=tmp.name
    os.replace(temp,OUT/name)
for p in OUT.glob("*.png"):
    if p.name not in {n for n,_ in files}:p.unlink()
print("Verified 75/75 exact original 64x64 artwork files")
