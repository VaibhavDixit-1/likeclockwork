#!/usr/bin/env python3
"""Fetch Phosphor icons as Android VectorDrawables and update AppIcons.

Usage:
  # Batch: semantic=phosphor[:weight]
  scripts/phosphor-icons.py add timer=timer clock=clock:duotone close=x:bold

  # Single icon: semantic phosphor [weight] (weight defaults to duotone)
  scripts/phosphor-icons.py add timer timer
  scripts/phosphor-icons.py add close x bold

  scripts/phosphor-icons.py sync
  scripts/phosphor-icons.py remove edit delete

Run from anywhere; paths are resolved relative to the repository root.
Only Python's standard library is required. Downloaded SVGs are cached in
.tmp/phosphor-cache.
"""

from __future__ import annotations

import concurrent.futures
import json
import re
import sys
import urllib.error
import urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import NoReturn

ROOT = Path(__file__).resolve().parent.parent
ANDROID = ROOT / "android"
MANIFEST = ANDROID / "app-icons.json"
DRAWABLE_DIR = ANDROID / "src" / "main" / "res" / "drawable"
APP_ICONS_KT = (
    ANDROID
    / "src"
    / "main"
    / "java"
    / "com"
    / "likeclockwork"
    / "app"
    / "ui"
    / "icons"
    / "AppIcons.kt"
)
CACHE_DIR = ROOT / ".tmp" / "phosphor-cache"

PHOSPHOR_REF = "2b75f3ad12b420c9504ef05df8d2564a28f8500e"
WEIGHTS = ("thin", "light", "regular", "bold", "fill", "duotone")
DEFAULT_WEIGHT = "duotone"

RESOURCE_PREFIX = "app_icon_"
KOTLIN_KEYWORDS = {
    "as", "break", "class", "continue", "do", "else", "false", "for", "fun",
    "if", "in", "interface", "is", "null", "object", "package", "return",
    "super", "this", "throw", "true", "try", "typealias", "typeof", "val",
    "var", "when", "while",
}


def fail(message: str) -> NoReturn:
    print(f"error: {message}", file=sys.stderr)
    raise SystemExit(1)


def snake_semantic(raw: str) -> str:
    value = raw.strip().replace("-", "_")
    value = re.sub(r"([a-z0-9])([A-Z])", r"\1_\2", value)
    value = re.sub(r"[^A-Za-z0-9_]", "_", value)
    value = re.sub(r"_+", "_", value).strip("_").lower()
    if not value or not re.match(r"^[a-z][a-z0-9_]*$", value):
        fail(f"invalid semantic name: {raw!r} (use letters, digits and underscores)")
    return value


def kotlin_name(semantic: str) -> str:
    parts = semantic.split("_")
    name = parts[0] + "".join(p[:1].upper() + p[1:] for p in parts[1:])
    if name in KOTLIN_KEYWORDS:
        fail(f"semantic name {semantic!r} maps to Kotlin keyword {name!r}; pick another name")
    return name


def load_manifest() -> dict:
    if not MANIFEST.exists():
        return {"phosphor_ref": PHOSPHOR_REF, "icons": {}}
    try:
        data = json.loads(MANIFEST.read_text(encoding="utf-8"))
    except json.JSONDecodeError as e:
        fail(f"invalid {MANIFEST}: {e}")
    if not isinstance(data, dict) or not isinstance(data.get("icons"), dict):
        fail(f"invalid manifest shape in {MANIFEST}")
    data["phosphor_ref"] = data.get("phosphor_ref") or PHOSPHOR_REF
    return data


def save_manifest(data: dict) -> None:
    ordered = {
        "phosphor_ref": data.get("phosphor_ref", PHOSPHOR_REF),
        "icons": dict(sorted(data["icons"].items())),
    }
    MANIFEST.write_text(
        json.dumps(ordered, indent=2, ensure_ascii=False) + "\n",
        encoding="utf-8",
    )


def parse_entry(arg: str) -> tuple[str, str, str]:
    if "=" not in arg:
        fail(f"expected semantic=phosphor[:weight], got {arg!r}")
    semantic_raw, spec = arg.split("=", 1)
    if ":" in spec:
        phosphor, weight = spec.rsplit(":", 1)
    else:
        phosphor, weight = spec, DEFAULT_WEIGHT
    return normalize_entry(semantic_raw, phosphor, weight)


