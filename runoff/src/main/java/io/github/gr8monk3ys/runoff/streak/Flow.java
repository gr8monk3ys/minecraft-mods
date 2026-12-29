package io.github.gr8monk3ys.runoff.streak;

import net.minecraft.util.StringRepresentable;

/** What one side of a block space shows: nothing, a streak running through, or the end of one. */
public enum Flow implements StringRepresentable {
	NONE("none"),
	RUN("run"),
	TIP("tip");

	private final String id;

	Flow(String id) {
		this.id = id;
	}

	@Override
	public String getSerializedName() {
		return this.id;
	}
}
