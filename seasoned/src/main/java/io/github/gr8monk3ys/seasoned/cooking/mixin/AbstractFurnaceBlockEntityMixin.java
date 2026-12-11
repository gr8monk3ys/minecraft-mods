package io.github.gr8monk3ys.seasoned.cooking.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningFeature;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningTier;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Smokers only: furnaces and blast furnaces stay vanilla (spec, "What stays vanilla"). */
@Mixin(AbstractFurnaceBlockEntity.class)
abstract class AbstractFurnaceBlockEntityMixin {
	private static final int INGREDIENT_SLOT = 0;
	private static final int RESULT_SLOT = 2;

	@ModifyReturnValue(method = "getTotalCookTime(Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I", at = @At("RETURN"))
	private static int seasoned$seasonedCookTime(int vanillaTicks, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
		if (!(furnace instanceof SmokerBlockEntity)) {
			return vanillaTicks;
		}

		return SeasoningFeature.tierFor(furnace, furnace.getItem(INGREDIENT_SLOT)).cookTime(vanillaTicks);
	}

	// Seasoning the result here, before vanilla checks that it fits the output slot, keeps canBurn and burn agreeing.
	@ModifyExpressionValue(method = "serverTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/AbstractCookingRecipe;assemble(Lnet/minecraft/world/item/crafting/SingleRecipeInput;)Lnet/minecraft/world/item/ItemStack;"))
	private static ItemStack seasoned$seasonResult(ItemStack result, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
		if (!(furnace instanceof SmokerBlockEntity) || result.isEmpty()) {
			return result;
		}

		// Spec rule 5: match what's already waiting in the output, so the stack grows instead of the smoker stalling.
		ItemStack waiting = furnace.getItem(RESULT_SLOT);
		SeasoningTier tier = !waiting.isEmpty() && waiting.getItem() == result.getItem()
			? SeasoningFeature.tierOf(waiting)
			: SeasoningFeature.tierFor(furnace, furnace.getItem(INGREDIENT_SLOT));
		return SeasoningFeature.season(result, tier);
	}

	@WrapOperation(method = "serverTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/NonNullList;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V"))
	private static void seasoned$record(NonNullList<ItemStack> items, ItemStack ingredient, ItemStack result, Operation<Void> original, @Local(argsOnly = true) AbstractFurnaceBlockEntity furnace) {
		// Copied first: burn shrinks the ingredient stack, and its last item leaves it empty.
		ItemStack cooked = ingredient.copyWithCount(1);
		original.call(items, ingredient, result);
		if (furnace instanceof SmokerBlockEntity) {
			SeasoningFeature.recordCook(furnace, cooked);
		}
	}
}
