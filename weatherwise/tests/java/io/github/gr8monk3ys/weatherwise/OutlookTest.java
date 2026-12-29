package io.github.gr8monk3ys.weatherwise;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.gr8monk3ys.weatherwise.logic.Outlook;
import org.junit.jupiter.api.Test;

/** Design spec rules 1 to 5. */
class OutlookTest {
	@Test
	void theSkySaysOnlyWhatItKnows() {
		assertEquals(Outlook.UNSURE, Outlook.at(Outlook.UNKNOWN));
		assertEquals(Outlook.UNSURE, Outlook.at(0), "while it rains");
		assertEquals(Outlook.RAIN_COMING, Outlook.at(1));
		assertEquals(Outlook.RAIN_COMING, Outlook.at(Outlook.SOON));
		assertEquals(Outlook.UNSURE, Outlook.at(Outlook.SOON + 1));
		assertEquals(Outlook.UNSURE, Outlook.at(Outlook.A_DAY_AND_MORE - 1));
		assertEquals(Outlook.FAIR, Outlook.at(Outlook.A_DAY_AND_MORE));
	}

	@Test
	void theCountdownFollowsVanillasCounters() {
		assertEquals(0, Outlook.ticksToRain(true, true, 0, 500), "raining now");
		assertEquals(500, Outlook.ticksToRain(true, false, 0, 500));
		assertEquals(6001, Outlook.ticksToRain(true, false, 6000, 1), "after /weather clear");
		assertEquals(Outlook.UNKNOWN, Outlook.ticksToRain(true, false, 0, 0), "not settled yet");
		assertEquals(Outlook.UNKNOWN, Outlook.ticksToRain(false, false, 0, 500), "weather that never changes");
	}

	@Test
	void animalsNoticeTwoMinutesAhead() {
		assertTrue(Outlook.atTheDoor(1));
		assertTrue(Outlook.atTheDoor(2400));
		assertFalse(Outlook.atTheDoor(2401));
		assertFalse(Outlook.atTheDoor(0));
		assertFalse(Outlook.atTheDoor(Outlook.UNKNOWN));
	}
}
