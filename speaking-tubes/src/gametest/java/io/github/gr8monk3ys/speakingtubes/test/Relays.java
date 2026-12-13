package io.github.gr8monk3ys.speakingtubes.test;

import io.github.gr8monk3ys.speakingtubes.relay.RelayFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Counts relays inside one test's area, so tests running side by side don't see each other's. */
final class Relays implements RelayFeature.Watcher {
	private final GameTestHelper helper;
	private int events;
	private int sounds;

	private Relays(GameTestHelper helper) {
		this.helper = helper;
	}

	static Relays watch(GameTestHelper helper) {
		Relays relays = new Relays(helper);
		RelayFeature.watch(relays);
		helper.runBeforeTestEnd(() -> RelayFeature.unwatch(relays));
		return relays;
	}

	@Override
	public void relayed(net.minecraft.server.level.ServerLevel level, BlockPos mouth, boolean sound) {
		AABB bounds = this.helper.getBounds();
		if (level == this.helper.getLevel() && bounds.contains(Vec3.atCenterOf(mouth))) {
			if (sound) {
				this.sounds++;
			} else {
				this.events++;
			}
		}
	}

	int events() {
		return this.events;
	}

	int sounds() {
		return this.sounds;
	}
}
