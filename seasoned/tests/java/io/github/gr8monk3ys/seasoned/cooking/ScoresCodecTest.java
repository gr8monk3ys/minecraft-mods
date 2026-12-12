package io.github.gr8monk3ys.seasoned.cooking;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import org.junit.jupiter.api.Test;

// The save format of a cooker's scores. It only needs DataFixerUpper, not the game.
class ScoresCodecTest {
	@Test
	void scoresRoundTrip() {
		SeasoningScores scores = new SeasoningScores(12.5F, 128, 0, 3);
		JsonElement saved = SeasoningScoresCodec.CODEC.encodeStart(JsonOps.INSTANCE, scores).getOrThrow();
		assertEquals(scores, SeasoningScoresCodec.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
	}

	@Test
	void missingGroupsLoadAsZero() {
		JsonObject saved = new JsonObject();
		saved.addProperty("fish", 40);
		assertEquals(new SeasoningScores(0, 40, 0, 0), SeasoningScoresCodec.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
	}
}
