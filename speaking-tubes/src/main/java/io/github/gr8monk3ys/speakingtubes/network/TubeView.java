package io.github.gr8monk3ys.speakingtubes.network;

/** The tubes a search can see. A node is a block position in game, or anything in a unit test. */
public interface TubeView<N> {
	/** The tube's age, or null when the node isn't a tube (or isn't loaded). */
	TubeAge age(N node);

	/** The tubes this tube connects to. */
	Iterable<N> connections(N node);

	/** Whether the tube is an end of a line: one connection or none. */
	boolean isMouth(N node);
}
