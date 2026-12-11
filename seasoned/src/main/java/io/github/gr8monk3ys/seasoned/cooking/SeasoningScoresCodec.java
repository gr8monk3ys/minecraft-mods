package io.github.gr8monk3ys.seasoned.cooking;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** The save format of a cooker's scores. Kept apart from {@link SeasoningFeature} so it loads without the game's registries. */
public final class SeasoningScoresCodec {
	public static final Codec<SeasoningScores> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.FLOAT.optionalFieldOf("meat", 0.0F).forGetter(SeasoningScores::meat),
		Codec.FLOAT.optionalFieldOf("fish", 0.0F).forGetter(SeasoningScores::fish),
		Codec.FLOAT.optionalFieldOf("vegetable", 0.0F).forGetter(SeasoningScores::vegetable),
		Codec.FLOAT.optionalFieldOf("other", 0.0F).forGetter(SeasoningScores::other)
	).apply(instance, SeasoningScores::new));

	private SeasoningScoresCodec() {
	}
}
