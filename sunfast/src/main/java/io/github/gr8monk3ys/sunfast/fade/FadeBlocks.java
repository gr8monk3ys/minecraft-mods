package io.github.gr8monk3ys.sunfast.fade;

import io.github.gr8monk3ys.sunfast.Sunfast;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jspecify.annotations.Nullable;

/**
 * Every Sunfast block, and what each one is: its colour, whether it is carpet, and its stage (design spec rules 1 to 4).
 * Stage 0 is vanilla's own dyed block; stages 1 to 3 are {@link #PREFIXES}.
 */
public final class FadeBlocks {
	public static final List<String> PREFIXES = List.of("faded", "bleached", "pale");
	public static final int LAST_STAGE = PREFIXES.size();

	/** What a fading block is. {@code waxedFresh} marks the waxed copies of vanilla's blocks, which never fade. */
	public record Kind(DyeColor colour, boolean carpet, int stage, boolean waxedFresh) {
	}

	private static final Map<DyeColor, Block[]> WOOL = new EnumMap<>(DyeColor.class);
	private static final Map<DyeColor, Block[]> CARPET = new EnumMap<>(DyeColor.class);
	private static final Map<DyeColor, Block> WAXED_WOOL = new EnumMap<>(DyeColor.class);
	private static final Map<DyeColor, Block> WAXED_CARPET = new EnumMap<>(DyeColor.class);
	private static final Map<Block, Kind> KINDS = new IdentityHashMap<>();
	private static final List<Item> TAB_ITEMS = new ArrayList<>();

	static {
		for (DyeColor colour : DyeColor.values()) {
			Block[] wool = new Block[LAST_STAGE + 1];
			Block[] carpet = new Block[LAST_STAGE + 1];
			wool[0] = Blocks.WOOL.pick(colour);
			carpet[0] = Blocks.CARPET.pick(colour);
			KINDS.put(wool[0], new Kind(colour, false, 0, false));
			KINDS.put(carpet[0], new Kind(colour, true, 0, false));
			for (int stage = 1; stage <= LAST_STAGE; stage++) {
				String name = PREFIXES.get(stage - 1) + "_" + colour.getSerializedName();
				int s = stage;
				wool[stage] = register(name + "_wool", p -> new FadedWoolBlock(p), copy(wool[0]), new Kind(colour, false, s, false));
				carpet[stage] = register(name + "_carpet", p -> new FadedCarpetBlock(colour, p), copy(carpet[0]), new Kind(colour, true, s, false));
			}

			WOOL.put(colour, wool);
			CARPET.put(colour, carpet);
		}

		// Waxed fresh blocks come after the faded ones so the tab reads stage by stage, then the waxed set.
		for (DyeColor colour : DyeColor.values()) {
			String name = "waxed_" + colour.getSerializedName();
			WAXED_WOOL.put(colour, register(name + "_wool", Block::new, copy(WOOL.get(colour)[0]), new Kind(colour, false, 0, true)));
			WAXED_CARPET.put(colour, register(name + "_carpet", p -> new FadedCarpetBlock.Waxed(colour, p), copy(CARPET.get(colour)[0]), new Kind(colour, true, 0, true)));
		}
	}

	public static final CreativeModeTab TAB = Registry.register(
		BuiltInRegistries.CREATIVE_MODE_TAB,
		Sunfast.id("sunfast"),
		FabricCreativeModeTab.builder()
			.title(Component.translatable("itemGroup.sunfast"))
			.icon(() -> new ItemStack(WOOL.get(DyeColor.RED)[2]))
			.displayItems((parameters, output) -> TAB_ITEMS.forEach(output::accept))
			.build()
	);

	private FadeBlocks() {
	}

	public static void init() {
		FlammableBlockRegistry flammable = FlammableBlockRegistry.getDefaultInstance();
		KINDS.forEach((block, kind) -> {
			if (kind.stage() > 0 || kind.waxedFresh()) {
				// Vanilla's own numbers for wool and carpet.
				if (kind.carpet()) {
					flammable.add(block, 60, 20);
				} else {
					flammable.add(block, 30, 60);
				}
			}
		});
	}

	public static @Nullable Kind kind(Block block) {
		return KINDS.get(block);
	}

	/** Wool or carpet of this colour at this stage, 0 being vanilla's block. */
	public static Block stage(DyeColor colour, boolean carpet, int stage) {
		return (carpet ? CARPET : WOOL).get(colour)[stage];
	}

	public static Block waxedFresh(DyeColor colour, boolean carpet) {
		return (carpet ? WAXED_CARPET : WAXED_WOOL).get(colour);
	}

	/** Every block a fading block can be: all stages and the waxed fresh one, for one colour and shape. */
	public static List<Block> family(DyeColor colour, boolean carpet) {
		List<Block> blocks = new ArrayList<>(List.of((carpet ? CARPET : WOOL).get(colour)));
		blocks.add(waxedFresh(colour, carpet));
		return blocks;
	}

	private static BlockBehaviour.Properties copy(Block vanilla) {
		return BlockBehaviour.Properties.ofFullCopy(vanilla);
	}

	private static Block register(String id, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties, Kind kind) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, Sunfast.id(id));
		Block block = factory.apply(properties.setId(blockKey));
		// Before it is registered: registering is when the game asks, once and for all, whether each state ticks.
		KINDS.put(block, kind);
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Sunfast.id(id));
		BlockItem item = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
		item.registerBlocks(Item.BY_BLOCK, item);
		Registry.register(BuiltInRegistries.ITEM, itemKey, item);
		TAB_ITEMS.add(item);
		return block;
	}
}
