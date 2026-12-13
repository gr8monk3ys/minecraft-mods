package io.github.gr8monk3ys.sunfast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Checks the faded colours tools/gen_fade_assets.py wrote, by the rules in the design spec. */
class FadePaletteTest {
	private static final List<String> COLOURS = List.of(
		"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray",
		"light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"
	);
	private static final Map<String, List<int[]>> PALETTE = new LinkedHashMap<>();

	@BeforeAll
	static void load() throws IOException {
		String json = Files.readString(Path.of("src/main/resources/assets/sunfast/fade_palette.json"));
		Matcher entry = Pattern.compile("\"(\\w+)\":\\s*\\[([^\\]]*)\\]").matcher(json);
		while (entry.find()) {
			Matcher hex = Pattern.compile("\"([0-9A-F]{6})\"").matcher(entry.group(2));
			List<int[]> stages = new java.util.ArrayList<>();
			while (hex.find()) {
				int value = Integer.parseInt(hex.group(1), 16);
				stages.add(new int[] {value >> 16 & 255, value >> 8 & 255, value & 255});
			}

			PALETTE.put(entry.group(1), stages);
		}
	}

	/** Relative luminance, 0 to 1. */
	private static double luminance(int[] rgb) {
		double[] linear = new double[3];
		for (int i = 0; i < 3; i++) {
			double c = rgb[i] / 255.0;
			linear[i] = c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
		}

		return 0.2126 * linear[0] + 0.7152 * linear[1] + 0.0722 * linear[2];
	}

	/** How far the colour is from grey: the spread of its channels, 0 to 255. */
	private static int saturation(int[] rgb) {
		return Math.max(rgb[0], Math.max(rgb[1], rgb[2])) - Math.min(rgb[0], Math.min(rgb[1], rgb[2]));
	}

	@Test
	void everyColourHasFourStages() {
		assertEquals(COLOURS, List.copyOf(PALETTE.keySet()));
		PALETTE.forEach((colour, stages) -> assertEquals(4, stages.size(), colour));
	}

	@Test
	void eachStageIsLighterAndNoMoreColourfulThanTheLast() {
		PALETTE.forEach((colour, stages) -> {
			if (colour.equals("white")) {
				return;
			}

			for (int stage = 1; stage < 4; stage++) {
				assertTrue(luminance(stages.get(stage)) > luminance(stages.get(stage - 1)), colour + " stage " + stage + " is not lighter");
				assertTrue(saturation(stages.get(stage)) <= saturation(stages.get(stage - 1)) + 2, colour + " stage " + stage + " is more saturated");
			}
		});
	}

	@Test
	void whiteYellowsInsteadOfGettingLighter() {
		List<int[]> white = PALETTE.get("white");
		for (int stage = 1; stage < 4; stage++) {
			int[] rgb = white.get(stage);
			int[] before = white.get(stage - 1);
			assertTrue(rgb[2] < before[2], "white stage " + stage + " is not yellower");
			assertTrue(luminance(rgb) > 0.85, "white stage " + stage + " got too dark");
		}
	}

	@Test
	void stagesStayDistinguishable() {
		PALETTE.forEach((colour, stages) -> {
			for (int stage = 1; stage < 4; stage++) {
				int[] a = stages.get(stage);
				int[] b = stages.get(stage - 1);
				int distance = Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) + Math.abs(a[2] - b[2]);
				assertTrue(distance >= 12, colour + " stage " + stage + " looks the same as the stage before");
			}
		});
	}
}
