#!/usr/bin/env python3
"""Fails when an enum class that a navigation destination takes as an argument has no @Keep.

Usage: scripts/nav-keep-check.py
  Reads the Kotlin code of this repository (NAV_KEEP_ROOT: read that folder instead; tests).
  Exit 0: one summary line, "nav-keep-check: <n> đích, không enum nào thiếu @Keep.".
  Exit 1: one line per enum without @Keep, no summary line. Only error lines hold "nhưng thiếu @Keep".

Why: Navigation Compose finds the class of an enum argument by its full name when it builds the navigation graph.
R8 renames that class in the release build, so the app stops as soon as it opens, while the release build, check.sh
and the emulator tests (which run a build R8 has not shrunk) all pass. @Keep (androidx.annotation.Keep) on the enum
class keeps its name (CLAUDE.md, Viết một feature mới, bước 6).

What it reads: every .kt file whose path relative to the root has the form <...>/src/<source set>/<...> (the first
src folder of the path, the source set is the folder right after it), except source sets whose name starts with test
or androidTest. So src/main and the source sets of variants and build types (app/src/staging, src/release) are read,
since they go into a build; src/test, src/testStaging and src/androidTest are not. Folders named build and folders
whose name starts with a dot (.git, .gradle, .claude/worktrees) are skipped. Comments are removed first, keeping line
numbers; strings in double quotes are kept, so "https://..." in an enum constant is not a comment.

How:
- Destinations: the names in composable<X>, dialog<X> and navigation<X>, last part after a dot.
- Arguments of a destination: every class X (not an enum class) with a primary constructor; the parameter list is
  split at top-level commas, annotations are dropped, the type is the text after ":" up to a top-level "=". Every name
  in the type counts, last part after a dot: List<Mode> gives List and Mode, com.x.Kind? gives Kind.
- Enums: every enum class, kept when the annotations and modifiers right before it hold @Keep or
  @androidx.annotation.Keep.
- Error: an enum that is not kept and whose name is an argument type of a destination; one line per enum, naming the
  first such destination by name.

Limits, on purpose:
- Only @Keep counts; -keep rules in .pro files are not read: one way, checked where the enum is declared.
- Names are compared without packages. Two enums with the same name in two packages: both need @Keep when that name is
  an argument of a destination. A class that is not a destination but has the name of one (in another package, or in
  another source set such as src/staging and src/production): its parameters are merged into the destination, so its
  enums may be reported. Both cases only report too much, never too little; fix with @Keep or a new name.
- Only destinations written as composable<X>, dialog<X> or navigation<X> are found. A wrapper of the app (an inline
  function with reified T that calls composable<T>, used as animatedComposable<X>) and destinations of other libraries
  (bottomSheet<X> of Material Navigation) are not: enums of those destinations are missed.
- Enums of libraries (not declared in the repository) are not checked. A typealias to an enum is not followed. A raw
  string (three quotes) holding // may hide the rest of its line.
- Splitting parameters counts brackets without reading strings: '"' (a double quote in single quotes) makes the rest of
  the line a string, and a default value holding ",", "(" or "<" in a string (val title: String = "a, b") may shift the
  split, so the types after it are read wrong (too much or too little). A comparison ">" outside a string in a default
  value (val big: Boolean = a > b) closes a bracket: the parameter list ends there and the types after it are missed.
- A primary constructor with an annotation that has arguments (class X @OptIn(Y::class) constructor(...)), or with
  "actual constructor", is not found: the types of that class are missed.
- Before "enum class", only annotations and visibility modifiers are read. @Keep written before an annotation with
  nested brackets (@Keep @Suppress(names = arrayOf("x")) enum class) or before another modifier such as expect or
  actual (@Keep actual enum class) is not seen: that enum is reported although it is kept; fix by writing @Keep
  right before "enum class".
- Every folder named build is skipped, also a package folder (src/main/kotlin/com/x/build/): its destinations and
  enums are missed.
- A block comment inside a block comment ends at the first "*/": the rest of the outer comment is read as code, so a
  destination written there counts and its enums may be reported.
- A class of the app used as an argument needs its own NavType through typeMap; this script does not check it.
Messages are in Vietnamese for the team; comments are in English.
"""

import os
import re
import sys
from pathlib import Path

ROOT = Path(os.environ.get("NAV_KEEP_ROOT") or Path(__file__).resolve().parent.parent)
SKIPPED_DIRS = {"build"}
DESTINATION_USE = re.compile(r"\b(composable|dialog|navigation)\s*<\s*([A-Za-z_][\w.]*)\s*>")
ENUM_DECL = re.compile(r"\benum\s+class\s+([A-Za-z_]\w*)")
# "class Name", optional type parameters, optional visibility, annotations and "constructor", then "(".
CLASS_DECL = re.compile(
    r"\bclass\s+([A-Za-z_]\w*)\s*(?:<[^>{(]*>)?\s*(?:(?:private|internal|public|protected)\s+)?"
    r"(?:@[\w.]+\s+)*(?:constructor\s*)?\("
)
ENUM_BEFORE = re.compile(r"\benum\s+$")
# Annotations and visibility modifiers right before "enum class".
ENUM_HEAD = re.compile(r"((?:@[\w.]+(?:\([^)]*\))?\s*|(?:public|internal|private|protected)\s+)*)$")
KEEP = re.compile(r"@(?:androidx\.annotation\.)?Keep\b")
ANNOTATION = re.compile(r"@(?:\w+:)?[\w.]+(?:\([^)]*\))?")
TYPE_NAME = re.compile(r"[A-Za-z_][\w.]*")
OPENERS, CLOSERS = "(<[{", ")>]}"


