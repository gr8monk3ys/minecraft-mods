#!/usr/bin/env python3
"""Find the newest Fabric build of each named Modrinth project for one Minecraft version.

Usage: compat-versions.py MINECRAFT_VERSION NAME=SLUG [NAME=SLUG ...] > compat.versions

Prints one line per mod found, "name=maven.modrinth:slug:versionid[,maven.modrinth:dep:versionid...]", with each
required dependency added. A mod with no build for that version is reported on stderr and left out, so the compat
run tests what exists. The chosen ids are printed so they can be pinned in build.gradle once they've passed.
"""
import json
import sys
import urllib.parse
import urllib.request

API = "https://api.modrinth.com/v2"
HEADERS = {"User-Agent": "minecraft-mods-ci (github.com/gr8monk3ys/minecraft-mods)"}


def get(path, **query):
    url = API + path
    if query:
        url += "?" + urllib.parse.urlencode({k: json.dumps(v) for k, v in query.items()})
    with urllib.request.urlopen(urllib.request.Request(url, headers=HEADERS), timeout=30) as response:
        return json.load(response)


def newest(project, mc):
    versions = get(f"/project/{project}/version", game_versions=[mc], loaders=["fabric"])
    releases = [v for v in versions if v["version_type"] == "release"] or versions
    return releases[0] if releases else None


def main():
    mc, pairs = sys.argv[1], sys.argv[2:]
    for pair in pairs:
        name, slug = pair.split("=", 1)
        version = newest(slug, mc)
        if version is None:
            print(f"compat: {slug} has no Fabric build for {mc}, skipping {name}", file=sys.stderr)
            continue

        coords = [f"maven.modrinth:{slug}:{version['id']}"]
        for dep in version.get("dependencies", []):
            if dep["dependency_type"] != "required" or not dep.get("project_id"):
                continue
            dep_slug = get(f"/project/{dep['project_id']}")["slug"]
            if dep_slug == "fabric-api":
                continue
            dep_version = get(f"/version/{dep['version_id']}") if dep.get("version_id") else newest(dep_slug, mc)
            if dep_version is None:
                print(f"compat: {slug} needs {dep_slug}, which has no build for {mc}; skipping {name}", file=sys.stderr)
                break
            coords.append(f"maven.modrinth:{dep_slug}:{dep_version['id']}")
        else:
            print(f"compat: {name} -> {slug} {version['version_number']} ({', '.join(coords)})", file=sys.stderr)
            print(f"{name}={','.join(coords)}")


if __name__ == "__main__":
    main()
