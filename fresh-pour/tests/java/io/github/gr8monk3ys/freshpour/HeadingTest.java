package io.github.gr8monk3ys.freshpour;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.github.gr8monk3ys.freshpour.pour.Heading;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Rotation;
import org.junit.jupiter.api.Test;

/** Design spec rule 3: prints point the way they were made, and turn with the structure they are part of. */
class HeadingTest {
	@Test
	void eachDirectionHasItsHeading() {
		assertEquals(Heading.NORTH, Heading.of(Direction.NORTH));
		assertEquals(Heading.EAST, Heading.of(Direction.EAST));
		assertEquals(Heading.SOUTH, Heading.of(Direction.SOUTH));
		assertEquals(Heading.WEST, Heading.of(Direction.WEST));
	}

	@Test
	void headingsTurnAndNoneStaysNone() {
		assertEquals(Heading.EAST, Heading.NORTH.turned(Rotation.CLOCKWISE_90));
		assertEquals(Heading.NORTH, Heading.SOUTH.turned(Rotation.CLOCKWISE_180));
		for (Rotation rotation : Rotation.values()) {
			assertEquals(Heading.NONE, Heading.NONE.turned(rotation));
		}
	}
}
