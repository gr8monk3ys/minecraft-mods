package io.github.gr8monk3ys.woodwideweb.web;

import io.github.gr8monk3ys.woodwideweb.WoodWideWebRules;
import io.github.gr8monk3ys.woodwideweb.logic.Growth;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Faster saplings, shared bone meal and the brushed threads (design spec rules 4 to 8). */
public final class WebGrowth {
	/** Pale, fine threads, like fungal hyphae in soil: vanilla's dust particle in a cream colour. */
	private static final DustParticleOptions THREAD = new DustParticleOptions(0xEDE3C8, 0.6F);
	private WebGrowth() {
	}

	public static void init() {
		UseBlockCallback.EVENT.register(WebGrowth::onUseBlock);
	}

	/** The extra growth chance this sapling has now (0 when the network is off or nothing reaches it). */
	public static double extraChance(ServerLevel level, BlockPos sapling) {
		if (!Network.active(level)) {
			return 0.0;
		}

		Network.Link link = Network.linkFor(level, sapling);
		return Growth.extraChance(link.linked(), link.mother(), level.getGameRules().get(WoodWideWebRules.MOTHER_TREE_BONUS));
	}

	/**
	 * Called at the start of a sapling's random tick: a linked sapling may grow a step on top of vanilla's chance. Returns
	 * whether it did, and then vanilla must not roll as well, because the block it was going to grow has changed.
	 */
	public static boolean onRandomTick(SaplingBlock sapling, BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.getMaxLocalRawBrightness(pos.above()) < SaplingBlock.BRIGHTNESS_FOR_SAPLING_GROWTH || !Network.active(level)) {
			return false;
		}

		// Roll first: most ticks miss even the biggest chance, and then the network needn't be searched at all.
		double roll = random.nextDouble();
		double most = Growth.firstRoll(Growth.extraChance(true, true, level.getGameRules().get(WoodWideWebRules.MOTHER_TREE_BONUS)));
		if (roll < most && roll < Growth.firstRoll(extraChance(level, pos))) {
			sapling.advanceTree(level, pos, state, random);
			return true;
		}

		return false;
	}

	/** Called after bone meal grew a sapling: the other saplings on the same network may grow too. */
	public static void onBoneMeal(ServerLevel level, BlockPos pos, RandomSource random) {
		if (!Network.active(level)) {
			return;
		}

		int radius = Network.radius(level);
		List<Network.Tree> near = Network.treesNear(level, pos, radius);
		if (near.isEmpty()) {
			return;
		}

		Set<BlockPos> saplings = new LinkedHashSet<>();
		for (Network.Tree tree : Network.network(level, near, radius)) {
			saplings.addAll(Network.saplingsNear(level, tree.root(), radius));
		}

		saplings.remove(pos);
		for (BlockPos other : saplings) {
			BlockState state = level.getBlockState(other);
			if (state.getBlock() instanceof SaplingBlock sapling && random.nextDouble() < Growth.SHARED_BONE_MEAL) {
				sapling.advanceTree(level, other, state, random);
				level.sendParticles(ParticleTypes.HAPPY_VILLAGER, other.getX() + 0.5, other.getY() + 0.5, other.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.0);
			}
		}
	}

	/** The networked tree a click on {@code pos} points at: its bottom log, or the mushroom beside it. */
	public static Network.@Nullable Tree treeClicked(Level level, BlockPos pos) {
		Network.Tree tree = Network.treeAt(level, pos);
		if (tree != null || !Network.isMushroom(level.getBlockState(pos))) {
			return tree;
		}

		for (Direction side : Direction.Plane.HORIZONTAL) {
			tree = Network.treeAt(level, pos.relative(side));
			if (tree != null) {
				return tree;
			}
		}

		return null;
	}

	/** Draws a pale thread from the tree to each tree and sapling it links to; returns how many. */
	public static int showThreads(ServerLevel level, Network.Tree tree) {
		int radius = Network.radius(level);
		Set<BlockPos> targets = new LinkedHashSet<>();
		for (Network.Tree other : Network.treesNear(level, tree.root(), radius)) {
			targets.add(other.root());
		}

		targets.addAll(Network.saplingsNear(level, tree.root(), radius));
		targets.remove(tree.root());
		Vec3 from = Vec3.atBottomCenterOf(tree.root()).add(0, 0.25, 0);
		for (BlockPos target : targets) {
			Vec3 to = Vec3.atBottomCenterOf(target).add(0, 0.25, 0);
			int steps = Math.max(1, (int) Math.ceil(from.distanceTo(to) * 4));
			for (int i = 0; i <= steps; i++) {
				Vec3 at = from.lerp(to, i / (double) steps);
				level.sendParticles(THREAD, at.x, at.y, at.z, 1, 0.02, 0.01, 0.02, 0.0);
			}
		}

		return targets.size();
	}

	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (player.isSpectator() || !player.getItemInHand(hand).is(Items.BRUSH)) {
			return InteractionResult.PASS;
		}

		Network.Tree tree = treeClicked(level, hit.getBlockPos());
		if (tree == null) {
			return InteractionResult.PASS;
		}

		if (level instanceof ServerLevel server && Network.active(server)) {
			showThreads(server, tree);
		}

		return InteractionResult.SUCCESS;
	}
}
