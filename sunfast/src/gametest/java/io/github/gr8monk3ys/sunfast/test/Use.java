package io.github.gr8monk3ys.sunfast.test;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** A player right-clicking a block with an item, as the game does it. */
final class Use {
	private Use() {
	}

	static ServerPlayer holding(GameTestHelper helper, GameType gameType, ItemStack stack) {
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(gameType);
		player.setItemInHand(InteractionHand.MAIN_HAND, stack);
		return player;
	}

	static InteractionResult rightClick(GameTestHelper helper, ServerPlayer player, BlockPos relative) {
		BlockPos absolute = helper.absolutePos(relative);
		BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);
		return player.gameMode.useItemOn(player, helper.getLevel(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
	}
}
