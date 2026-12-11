#!/usr/bin/env bash
# Run from a mod's folder: copies its logs, test reports and client screenshots to the given directory.
set -u
dest=$1
mkdir -p "$dest"
cp -f build.log gametest.log clientgametest.log compat.log compat.versions compat-gametest.log compat-clientgametest.log "$dest/" 2>/dev/null || true
cp -rf build/reports/tests "$dest/unit-test-report" 2>/dev/null || true
cp -rf build/test-results "$dest/test-results" 2>/dev/null || true
if [ -d build/screenshots ]; then
	cp -rf build/screenshots "$dest/screenshots"
else
	cp -rf build/run/clientGameTest/screenshots "$dest/screenshots" 2>/dev/null || true
fi
cp -rf build/compat-screenshots "$dest/compat-screenshots" 2>/dev/null || true
cp -rf build/run/gameTest/logs "$dest/gametest-logs" 2>/dev/null || true
cp -rf build/run/clientGameTest/logs "$dest/clientgametest-logs" 2>/dev/null || true
cp -rf build/agent-sources "$dest/sources" 2>/dev/null || true
exit 0
