.PHONY: check repo-check

# Every folder that is a Gradle build is a mod.
MODS = $(patsubst %/gradlew,%,$(sort $(wildcard */gradlew)))

# The checks that cover the whole repo, then each mod's own `make check`.
check: repo-check
	for mod in $(MODS); do $(MAKE) -C $$mod check || exit 1; done

repo-check:
	python3 scripts/agent_ratchet.py
	python3 scripts/check_loot_tables.py
	@files=$$(git ls-files --cached --others --exclude-standard -- '*.ogg' '*.wav' '*.mp3'); \
		test -z "$$files" || { echo "audio files must not ship: play a vanilla sound by id instead of adding $$files"; exit 1; }
