#!/usr/bin/env python3
"""Builds the DWM wiki. Needs only Python 3.10 or newer.

    python3 wiki/build.py            write the site to wiki/dist
    python3 wiki/build.py --serve    write it, then show it at http://localhost:8000/DWM/
"""

import argparse
import sys
from functools import partial
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from content import creatures, home, items, planets, structures, tardis  # noqa: E402
from generator import site  # noqa: E402

OUTPUT = Path(__file__).resolve().parent / "dist"


def all_pages():
    return [*home.pages(), *planets.pages(), *creatures.pages(), *structures.pages(), *tardis.pages(), *items.pages()]


class PagesHandler(SimpleHTTPRequestHandler):
    """Serves the site under the same path as GitHub Pages."""

    def translate_path(self, path):
        if path.startswith(site.BASE_PATH):
            path = path[len(site.BASE_PATH) - 1:]
        return super().translate_path(path)


def main():
    parser = argparse.ArgumentParser(description="Build the DWM wiki.")
    parser.add_argument("--output", type=Path, default=OUTPUT)
    parser.add_argument("--serve", action="store_true", help="show the finished site locally")
    parser.add_argument("--port", type=int, default=8000)
    options = parser.parse_args()

    pages = all_pages()
    site.write(pages, options.output)
    problems = site.problems(options.output)
    for problem in problems:
        print(problem, file=sys.stderr)
    if problems:
        sys.exit(f"{len(problems)} problems found")
    print(f"Wrote {len(pages)} pages to {options.output}")

    if options.serve:
        print(f"Open http://localhost:{options.port}{site.BASE_PATH}")
        handler = partial(PagesHandler, directory=str(options.output))
        ThreadingHTTPServer(("127.0.0.1", options.port), handler).serve_forever()


if __name__ == "__main__":
    main()
