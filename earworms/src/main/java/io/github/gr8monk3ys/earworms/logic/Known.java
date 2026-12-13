package io.github.gr8monk3ys.earworms.logic;

import java.util.Optional;
import java.util.UUID;

/** A tune a villager knows, and the player who first played it to the village, if a player did. */
public record Known(Tune tune, Optional<UUID> writer) {
}
