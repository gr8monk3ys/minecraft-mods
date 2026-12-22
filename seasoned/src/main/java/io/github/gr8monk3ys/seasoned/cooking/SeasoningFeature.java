package io.github.gr8monk3ys.seasoned.cooking;

import com.mojang.serialization.Codec;
import io.github.gr8monk3ys.seasoned.Seasoned;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;

/**
 * Campfires, soul campfires and smokers keep a {@link SeasoningScores} and cook better as it rises. The rules are in
 * {@code docs/specs/2026-12-11-first-release-design.md}; the hooks into vanilla are the mixins in this package.
 */
public final class SeasoningFeature {
	public static final int RAIN_INTERVAL_TICKS = 100;

	/** Saved on the cooker's block entity, so breaking the block loses it (spec rule 7). */
	public static final AttachmentType<SeasoningScores> SCORES = AttachmentRegistry.createPersistent(Seasoned.id("scores"), SeasoningScoresCodec.CODEC);

	/** The tier, 1 to 3, of food that came out of a seasoned cooker (spec rule 4). */
	public static final DataComponentType<Integer> SEASONING = Registry.register(
		BuiltInRegistries.DATA_COMPONENT_TYPE,
		Seasoned.id("seasoning"),
		DataComponentType.<Integer>builder().persistent(Codec.intRange(1, 3)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	public static final GameRule<Boolean> ENABLED = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.MISC).buildAndRegister(Seasoned.id("seasoning"));
	public static final GameRule<Boolean> RAIN_STRIPS_CAMPFIRES = GameRuleBuilder.forBoolean(true).category(GameRuleCategory.MISC).buildAndRegister(Seasoned.id("rain_strips_campfires"));

	private static final TagKey<Item> MEAT = TagKey.create(Registries.ITEM, Seasoned.id("seasons/meat"));
	private static final TagKey<Item> FISH = TagKey.create(Registries.ITEM, Seasoned.id("seasons/fish"));
	private static final TagKey<Item> VEGETABLE = TagKey.create(Registries.ITEM, Seasoned.id("seasons/vegetable"));

	private SeasoningFeature() {
	}

	public static void init() {
	}

	public static boolean isEnabled(Level level) {
		return level instanceof ServerLevel serverLevel && serverLevel.getGameRules().get(ENABLED);
	}

	public static FoodGroup groupOf(ItemStack stack) {
		if (stack.typeHolder().is(MEAT)) {
			return FoodGroup.MEAT;
		}

		if (stack.typeHolder().is(FISH)) {
			return FoodGroup.FISH;
		}

		if (stack.typeHolder().is(VEGETABLE)) {
			return FoodGroup.VEGETABLE;
		}

		return FoodGroup.OTHER;
	}

	public static SeasoningScores scores(BlockEntity cooker) {
		return cooker.getAttachedOrElse(SCORES, SeasoningScores.EMPTY);
	}

	public static void setScores(BlockEntity cooker, SeasoningScores scores) {
		cooker.setAttached(SCORES, scores);
	}

	/** The tier the next item of this kind cooks at. */
	public static SeasoningTier tierFor(BlockEntity cooker, ItemStack ingredient) {
		if (!isEnabled(cooker.getLevel())) {
			return SeasoningTier.NONE;
		}

		return scores(cooker).tier(groupOf(ingredient));
	}

	public static void recordCook(BlockEntity cooker, ItemStack ingredient) {
		if (isEnabled(cooker.getLevel())) {
			setScores(cooker, scores(cooker).afterCooking(groupOf(ingredient)));
		}
	}

	public static SeasoningTier tierOf(ItemStack food) {
		Integer level = food.get(SEASONING);
		return level == null ? SeasoningTier.NONE : SeasoningTier.forLevel(level);
	}

	/** A copy of freshly cooked food marked with {@code tier} and its saturation raised to match. */
	public static ItemStack season(ItemStack result, SeasoningTier tier) {
		if (tier == SeasoningTier.NONE || result.isEmpty()) {
			return result;
		}

		ItemStack seasoned = result.copy();
		seasoned.set(SEASONING, tier.level());
		FoodProperties food = seasoned.get(DataComponents.FOOD);
		if (food != null) {
			seasoned.set(DataComponents.FOOD, new FoodProperties(food.nutrition(), tier.saturation(food.saturation()), food.canAlwaysEat()));
		}

		return seasoned;
	}

	/** Spec rule 6: a lit campfire with rain falling on it loses a share of every score every 5 seconds. */
	public static void rainTick(ServerLevel level, BlockPos pos, CampfireBlockEntity campfire) {
		if (level.getGameTime() % RAIN_INTERVAL_TICKS != 0 || !level.getGameRules().get(ENABLED) || !level.getGameRules().get(RAIN_STRIPS_CAMPFIRES)) {
			return;
		}

		SeasoningScores scores = scores(campfire);
		if (!scores.isEmpty() && level.isRainingAt(pos.above())) {
			setScores(campfire, scores.afterRain());
		}
	}

	/**
	 * Tells comparators when a campfire's signal is not the one they were last told, whether a cook, the rain or the
	 * game rule changed it. {@code told} is negative for a campfire that has just loaded: the rule may have changed while
	 * it was away, so a seasoned one speaks up once. Returns the signal comparators now know.
	 */
	public static int tellComparators(Level level, CampfireBlockEntity campfire, int told) {
		int signal = comparatorSignal(campfire);
		if (signal != told && (told >= 0 || !scores(campfire).isEmpty())) {
			level.updateNeighbourForOutputSignal(campfire.getBlockPos(), campfire.getBlockState().getBlock());
		}

		return signal;
	}

	/** Spec rule 8: 0 for unseasoned up to 3 for master, from the best group. Always 0 with the mod's rule off (rule 9). */
	public static int comparatorSignal(BlockEntity cooker) {
		return isEnabled(cooker.getLevel()) ? scores(cooker).bestTier().level() : 0;
	}
}
