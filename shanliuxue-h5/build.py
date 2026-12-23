#!/usr/bin/env python3
"""把 shanliuxue-h5 源码内联成单文件 dist/index.html（CSS/JS 全部内联；图片走托管 URL，不内嵌 base64）。"""
import pathlib, re

ROOT = pathlib.Path(__file__).resolve().parent
html = (ROOT / "index.html").read_text(encoding="utf-8")

def read(p: pathlib.Path) -> str:
    return p.read_text(encoding="utf-8")

# 1) 内联 CSS
html = re.sub(
    r'<link rel="stylesheet" href="([^"]+)">',
    lambda m: "<style>\n" + read(ROOT / m.group(1)) + "\n</style>",
    html,
)

# 2) 内联 JS
html = re.sub(
    r'<script src="([^"]+)"></script>',
    lambda m: "<script>\n" + read(ROOT / m.group(1)) + "\n</script>",
    html,
)

out = ROOT / "dist" / "index.html"
out.parent.mkdir(exist_ok=True)
out.write_text(html, encoding="utf-8")
print(f"built {out} ({out.stat().st_size} bytes)")