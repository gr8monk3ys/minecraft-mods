.PHONY: check test gametest

# Everything CI runs that works headless: compile, unit tests, jar build, server GameTests.
# Client GameTests need a display and sound device, so CI runs them separately (see .github/workflows/build.yml).
check:
	sh ./gradlew build runGameTest

test:
	sh ./gradlew test

gametest:
	sh ./gradlew runGameTest
