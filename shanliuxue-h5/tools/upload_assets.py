#!/usr/bin/env python3
"""上传 assets/ 下图片到平台托管存储，并生成 js/assets.js（window.SLX_ASSETS = {name: url}）。

用法：cd shanliuxue-h5 && python3 tools/upload_assets.py [--only name1,name2] [--force]
- 每张图的 URL 缓存在 assets/_urls/<name>.url（并发安全：每个资产各写各的文件）
- 默认只上传还没有 URL 缓存的图片；--force 强制重传
- 最后扫描 assets/_urls/*.url 重新生成 js/assets.js
"""
import json, pathlib, subprocess, sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
ASSETS = ROOT / "assets"
URLS = ASSETS / "_urls"
OUT = ROOT / "js" / "assets.js"
EXTS = {".png", ".jpg", ".jpeg", ".gif", ".webp", ".svg"}

args = sys.argv[1:]
only = None
force = "--force" in args
if "--only" in args:
    only = set(args[args.index("--only") + 1].split(","))

URLS.mkdir(parents=True, exist_ok=True)

for f in sorted(ASSETS.iterdir()):
    if f.suffix.lower() not in EXTS:
        continue
    name = f.stem
    if only and name not in only:
        continue
    cache = URLS / (name + ".url")
    if cache.exists() and not force:
        print("cached", name)
        continue
    rel = f.relative_to(ROOT).as_posix()
    p = subprocess.run(
        ["lark-cli", "drive", "+html-image-upload", "--file", rel],
        cwd=str(ROOT), capture_output=True, text=True,
    )
    out = p.stdout.strip()
    try:
        j = json.loads(out)
    except Exception:
        print("FAIL", name, out[:200], p.stderr[:200])
        continue
    if not j.get("ok"):
        print("FAIL", name, out[:200])
        continue
    cache.write_text(j["data"]["url"], encoding="utf-8")
    print("ok", name, j["data"].get("size"))

result = {}
for c in sorted(URLS.glob("*.url")):
    url = c.read_text(encoding="utf-8").strip()
    if url:
        result[c.stem] = url

lines = ["/* 由 tools/upload_assets.py 生成：assets/*.png|gif -> 平台托管 URL，勿手改 */", "window.SLX_ASSETS = {"]
for k in sorted(result):
    lines.append("  " + json.dumps(k) + ": " + json.dumps(result[k]) + ",")
lines.append("};")
OUT.write_text("\n".join(lines) + "\n", encoding="utf-8")
print("wrote", OUT, len(result), "assets")