def strip_comments(text):
    """Removes // and /* */ comments, keeping newlines; strings in double quotes are copied as they are."""
    out, i, n = [], 0, len(text)
    while i < n:
        if text.startswith("//", i):
            end = text.find("\n", i)
            i = n if end < 0 else end
        elif text.startswith("/*", i):
            end = text.find("*/", i + 2)
            end = n if end < 0 else end + 2
            out.append("\n" * text.count("\n", i, end))
            i = end
        elif text[i] == '"':
            end = i + 1
            while end < n and text[end] not in '"\n':
                end += 2 if text[end] == "\\" else 1
            out.append(text[i : end + 1])
            i = end + 1
        else:
            out.append(text[i])
            i += 1
    return "".join(out)


def in_build(rel):
    """True for a file of a source set that goes into a build: <...>/src/<source set>/<...>, not a test source set."""
    parts = rel.split("/")
    if "src" not in parts[:-2]:
        return False
    source_set = parts[parts.index("src") + 1]
    return not (source_set.startswith("test") or source_set.startswith("androidTest"))


def kotlin_files():
    for folder, dirs, files in os.walk(ROOT):
        dirs[:] = sorted(d for d in dirs if d not in SKIPPED_DIRS and not d.startswith("."))
        for name in sorted(files):
            if not name.endswith(".kt"):
                continue
            path = Path(folder) / name
            rel = path.relative_to(ROOT).as_posix()
            if in_build(rel):
                yield rel, strip_comments(path.read_text(encoding="utf-8", errors="replace"))


def depth_step(text, k):
    """+1 for an opening bracket, -1 for a closing one, 0 otherwise; the ">" of "->" is not a bracket."""
    c = text[k]
    if c in OPENERS:
        return 1
    if c in CLOSERS and not (c == ">" and k > 0 and text[k - 1] == "-"):
        return -1
    return 0


def parameter_list(text, start):
    """The text between the "(" at start and its closing bracket."""
    depth = 0
    for k in range(start, len(text)):
        depth += depth_step(text, k)
        if depth == 0:
            return text[start + 1 : k]
    return ""


def split_top_level(text, separator):
    """Splits at the separator characters that are outside any bracket."""
    parts, depth, begin = [], 0, 0
    for k, c in enumerate(text):
        depth += depth_step(text, k)
        if c == separator and depth == 0:
            parts.append(text[begin:k])
            begin = k + 1
    parts.append(text[begin:])
    return parts


def parameter_types(parameters):
    """Every type name (last part after a dot) in the types of a parameter list."""
    names = set()
    for parameter in split_top_level(parameters, ","):
        parameter = ANNOTATION.sub(" ", parameter)
        if ":" not in parameter:
            continue
        declared_type = split_top_level(parameter.split(":", 1)[1], "=")[0]
        names.update(name.split(".")[-1] for name in TYPE_NAME.findall(declared_type))
    return names


def main():
    destinations, class_types, enums = set(), {}, {}
    for rel, text in kotlin_files():
        destinations.update(m.group(2).split(".")[-1] for m in DESTINATION_USE.finditer(text))
        for m in CLASS_DECL.finditer(text):
            if ENUM_BEFORE.search(text, max(0, m.start() - 40), m.start()):
                continue
            types = parameter_types(parameter_list(text, m.end() - 1))
            class_types.setdefault(m.group(1), set()).update(types)
        for m in ENUM_DECL.finditer(text):
            head = ENUM_HEAD.search(text, max(0, m.start() - 2000), m.start()).group(1)
            line = text.count("\n", 0, m.start()) + 1
            enums.setdefault(m.group(1), []).append((rel, line, bool(KEEP.search(head))))

    errors = {}
    for destination in sorted(destinations):
        for type_name in sorted(class_types.get(destination, ())):
            for rel, line, kept in enums.get(type_name, []):
                if not kept:
                    errors.setdefault((rel, line), (type_name, destination))
    for (rel, line), (enum_name, destination) in sorted(errors.items()):
        print(
            f"{rel}:{line}: enum {enum_name} là tham số của đích {destination} nhưng thiếu @Keep "
            "(androidx.annotation.Keep). Navigation tìm lớp enum theo tên đầy đủ, R8 đổi tên lớp ở bản release và "
            "app dừng khi dựng đồ thị điều hướng (CLAUDE.md, Viết một feature mới, bước 6)."
        )
    if errors:
        return 1
    print(f"nav-keep-check: {len(destinations)} đích, không enum nào thiếu @Keep.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
