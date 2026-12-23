#!/usr/bin/env python3
"""把 shanliuxue-h5 源码内联成单文件 dist/index.html（CSS/JS/图片全部内联，离线可用）。"""
import base64, mimetypes, pathlib, re

ROOT = pathlib.Path(__file__).resolve().parent
html = (ROOT / "index.html").read_text(encoding="utf-8")

def read(p: pathlib.Path) -> str:
    return p.read_text(encoding="utf-8")

# 1) 内联 CSS
def css_repl(m):
    p = ROOT / m.group(1)
    return "<style>\n" + read(p) + "\n</style>"

html = re.sub(r'<link rel="stylesheet" href="([^"]+)">', css_repl, html)

# 2) 内联 JS
def js_repl(m):
    p = ROOT / m.group(1)
    return "<script>\n" + read(p) + "\n</script>"

html = re.sub(r'<script src="([^"]+)"></script>', js_repl, html)

# 3) 内联图片（assets/*.png -> data URI；icon link 也替换）
data_uri = {}
for img in sorted((ROOT / "assets").glob("*")):
    if img.suffix.lower() in (".png", ".jpg", ".jpeg", ".gif", ".webp", ".svg"):
        mime = mimetypes.guess_type(img.name)[0] or "application/octet-stream"
        data_uri[f"assets/{img.name}"] = f"data:{mime};base64," + base64.b64encode(img.read_bytes()).decode()
for k, v in data_uri.items():
    html = html.replace(k, v)

out = ROOT / "dist" / "index.html"
out.parent.mkdir(exist_ok=True)
out.write_text(html, encoding="utf-8")
print(f"built {out} ({out.stat().st_size} bytes)")