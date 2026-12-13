#!/usr/bin/env bash
# Decompiles Minecraft and copies the classes this mod touches to build/agent-sources, so an agent without access to
# Mojang's or Fabric's servers can read the real 26.x code. Run from a mod folder; only runs for commits whose message
# says [dump-sources:<folder>]. The mod's agent-sources.txt lists the files: "common <glob>" or "client <glob>".
set -u
./gradlew genSources --no-configuration-cache > genSources.log 2>&1 || { tail -50 genSources.log; }
dest=build/agent-sources
mkdir -p "$dest"
find ~/.gradle .gradle -name '*.jar' -path '*minecraft*' -name '*sources*' 2>/dev/null > "$dest/minecraft-source-jars.txt"
common=$(grep -m1 -E 'common|merged' "$dest/minecraft-source-jars.txt" || true)
client=$(grep -m1 -E 'clientOnly' "$dest/minecraft-source-jars.txt" || true)
case "$common" in ''|/*) ;; *) common="$PWD/$common" ;; esac
case "$client" in ''|/*) ;; *) client="$PWD/$client" ;; esac
if [ -f agent-sources.txt ]; then
	grep -v '^#' agent-sources.txt | while read -r side glob; do
		[ -z "$glob" ] && continue
		jar=$common
		[ "$side" = client ] && jar=$client
		[ -n "$jar" ] && (cd "$dest" && unzip -q -o "$jar" "$glob" || true)
	done
fi
find ~/.gradle .gradle -name 'fabric-*-sources.jar' 2>/dev/null | grep -E 'biome|data-attachment|item-api|gametest|gamerule|resource-conditions|registry-sync|object-builder|content-registries|lifecycle-events|networking' > "$dest/fabric-source-jars.txt" || true
while read -r jar; do case "$jar" in /*) ;; *) jar="$PWD/$jar" ;; esac; (cd "$dest" && unzip -q -o "$jar" 'net/fabricmc/*' -x '*/impl/*' || true); done < "$dest/fabric-source-jars.txt"
cp genSources.log "$dest/" || true
