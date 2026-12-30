"""Collects pages, wraps them in the site layout and writes the finished site."""

import json
import re
import shutil
from dataclasses import dataclass, field
from html import unescape
from pathlib import Path

from . import components as c

ROOT = Path(__file__).resolve().parents[1]
STATIC = ROOT / "static"
BASE_PATH = "/DWM/"
BASE_URL = "https://adam-k-ali.github.io" + BASE_PATH

NAVIGATION = [
    ("Planets", "planets/index.html"),
    ("Creatures", "creatures/index.html"),
    ("Structures", "structures/index.html"),
    ("TARDIS", "tardis/index.html"),
    ("Items", "items/index.html"),
]
MODRINTH = "https://modrinth.com/project/CY3ponKT"
DISCORD = "https://discord.gg/pGdRYBh"
ISSUES = "https://github.com/adam-k-ali/DWM/issues"


@dataclass
class Page:
    path: str
    title: str
    description: str
    body: str
    kind: str = "Page"
    keywords: str = ""
    # Extra search entries that point inside this page: (title, kind, anchor or None).
    entries: list = field(default_factory=list)
    share_image: str = "places/gal"


def search_box(identifier, label, hint):
    return (
        f'<form class="search" role="search" data-search><label for="{identifier}">{label}</label>'
        f'<input id="{identifier}" type="search" autocomplete="off" placeholder="{hint}">'
        '<div class="search__results" hidden></div></form>'
    )


def layout(page):
    section = page.path.split("/")[0]
    nav = "".join(
        c.tag("a", text, href=f"~/{href}", aria_current="page" if href.split("/")[0] == section else None)
        for text, href in NAVIGATION
    )
    is_home = page.path == "index.html"
    title = page.title if is_home else f"{page.title} | The Doctor Who Mod wiki"
    head_search = "" if is_home else search_box("site-search", "Search the wiki", "Search the wiki")
    return f"""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>{title}</title>
<meta name="description" content="{page.description}">
<meta property="og:title" content="{page.title}">
<meta property="og:description" content="{page.description}">
<meta property="og:image" content="{BASE_URL}img/{page.share_image}.webp">
<meta property="og:type" content="website">
<meta name="theme-color" content="#07102f">
<link rel="icon" href="~/img/site/favicon.png">
<link rel="preload" href="~/fonts/hammersmith-one.woff2" as="font" type="font/woff2" crossorigin>
<link rel="stylesheet" href="~/style.css">
<script src="~/search-index.js" defer></script>
<script src="~/wiki.js" defer></script>
</head>
<body data-root="~/">
<a class="skip" href="#main">Skip to content</a>
<header class="site-header"><div class="wrap">
<a class="brand" href="~/index.html" aria-label="The Doctor Who Mod wiki, home"><img src="~/img/site/logo.webp" alt=""><span>Wiki</span></a>
{head_search}<nav aria-label="Main">{nav}</nav>
</div></header>
<main id="main">
{page.body}
</main>
<footer class="site-footer"><div class="wrap">
<div><h2>The Doctor Who Mod</h2><p>A fan-made mod for Minecraft on Fabric. This wiki covers version {c.data.version} for Minecraft {c.data.minecraft}, and marks what is coming in the next update.</p></div>
<ul><li><a href="{MODRINTH}">Download on Modrinth</a></li><li><a href="{DISCORD}">Join the Discord</a></li><li><a href="{ISSUES}">Report a mistake on GitHub</a></li></ul>
</div></footer>
</body>
</html>
"""


def _resolve(text, path):
    """Turn "~/" into a relative prefix. The 404 page is served at any depth, so it needs the full path."""
    prefix = BASE_PATH if path == "404.html" else "../" * path.count("/")
    text = text.replace('data-root="~/"', f'data-root="{prefix}"')
    text = re.sub(r'(href|src)="~/', rf'\1="{prefix}', text)
    return text.replace("url(~/", f"url({prefix}")


def search_index(pages):
    entries = []
    for page in pages:
        if page.path == "404.html":
            continue
        entries.append([page.title, page.kind, page.path, page.keywords])
        for title, kind, anchor in page.entries:
            entries.append([title, kind, page.path + (f"#{anchor}" if anchor else ""), ""])
    return [[unescape(value) for value in entry] for entry in entries]


def write(pages, output):
    if output.exists():
        shutil.rmtree(output)
    shutil.copytree(STATIC, output)
    for page in pages:
        target = output / page.path
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(_resolve(layout(page), page.path), encoding="utf-8")
    for name in sorted(c.used_textures):
        target = output / "textures" / f"{name}.png"
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(c.data.texture(name), target)
    index = json.dumps(search_index(pages), ensure_ascii=False, separators=(",", ":"))
    (output / "search-index.js").write_text(f"window.WIKI_INDEX={index};\n", encoding="utf-8")


def problems(output):
    """Broken links, missing files, missing anchors, duplicate ids and images without alt text."""
    found = []
    documents = {p.relative_to(output).as_posix(): p.read_text(encoding="utf-8") for p in output.rglob("*.html")}
    ids = {}
    for name, text in documents.items():
        every_id = re.findall(r'\sid="([^"]+)"', text)
        ids[name] = set(every_id)
        found += [f"{name}: id {i!r} is used twice" for i in ids[name] if every_id.count(i) > 1]
        found += [f"{name}: image without alt text" for tag in re.findall(r"<img[^>]*>", text) if " alt=" not in tag]
        if "~/" in text:
            found.append(f"{name}: unresolved ~/ path")

    def check(source, reference):
        path, _, anchor = reference.partition("#")
        if path.startswith(BASE_PATH):
            target = path[len(BASE_PATH):] or "index.html"
        elif path:
            joined = (output / source).parent / path
            target = joined.resolve().relative_to(output.resolve()).as_posix()
        else:
            target = source
        if not (output / target).is_file():
            found.append(f"{source}: {reference} does not exist")
        elif anchor and anchor not in ids.get(target, ()):
            found.append(f"{source}: {reference} has no such section")

    for name, text in documents.items():
        references = re.findall(r'(?:href|src)="([^"]+)"', text) + re.findall(r"url\(([^)]+)\)", text)
        for reference in sorted(set(map(unescape, references))):
            if not re.match(r"[a-z]+:", reference):
                check(name, reference)
    styles = (output / "style.css").read_text(encoding="utf-8")
    for reference in re.findall(r"url\(([^)]+)\)", styles):
        if not (output / reference).is_file():
            found.append(f"style.css: {reference} does not exist")
    for entry in json.loads((output / "search-index.js").read_text(encoding="utf-8")[len("window.WIKI_INDEX="):-2]):
        check("index.html", entry[2])
    return found
