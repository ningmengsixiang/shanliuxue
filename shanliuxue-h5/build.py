#!/usr/bin/env python3
"""把 shanliuxue-h5 源码内联成单文件 dist/index.html（CSS/JS 全部内联；图片走托管 URL，不内嵌 base64）。

用 HTMLParser 收集 index.html 中的 <link rel=stylesheet> 与 <script src>，按出现顺序替换为内联 <style>/<script>。
"""
import pathlib
import shutil
from html.parser import HTMLParser

ROOT = pathlib.Path(__file__).resolve().parent
OUT = ROOT / "dist" / "index.html"


class Collector(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.items = []  # (kind, href)

    def handle_starttag(self, tag, attrs):
        a = dict(attrs)
        if tag == "link" and a.get("rel") == "stylesheet" and a.get("href"):
            self.items.append(("css", a["href"]))
        elif tag == "script" and a.get("src"):
            self.items.append(("js", a["src"]))

    def handle_startendtag(self, tag, attrs):
        self.handle_starttag(tag, attrs)


def main():
    html = (ROOT / "index.html").read_text(encoding="utf-8")
    col = Collector()
    col.feed(html)
    for kind, href in col.items:
        p = ROOT / href
        if not p.exists():
            raise SystemExit("index.html 引用的文件不存在: " + href)
        body = p.read_text(encoding="utf-8")
        if kind == "css":
            tag = '<link rel="stylesheet" href="' + href + '">'
            html = html.replace(tag, "<style>\n" + body + "\n</style>", 1)
        else:
            tag = '<script src="' + href + '"></script>'
            html = html.replace(tag, "<script>\n" + body + "\n</script>", 1)
    OUT.parent.mkdir(exist_ok=True)
    src_assets = ROOT / "assets"
    if src_assets.is_dir():
        shutil.copytree(src_assets, OUT.parent / "assets", dirs_exist_ok=True)
    OUT.write_text(html, encoding="utf-8")
    print(f"built {OUT} ({OUT.stat().st_size} bytes), inlined {len(col.items)} files")


if __name__ == "__main__":
    main()