package io.github.gr8monk3ys.sunfast.fade;

import io.github.gr8monk3ys.sunfast.SunfastRules;
import io.github.gr8monk3ys.sunfast.fade.FadeBlocks.Kind;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** When dyed wool and carpet fade, and how wax, axes and dye change them (design spec rules 2 to 4). */
public final class Fading {
	/**
	 * The chance one random tick in sunlight moves a block a stage on, at {@code fade_speed} 100. A block gets about
	 * 3 random ticks per 4096 game ticks, so a day's 12,000 or so ticks of daylight give it about 9; 0.045 makes a stage
	 * take about 2.5 sunny days (*tune*).
	 */
	public static final float CHANCE = 0.045F;
	/** Vanilla's level event for honeycomb on copper: the wax particles. */
	private static final int WAX_ON = 3003;

	private Fading() {
	}

	public static void init() {
		UseBlockCallback.EVENT.register(Fading::onUseBlock);
	}

	/** Whether a block can fade any further: dyed, short of the last stage and not waxed. */
	public static boolean canStillFade(BlockState state) {
		Kind kind = FadeBlocks.kind(state.getBlock());
		return kind != null && !kind.waxedFresh() && kind.stage() < FadeBlocks.LAST_STAGE && !isWaxed(state);
	}

	public static boolean isWaxed(BlockState state) {
		return state.hasProperty(FadedWoolBlock.WAXED) && state.getValue(FadedWoolBlock.WAXED);
	}

	/** Whether sunlight reaches the block now: open sky above it, daytime, and no rain. */
	public static boolean inSunlight(Level level, BlockPos pos) {
		return level.isBrightOutside() && !level.isRaining() && !level.isThundering() && level.canSeeSky(pos.above());
	}

	public static void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!canStillFade(state) || !level.getGameRules().get(SunfastRules.FADING) || !inSunlight(level, pos)) {
			return;
		}

		float chance = CHANCE * level.getGameRules().get(SunfastRules.FADE_SPEED) / 100.0F;
		if (random.nextFloat() < chance) {
			level.setBlockAndUpdate(pos, next(state));
		}
	}

	/** The block one stage further on. Only for a block that {@link #canStillFade}. */
	public static BlockState next(BlockState state) {
		Kind kind = FadeBlocks.kind(state.getBlock());
		return FadeBlocks.stage(kind.colour(), kind.carpet(), kind.stage() + 1).defaultBlockState();
	}

	/** Honeycomb: faded blocks keep their stage with {@code waxed=true}; vanilla's become the waxed fresh block. */
	public static @Nullable BlockState waxed(BlockState state) {
		Kind kind = FadeBlocks.kind(state.getBlock());
		if (kind == null || kind.waxedFresh() || isWaxed(state)) {
			return null;
		}

		return kind.stage() == 0
			? FadeBlocks.waxedFresh(kind.colour(), kind.carpet()).defaultBlockState()
			: state.setValue(FadedWoolBlock.WAXED, true);
	}

	/** An axe takes the wax off again. */
	public static @Nullable BlockState scraped(BlockState state) {
		Kind kind = FadeBlocks.kind(state.getBlock());
		if (kind == null) {
			return null;
		}

		if (kind.waxedFresh()) {
			return FadeBlocks.stage(kind.colour(), kind.carpet(), 0).defaultBlockState();
		}

		return isWaxed(state) ? state.setValue(FadedWoolBlock.WAXED, false) : null;
	}

	/** Dye of the block's own colour brings a faded block back to full colour, keeping any wax. */
	public static @Nullable BlockState restored(BlockState state, DyeColor dye) {
		Kind kind = FadeBlocks.kind(state.getBlock());
		if (kind == null || kind.stage() == 0 || kind.colour() != dye) {
			return null;
		}

		return isWaxed(state)
			? FadeBlocks.waxedFresh(kind.colour(), kind.carpet()).defaultBlockState()
			: FadeBlocks.stage(kind.colour(), kind.carpet(), 0).defaultBlockState();
	}

	private static InteractionResult onUseBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
		if (player.isSpectator() || !player.mayBuild()) {
			return InteractionResult.PASS;
		}

		BlockPos pos = hit.getBlockPos();
		BlockState state = level.getBlockState(pos);
		if (FadeBlocks.kind(state.getBlock()) == null) {
			return InteractionResult.PASS;
		}

		ItemStack stack = player.getItemInHand(hand);
		BlockState changed;
		int event;
		SoundEvent sound;
		if (stack.is(Items.HONEYCOMB)) {
			changed = waxed(state);
			event = WAX_ON;
			sound = SoundEvents.HONEYCOMB_WAX_ON.value();
		} else if (stack.is(ItemTags.AXES)) {
			changed = scraped(state);
			event = LevelEvent.PARTICLES_WAX_OFF;
			sound = SoundEvents.AXE_WAX_OFF.value();
		} else {
			DyeColor dye = stack.get(DataComponents.DYE);
			changed = dye == null || !(stack.getItem() instanceof DyeItem) ? null : restored(state, dye);
			event = -1;
			sound = SoundEvents.DYE_USE;
		}

		if (changed == null) {
			return InteractionResult.PASS;
		}

		if (!level.isClientSide()) {
			level.setBlock(pos, changed, Block.UPDATE_ALL_IMMEDIATE);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, changed));
			if (stack.is(ItemTags.AXES)) {
				stack.hurtAndBreak(1, player, hand);
			} else {
				stack.consume(1, player);
			}
		}

		// On both sides, as vanilla does: the server tells everyone but this player, whose own client plays them at once.
		if (event >= 0) {
			level.levelEvent(player, event, pos, 0);
		}

		level.playSound(player, pos, sound, SoundSource.BLOCKS);
		return InteractionResult.SUCCESS;
	}
}
