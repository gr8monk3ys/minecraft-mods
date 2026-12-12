package io.github.gr8monk3ys.seasoned.cooking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SeasoningScoresTest {
	private static SeasoningScores cook(SeasoningScores scores, FoodGroup group, int times) {
		for (int i = 0; i < times; i++) {
			scores = scores.afterCooking(group);
		}

		return scores;
	}

	@Test
	void eachCookAddsOneToItsGroup() {
		SeasoningScores scores = cook(SeasoningScores.EMPTY, FoodGroup.FISH, 3);
		assertEquals(3.0F, scores.fish());
		assertEquals(0.0F, scores.meat());
	}

	@Test
	void tiersArriveAtTheirThresholds() {
		assertSame(SeasoningTier.NONE, cook(SeasoningScores.EMPTY, FoodGroup.FISH, 15).tier(FoodGroup.FISH));
		assertSame(SeasoningTier.LIGHTLY, cook(SeasoningScores.EMPTY, FoodGroup.FISH, 16).tier(FoodGroup.FISH));
		assertSame(SeasoningTier.WELL, cook(SeasoningScores.EMPTY, FoodGroup.FISH, 64).tier(FoodGroup.FISH));
		assertSame(SeasoningTier.MASTER, cook(SeasoningScores.EMPTY, FoodGroup.FISH, 128).tier(FoodGroup.FISH));
	}

	@Test
	void scoresStopAtTheCap() {
		SeasoningScores scores = cook(SeasoningScores.EMPTY, FoodGroup.MEAT, 500);
		assertEquals(SeasoningScores.CAP, scores.meat());
	}

	@Test
	void cookingAnotherGroupWearsTheOthersDown() {
		SeasoningScores fish = cook(SeasoningScores.EMPTY, FoodGroup.FISH, 100);
		SeasoningScores after = fish.afterCooking(FoodGroup.MEAT);
		assertEquals(99.0F, after.fish(), 0.0001F);
		assertEquals(1.0F, after.meat());
	}

	@Test
	void aMasterSmokerLosesTheTierAfterEnoughOtherCooking() {
		SeasoningScores master = cook(SeasoningScores.EMPTY, FoodGroup.FISH, 128);
		// 0.99^1 is the first step below 128, so a single beef drops it to well.
		assertSame(SeasoningTier.WELL, master.afterCooking(FoodGroup.MEAT).tier(FoodGroup.FISH));
		// About 70 other cooks take it from 128 below 64.
		assertSame(SeasoningTier.LIGHTLY, cook(master, FoodGroup.MEAT, 70).tier(FoodGroup.FISH));
	}

	@Test
	void rainTakesFivePercent() {
		SeasoningScores scores = new SeasoningScores(100, 20, 0, 40).afterRain();
		assertEquals(95.0F, scores.meat(), 0.0001F);
		assertEquals(19.0F, scores.fish(), 0.0001F);
		assertEquals(38.0F, scores.other(), 0.0001F);
	}

	@Test
	void badSavedValuesAreCleaned() {
		SeasoningScores scores = new SeasoningScores(Float.NaN, -3, 1000, Float.POSITIVE_INFINITY);
		assertEquals(0.0F, scores.meat());
		assertEquals(0.0F, scores.fish());
		assertEquals(SeasoningScores.CAP, scores.vegetable());
		assertEquals(0.0F, scores.other());
		assertTrue(SeasoningScores.EMPTY.isEmpty());
	}

	@Test
	void bestTierIsTheHighestGroup() {
		SeasoningScores scores = new SeasoningScores(20, 70, 0, 0);
		assertSame(SeasoningTier.WELL, scores.bestTier());
		assertEquals(2, scores.bestTier().level());
	}
}