def normalize_entry(semantic_raw: str, phosphor: str, weight: str) -> tuple[str, str, str]:
    semantic = snake_semantic(semantic_raw)
    kotlin_name(semantic)
    phosphor = phosphor.strip().lower()
    if not re.match(r"^[a-z0-9]+(?:-[a-z0-9]+)*$", phosphor):
        fail(f"invalid Phosphor icon name: {phosphor!r}")
    weight = weight.strip().lower()
    if weight not in WEIGHTS:
        fail(f"invalid weight {weight!r}; choose one of: {', '.join(WEIGHTS)}")
    return semantic, phosphor, weight


def parse_add_args(args: list[str]) -> list[tuple[str, str, str]]:
    if not args:
        fail("add needs at least one icon: semantic=phosphor[:weight]")
    if all("=" in a for a in args):
        return [parse_entry(a) for a in args]
    if any("=" in a for a in args):
        fail("mix either semantic=phosphor[:weight] entries or positional args, not both")
    if len(args) in (2, 3):
        return [
            normalize_entry(
                args[0],
                args[1],
                args[2] if len(args) == 3 else DEFAULT_WEIGHT,
            )
        ]
    fail(
        "add expects semantic=phosphor[:weight] entries, "
        "or: semantic phosphor [weight]"
    )


def svg_filename(phosphor: str, weight: str) -> str:
    if weight == "regular":
        return f"{phosphor}.svg"
    return f"{phosphor}-{weight}.svg"


def svg_url(phosphor: str, weight: str, ref: str) -> str:
    return (
        f"https://raw.githubusercontent.com/phosphor-icons/core/{ref}"
        f"/assets/{weight}/{svg_filename(phosphor, weight)}"
    )


def fetch_svg(phosphor: str, weight: str, ref: str, cache: bool = True) -> str:
    filename = svg_filename(phosphor, weight)
    cache_path = CACHE_DIR / ref / weight / filename
    if cache and cache_path.exists():
        return cache_path.read_text(encoding="utf-8")
    url = svg_url(phosphor, weight, ref)
    request = urllib.request.Request(url, headers={"User-Agent": "likeclockwork-icon-script"})
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            text = response.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        if e.code == 404:
            fail(
                f"Phosphor icon not found: {phosphor!r} with weight {weight!r} "
                f"(checked {url})"
            )
        fail(f"failed to fetch {url}: HTTP {e.code}")
    except urllib.error.URLError as e:
        fail(f"failed to fetch {url}: {e.reason}")
    if cache:
        cache_path.parent.mkdir(parents=True, exist_ok=True)
        cache_path.write_text(text, encoding="utf-8")
    return text


