package io.github.gr8monk3ys.seasoned.cooking;

/** The groups a cooker keeps separate scores for. Which items belong where is set by item tags. */
public enum FoodGroup {
	MEAT("meat"),
	FISH("fish"),
	VEGETABLE("vegetable"),
	OTHER("other");

	private final String key;

	FoodGroup(String key) {
		this.key = key;
	}

	/** The tag path under {@code seasoned:seasons/} and the save key. */
	public String key() {
		return this.key;
	}
}
