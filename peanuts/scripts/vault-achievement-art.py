#!/usr/bin/env python3
"""Prepare official Steam-hosted BL2 achievement artwork during CI, never at runtime.
Match exact English display titles from the local catalog. A missing/ambiguous
match is reported and stays a neutral placeholder. No Steam login or API key.
"""
import html, re, sys, urllib.request, urllib.parse, io, concurrent.futures
from pathlib import Path
from html.parser import HTMLParser
from PIL import Image, ImageStat

ROOT=Path("android/app/src/main")
CAT=ROOT/"java/dev/peanuts/achievements/VaultCatalog.java"
OUT=ROOT/"assets/vault_achievements"
URLS=["https://steamcommunity.com/stats/49520/achievements/?l=english",
      "https://steamcommunity.com/stats/Borderlands2/achievements/?l=english",
      "https://steamcommunity.com/achievements/49520?l=english",
      "https://steamcommunity.com/stats/49520/achievements/?l=english&xml=1"]
def norm(s): return " ".join(html.unescape(s).replace("’","'").replace("…","...").split()).casefold()
def get(url,limit):
    req=urllib.request.Request(url,headers={"User-Agent":"Mozilla/5.0 VaultNativeArtwork/1.0","Accept-Language":"en-US"})
    with urllib.request.urlopen(req,timeout=12) as r:
        data=r.read(limit+1)
    if len(data)>limit: raise ValueError("size limit")
    return data
def official(url):
    p=urllib.parse.urlsplit(html.unescape(url))
    return p.scheme=="https" and p.hostname in {"cdn.akamai.steamstatic.com","cdn.cloudflare.steamstatic.com","community.akamai.steamstatic.com","community.cloudflare.steamstatic.com","shared.akamai.steamstatic.com","shared.fastly.steamstatic.com","cdn.fastly.steamstatic.com","steamcdn-a.akamaihd.net","media.steampowered.com","community.fastly.steamstatic.com"} and bool(re.fullmatch(r"/(?:steamcommunity/public/images/apps|public/images/apps|community_assets/images/apps)/49520/[a-fA-F0-9]{40}\.(?:jpg|png)",p.path))
class Rows(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True);self.depth=0;self.row=None;self.rows=[];self.h=0;self.parts=[]
    def handle_starttag(self,tag,attrs):
        a=dict(attrs)
        if tag=="div":
            self.depth+=1
            if "achievRow" in a.get("class","").split():self.row=(self.depth,[],[]);self.parts=[]
        if self.row:
            if tag in ("h3","h4"):self.h+=1
            if tag=="img":
                u=a.get("src","")
                if official(u):self.row[1].append(u)
        if tag=="img":
            for key in ("src","data-src","data-original"):
                url=a.get(key,"")
                if official(url):
                    for title in (a.get("alt",""),a.get("title","")):
                        if title:self.rows.append((title,[url]))
    def handle_data(self,d):
        if self.row and self.h:self.parts.append(d)
    def handle_endtag(self,tag):
        if tag in ("h3","h4") and self.h:
            self.h-=1
            if self.row and not self.h:
                self.row[2].append("".join(self.parts));self.parts=[]
        if tag=="div":
            if self.row and self.row[0]==self.depth:
                for title in self.row[2]:self.rows.append((title,self.row[1]))
                self.row=None;self.h=0
            self.depth-=1
def main():
    pairs=re.findall(r'new Entry\("[^"]+","([^"]+)","((?:\\.|[^"\\])*)"',CAT.read_text())
    wanted={norm(t.replace(r'\"','"')):i for i,t in pairs}
    if len(wanted)!=75:raise RuntimeError("catalog mismatch")
    found={}
    for url in URLS:
        try:
            parser=Rows();parser.feed(get(url,8_000_000).decode("utf-8","replace"))
            for title,urls in parser.rows:
                key=wanted.get(norm(title))
                if key:found.setdefault(key,set()).update(urls)
            if len(found)==75:break
        except Exception as e: print("Artwork source unavailable:",type(e).__name__)
    OUT.mkdir(parents=True,exist_ok=True)
    def download(item):
        key,urls=item; best=None
        for url in sorted(urls):
            try:
                b=get(url,262144)
                with Image.open(io.BytesIO(b)) as im:
                    if not (32<=im.width<=512 and 32<=im.height<=512 and im.width==im.height):continue
                    rgb=im.convert("RGB");score=ImageStat.Stat(rgb.convert("HSV")).mean[1]
                    if best is None or score>best[0]:best=(score,rgb.copy())
            except Exception:continue
        if best is None:return None
        best[1].thumbnail((128,128));best[1].save(OUT/(key+".png"),optimize=True);return key
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:done={x for x in pool.map(download,found.items()) if x}
    missing=sorted(set(wanted.values())-done)
    print(f"Steam artwork: {len(done)}/75; missing: {', '.join(missing)}")
    if missing: print("::warning::Some original Steam artwork was unavailable. Neutral icons will be used.")
    if not done: raise RuntimeError("No achievement artwork obtained; refusing to silently ship all placeholders")
if __name__=="__main__":main()
