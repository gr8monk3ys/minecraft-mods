package io.github.gr8monk3ys.freshpour.pour;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Rotation;

/** Which way one kind of print points on a block, if it is there at all. */
public enum Heading implements StringRepresentable {
	NONE("none"),
	NORTH("north"),
	EAST("east"),
	SOUTH("south"),
	WEST("west");

	private final String id;

	Heading(String id) {
		this.id = id;
	}

	@Override
	public String getSerializedName() {
		return this.id;
	}

	public static Heading of(Direction direction) {
		return switch (direction) {
			case EAST -> EAST;
			case SOUTH -> SOUTH;
			case WEST -> WEST;
			default -> NORTH;
		};
	}

	public Heading turned(Rotation rotation) {
		return switch (this) {
			case NONE -> NONE;
			case NORTH -> of(rotation.rotate(Direction.NORTH));
			case EAST -> of(rotation.rotate(Direction.EAST));
			case SOUTH -> of(rotation.rotate(Direction.SOUTH));
			case WEST -> of(rotation.rotate(Direction.WEST));
		};
	}
}
