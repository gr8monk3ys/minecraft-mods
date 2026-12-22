package io.github.gr8monk3ys.sunfast.north;

import io.github.gr8monk3ys.sunfast.Sunfast;
import io.github.gr8monk3ys.sunfast.SunfastRules;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.material.MapColor;

/** The north-side moss module (design spec rules 10 to 12). */
public final class NorthMoss {
	private static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, Sunfast.id("trunk_moss"));
	public static final Block TRUNK_MOSS = Registry.register(
		BuiltInRegistries.BLOCK,
		BLOCK_KEY,
		new TrunkMossBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLOW_LICHEN).mapColor(MapColor.COLOR_GREEN).lightLevel(state -> 0).setId(BLOCK_KEY))
	);
	private static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, Sunfast.id("trunk_moss"));
	public static final Item TRUNK_MOSS_ITEM = registerItem();
	/** Trunk moss in forests and taigas: data/sunfast/worldgen. Only chunks generated after the mod is added get it. */
	public static final ResourceKey<PlacedFeature> PLACED_TRUNK_MOSS = ResourceKey.create(Registries.PLACED_FEATURE, Sunfast.id("trunk_moss"));

	/** Keeps vines' rolls apart from those of lichen and moss at height 0. */
	private static final int VINE_ROLL = 6;

	private NorthMoss() {
	}

	public static void init() {
		FlammableBlockRegistry.getDefaultInstance().add(TRUNK_MOSS, 15, 100);
		BiomeModifications.addFeature(
			BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_TAIGA)), GenerationStep.Decoration.VEGETAL_DECORATION, PLACED_TRUNK_MOSS
		);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(output -> output.insertAfter(Items.GLOW_LICHEN, TRUNK_MOSS_ITEM));
	}

	/** Whether the north-side rules are on in this world. */
	public static boolean active(ServerLevel level) {
		return level.getGameRules().get(SunfastRules.NORTH_MOSS);
	}

	/**
	 * Whether to keep a growth that would attach toward {@code attachment}, so it covers the neighbour's face pointing
	 * the other way. Moss on a trunk's north face sits north of the trunk and attaches southward.
	 */
	public static boolean keep(ServerLevel level, RandomSource random, Direction attachment) {
		return !active(level) || random.nextDouble() < FacingWeights.keepChance(attachment.getOpposite().getSerializedName());
	}

	/**
	 * Whether glow lichen or trunk moss at {@code pos} may cover the face it attaches to. The answer for one face is
	 * always the same, however often the features try it.
	 */
	public static boolean keepFace(ServerLevel level, BlockPos pos, Direction attachment, boolean trunkMoss) {
		if (!active(level)) {
			return true;
		}

		String covered = attachment.getOpposite().getSerializedName();
		double chance = trunkMoss ? FacingWeights.mossKeepChance(covered) : FacingWeights.keepChance(covered);
		return FacingWeights.faceRoll(level.getSeed(), pos.getX(), pos.getY(), pos.getZ(), attachment.ordinal()) < chance;
	}

	/** The same for a vine that comes with its tree. A whole column shares one answer, so hanging vines have no gaps. */
	public static boolean keepVine(ServerLevel level, BlockPos pos, Direction attachment) {
		double chance = FacingWeights.keepChance(attachment.getOpposite().getSerializedName());
		return !active(level) || FacingWeights.faceRoll(level.getSeed(), pos.getX(), 0, pos.getZ(), VINE_ROLL + attachment.ordinal()) < chance;
	}

	private static Item registerItem() {
		BlockItem item = new BlockItem(TRUNK_MOSS, new Item.Properties().setId(ITEM_KEY).useBlockDescriptionPrefix());
		item.registerBlocks(Item.BY_BLOCK, item);
		return Registry.register(BuiltInRegistries.ITEM, ITEM_KEY, item);
	}
}
