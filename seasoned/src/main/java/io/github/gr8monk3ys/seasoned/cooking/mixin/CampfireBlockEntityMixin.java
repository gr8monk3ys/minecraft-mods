package io.github.gr8monk3ys.seasoned.cooking.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.gr8monk3ys.seasoned.cooking.SeasoningFeature;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CampfireBlockEntity.class)
abstract class CampfireBlockEntityMixin {
	/** The signal comparators were last told, or -1 when this campfire has just loaded. */
	@Unique
	private int seasoned$told = -1;

	// The cook time is fixed when the food goes on, so a campfire that levels up mid-cook speeds up the next item.
	@ModifyExpressionValue(method = "placeFood", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/crafting/CampfireCookingRecipe;cookingTime()I"))
	private int seasoned$seasonedCookTime(int vanillaTicks, @Local(argsOnly = true) ItemStack placeItem) {
		CampfireBlockEntity campfire = (CampfireBlockEntity) (Object) this;
		return SeasoningFeature.tierFor(campfire, placeItem).cookTime(vanillaTicks);
	}

	@WrapOperation(method = "cookTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Containers;dropItemStack(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V"))
	private static void seasoned$seasonAndRecord(Level level, double x, double y, double z, ItemStack result, Operation<Void> original, @Local(argsOnly = true) CampfireBlockEntity campfire, @Local(ordinal = 0) ItemStack ingredient) {
		ItemStack seasoned = SeasoningFeature.season(result, SeasoningFeature.tierFor(campfire, ingredient));
		original.call(level, x, y, z, seasoned);
		SeasoningFeature.recordCook(campfire, ingredient);
	}

	@Inject(method = "cookTick", at = @At("HEAD"))
	private static void seasoned$rain(ServerLevel level, BlockPos pos, BlockState state, CampfireBlockEntity campfire, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> recipeCache, CallbackInfo ci) {
		SeasoningFeature.rainTick(level, pos, campfire);
	}

	@Inject(method = "cookTick", at = @At("TAIL"))
	private static void seasoned$tellComparatorsWhileLit(ServerLevel level, BlockPos pos, BlockState state, CampfireBlockEntity campfire, RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> recipeCache, CallbackInfo ci) {
		seasoned$tellComparators(level, campfire);
	}

	@Inject(method = "cooldownTick", at = @At("TAIL"))
	private static void seasoned$tellComparatorsWhileOut(Level level, BlockPos pos, BlockState state, CampfireBlockEntity campfire, CallbackInfo ci) {
		seasoned$tellComparators(level, campfire);
	}

	@Unique
	private static void seasoned$tellComparators(Level level, CampfireBlockEntity campfire) {
		CampfireBlockEntityMixin self = (CampfireBlockEntityMixin) (Object) campfire;
		self.seasoned$told = SeasoningFeature.tellComparators(level, campfire, self.seasoned$told);
	}
}
