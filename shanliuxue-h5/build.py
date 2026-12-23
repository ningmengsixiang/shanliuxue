#!/usr/bin/env python3
"""把 shanliuxue-h5 源码内联成单文件 dist/index.html（CSS/JS 全部内联；图片走托管 URL，不内嵌 base64）。"""
import pathlib

ROOT = pathlib.Path(__file__).resolve().parent
OUT = ROOT / "dist" / "index.html"

html = (ROOT / "index.html").read_text(encoding="utf-8")

# 1) 内联 CSS（按固定 link 标签精确替换，不用正则）
css_link = '<link rel="stylesheet" href="css/app.css">'
css_body = (ROOT / "css" / "app.css").read_text(encoding="utf-8")
if css_link not in html:
    raise SystemExit("index.html 缺少 css/app.css 的 link 标签")
html = html.replace(css_link, "<style>\n" + css_body + "\n</style>")

# 2) 内联 JS（按脚本顺序逐个替换）
js_files = ["data.js", "app.js", "views-core.js", "views-explore.js", "views-social.js"]
for name in js_files:
    tag = '<script src="js/' + name + '"></script>'
    if tag not in html:
        raise SystemExit("index.html 缺少脚本标签: " + name)
    body = (ROOT / "js" / name).read_text(encoding="utf-8")
    html = html.replace(tag, "<script>\n" + body + "\n</script>")

OUT.parent.mkdir(exist_ok=True)
OUT.write_text(html, encoding="utf-8")
print(f"built {OUT} ({OUT.stat().st_size} bytes)")