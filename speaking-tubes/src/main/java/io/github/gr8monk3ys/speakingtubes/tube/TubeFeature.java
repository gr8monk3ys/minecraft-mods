package io.github.gr8monk3ys.speakingtubes.tube;

import io.github.gr8monk3ys.speakingtubes.SpeakingTubes;
import java.util.Set;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class TubeFeature {
	private static final WeatheringCopperCollection<String> IDS = WeatheringCopperCollection.prefixWithState(WeatheringCopperCollection.create("copper_tube"));

	public static final WeatheringCopperCollection<Block> BLOCKS = WeatheringCopperCollection.registerBlocks(
		IDS, TubeFeature::registerBlock, TubeBlock::new, WeatheringTubeBlock::new, TubeFeature::blockProperties
	);
	public static final WeatheringCopperCollection<Item> ITEMS = WeatheringCopperCollection.registerItems(IDS, BLOCKS, TubeFeature::registerItem);
	public static final BlockEntityType<TubeBlockEntity> BLOCK_ENTITY = Registry.register(
		BuiltInRegistries.BLOCK_ENTITY_TYPE, SpeakingTubes.id("copper_tube"), new BlockEntityType<>(TubeBlockEntity::new, Set.copyOf(BLOCKS.asList()))
	);

	private TubeFeature() {
	}

	public static void init() {
		Registry.register(BuiltInRegistries.BLOCK_TYPE, SpeakingTubes.id("copper_tube"), TubeBlock.CODEC);
		Registry.register(BuiltInRegistries.BLOCK_TYPE, SpeakingTubes.id("weathering_copper_tube"), WeatheringTubeBlock.CODEC);
		OxidizableBlocksRegistry.registerWeatheringCopperBlocks(BLOCKS);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.REDSTONE_BLOCKS)
			.register(output -> output.insertAfter(Items.SCULK_SENSOR, ITEMS.asList().toArray(ItemLike[]::new)));
	}

	private static BlockBehaviour.Properties blockProperties(WeatherState weatherState) {
		return BlockBehaviour.Properties.of()
			.mapColor(state -> Blocks.COPPER_BLOCK.weathering().pick(weatherState).defaultMapColor())
			.requiresCorrectToolForDrops()
			.strength(3.0F, 6.0F)
			.sound(SoundType.COPPER)
			.noOcclusion();
	}

	private static Block registerBlock(String id, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, SpeakingTubes.id(id));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
	}

	private static Item registerItem(String id, Block block) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, SpeakingTubes.id(id));
		BlockItem item = new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix());
		item.registerBlocks(Item.BY_BLOCK, item);
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}
}