def local_name(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def number(value: float) -> str:
    text = f"{value:g}"
    return text


def convert_svg_to_vector(svg_text: str, phosphor: str, weight: str) -> str:
    try:
        root = ET.fromstring(svg_text)
    except ET.ParseError as e:
        fail(f"invalid SVG for {phosphor} ({weight}): {e}")

    if local_name(root.tag) != "svg":
        fail(f"unexpected SVG root for {phosphor} ({weight})")

    view_box = root.attrib.get("viewBox", "0 0 256 256").replace(",", " ").split()
    if len(view_box) != 4:
        fail(f"unsupported viewBox for {phosphor} ({weight}): {root.attrib.get('viewBox')!r}")
    min_x, min_y, width, height = (float(v) for v in view_box)
    if min_x != 0 or min_y != 0:
        fail(f"nonzero viewBox origin is not supported for {phosphor} ({weight})")

    root_fill = root.attrib.get("fill", "currentColor")
    root_stroke = root.attrib.get("stroke", "none")
    paths: list[str] = []

    def process_element(element: ET.Element, inherited_fill: str, inherited_stroke: str) -> None:
        tag = local_name(element.tag)
        if tag in ("title", "desc", "metadata"):
            return
        if tag in ("g", "svg"):
            fill = element.attrib.get("fill", inherited_fill)
            stroke = element.attrib.get("stroke", inherited_stroke)
            for child in element:
                process_element(child, fill, stroke)
            return
        if tag != "path":
            if tag == "rect" and element.attrib.get("fill") == "none":
                return
            fail(f"unsupported SVG element <{tag}> in {phosphor} ({weight})")

        attrs = element.attrib
        d = attrs.get("d", "").strip()
        if not d:
            return

        fill = attrs.get("fill", inherited_fill).strip()
        stroke = attrs.get("stroke", inherited_stroke).strip()
        fill_none = fill == "none" or fill == "transparent"
        stroke_none = stroke in ("", "none", "transparent")
        if fill_none and stroke_none:
            return

        opacity = float(attrs.get("opacity", "1"))
        fill_opacity = float(attrs.get("fill-opacity", "1"))
        stroke_opacity = float(attrs.get("stroke-opacity", "1"))

        parts: list[str] = []
        if not fill_none:
            parts.append('android:fillColor="#FF000000"')
            fill_alpha = opacity * fill_opacity
            if fill_alpha < 0.999:
                parts.append(f'android:fillAlpha="{number(fill_alpha)}"')
            fill_rule = attrs.get("fill-rule", "nonzero")
            if fill_rule == "evenodd":
                parts.append('android:fillType="evenOdd"')
        elif not stroke_none:
            parts.append('android:fillColor="#00000000"')

        if not stroke_none:
            parts.append('android:strokeColor="#FF000000"')
            stroke_alpha = opacity * stroke_opacity
            if stroke_alpha < 0.999:
                parts.append(f'android:strokeAlpha="{number(stroke_alpha)}"')
            stroke_width = float(attrs.get("stroke-width", "1"))
            parts.append(f'android:strokeWidth="{number(stroke_width)}"')
            linecap = attrs.get("stroke-linecap", "butt")
            if linecap in ("butt", "round", "square"):
                parts.append(f'android:strokeLineCap="{linecap}"')
            linejoin = attrs.get("stroke-linejoin", "miter")
            if linejoin in ("miter", "round", "bevel"):
                parts.append(f'android:strokeLineJoin="{linejoin}"')

        parts.append(f'android:pathData="{d}"')
        attrs_text = "\n        ".join(parts)
        paths.append(f"    <path\n        {attrs_text} />")

    for child in root:
        process_element(child, root_fill, root_stroke)

    if not paths:
        fail(f"no drawable paths found in {phosphor} ({weight})")

    header = (
        f"<!-- Generated by scripts/phosphor-icons.py from Phosphor "
        f"'{phosphor}' ({weight}). Do not edit by hand. -->"
    )
    body = "\n".join(paths)
    viewport_width = number(width)
    viewport_height = number(height)
    return (
        f"{header}\n"
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
        '    android:width="24dp"\n'
        '    android:height="24dp"\n'
        f'    android:viewportWidth="{viewport_width}"\n'
        f'    android:viewportHeight="{viewport_height}">\n'
        f"{body}\n"
        "</vector>\n"
    )


def drawable_name(semantic: str) -> str:
    return f"{RESOURCE_PREFIX}{semantic}"


def render_icon(item: tuple[str, dict], ref: str) -> tuple[str, str]:
    semantic, entry = item
    phosphor = entry["phosphor"]
    weight = entry["weight"]
    svg = fetch_svg(phosphor, weight, ref)
    xml = convert_svg_to_vector(svg, phosphor, weight)
    return semantic, xml


def regenerate_app_icons(icons: dict) -> None:
    lines = [
        "package com.likeclockwork.app.ui.icons",
        "",
        "import com.likeclockwork.app.R",
        "",
        "/** Generated by scripts/phosphor-icons.py from android/app-icons.json. Do not edit by hand. */",
        "object AppIcons {",
    ]
    for semantic in sorted(icons):
        name = kotlin_name(semantic)
        resource = drawable_name(semantic)
        lines.append(f"    val {name}: AppIconRef = AppIconRef(R.drawable.{resource})")
    lines.append("}")
    lines.append("")
    APP_ICONS_KT.parent.mkdir(parents=True, exist_ok=True)
    APP_ICONS_KT.write_text("\n".join(lines), encoding="utf-8")


def prune_orphan_drawables(icons: dict) -> None:
    expected = {f"{drawable_name(s)}.xml" for s in icons}
    if not DRAWABLE_DIR.exists():
        return
    for path in DRAWABLE_DIR.glob(f"{RESOURCE_PREFIX}*.xml"):
        if path.name not in expected:
            path.unlink()


def materialize_icons(icons: dict, ref: str) -> list[Path]:
    items = list(icons.items())

    def work(item: tuple[str, dict]) -> tuple[str, str]:
        return render_icon(item, ref)

    # Fetch and convert everything first so a bad name writes nothing.
    with concurrent.futures.ThreadPoolExecutor(max_workers=8) as executor:
        rendered = list(executor.map(work, items))

    paths: list[Path] = []
    DRAWABLE_DIR.mkdir(parents=True, exist_ok=True)
    for semantic, xml in rendered:
        path = DRAWABLE_DIR / f"{drawable_name(semantic)}.xml"
        path.write_text(xml, encoding="utf-8")
        paths.append(path)
    save_manifest({"phosphor_ref": ref, "icons": icons})
    regenerate_app_icons(icons)
    prune_orphan_drawables(icons)
    return paths


def cmd_add(args: list[str]) -> None:
    entries = parse_add_args(args)
    manifest = load_manifest()
    icons = manifest["icons"]
    previous = set(icons)
    specs_to_semantic = {
        (v["phosphor"], v["weight"]): k for k, v in icons.items()
    }
    new_entries: list[tuple[str, str, str]] = []
    seen_in_call: set[str] = set()
    seen_specs: dict[tuple[str, str], str] = {}
    for semantic, phosphor, weight in entries:
        if semantic in seen_in_call:
            fail(f"duplicate semantic in this call: {semantic}")
        seen_in_call.add(semantic)
        spec = (phosphor, weight)
        if spec in seen_specs:
            fail(
                f"{semantic} and {seen_specs[spec]} both use "
                f"{phosphor}:{weight}; keep one semantic name"
            )
        seen_specs[spec] = semantic
        existing = specs_to_semantic.get(spec)
        if existing is not None and existing != semantic:
            fail(
                f"{semantic} would duplicate {existing} "
                f"({phosphor}:{weight}); reuse AppIcons.{kotlin_name(existing)}"
            )
        new_entries.append((semantic, phosphor, weight))

    for semantic, phosphor, weight in new_entries:
        icons[semantic] = {"phosphor": phosphor, "weight": weight}

    ref = manifest.get("phosphor_ref", PHOSPHOR_REF)
    materialize_icons(icons, ref)
    for semantic, phosphor, weight in new_entries:
        action = "updated" if semantic in previous else "added"
        print(f"{action} {semantic}: {phosphor}:{weight} -> {drawable_name(semantic)}.xml")
    print(f"updated AppIcons.kt ({len(icons)} icons)")


def cmd_sync(_: list[str]) -> None:
    manifest = load_manifest()
    icons = manifest["icons"]
    ref = manifest.get("phosphor_ref", PHOSPHOR_REF)
    materialize_icons(icons, ref)
    print(f"synced {len(icons)} icons -> {DRAWABLE_DIR}")
    print("updated AppIcons.kt")


def cmd_remove(args: list[str]) -> None:
    if not args:
        fail("remove needs at least one semantic name")
    manifest = load_manifest()
    icons = manifest["icons"]
    ref = manifest.get("phosphor_ref", PHOSPHOR_REF)
    removed = []
    for raw in args:
        semantic = snake_semantic(raw)
        if semantic not in icons:
            fail(f"unknown semantic icon: {semantic}")
        del icons[semantic]
        removed.append(semantic)
    materialize_icons(icons, ref)
    for semantic in removed:
        print(f"removed {semantic}")
    print(f"updated AppIcons.kt ({len(icons)} icons)")


def main() -> None:
    if len(sys.argv) < 2 or sys.argv[1] in ("-h", "--help", "help"):
        print(__doc__.strip())
        return
    command = sys.argv[1]
    args = sys.argv[2:]
    if command == "add":
        cmd_add(args)
    elif command == "sync":
        cmd_sync(args)
    elif command == "remove":
        cmd_remove(args)
    else:
        fail(f"unknown command {command!r}; use add, remove or sync")


if __name__ == "__main__":
    main()
