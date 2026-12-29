"""Fail when a loot table for Minecraft 26.4 uses keys the game stopped reading.

26.4 ignores the old keys without a warning, so a condition written the old way simply isn't there. That is how trunk
moss came to fall off by hand. Run from the repo root: python3 scripts/check_loot_tables.py
"""
import pathlib
import re
import sys

OLD = re.compile(r'"(conditions|functions|function)"\s*:')


def main():
    bad = []
    for properties in sorted(pathlib.Path(".").glob("*/gradle.properties")):
        if not re.search(r"^minecraft_version=26\.4", properties.read_text(), re.M):
            continue
        for table in sorted(properties.parent.glob("src/main/resources/data/*/loot_table/**/*.json")):
            if OLD.search(table.read_text()):
                bad.append(str(table))
    if bad:
        print("Minecraft 26.4 ignores these keys: write condition, modifier and type instead, in", *bad, sep="\n  ")
        sys.exit(1)


if __name__ == "__main__":
    main()
