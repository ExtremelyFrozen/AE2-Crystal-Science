package io.github.lounode.ae2cs.common.block.entity;

import io.github.lounode.ae2cs.common.recipe.mother_rock_growth.MotherRockGrowthRecipe;
import io.github.lounode.ae2cs.common.recipe.mother_rock_growth.MotherRockGrowthRules;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.Nullable;

final class GrowthFactoryProducts {

    private GrowthFactoryProducts() {}

    static ItemStack get(@Nullable Level level, Block motherRock, int target) {
        if (target <= ResonatingGrowthFactoryBlockEntity.CLUSTER_TARGET) {
            return CrystalGrowthChamberBlockEntity.growthProduct(level, motherRock, target);
        }
        MotherRockGrowthRecipe recipe = motherRecipe(level, motherRock);
        if (recipe == null) {
            return ItemStack.EMPTY;
        }
        ResourceLocation product = target == ResonatingGrowthFactoryBlockEntity.DUST_TARGET ? recipe.products().dust() : target == ResonatingGrowthFactoryBlockEntity.CRYSTAL_TARGET ? recipe.products().crystal() : null;
        return MotherRockGrowthRules.itemStack(product);
    }

    private static @Nullable MotherRockGrowthRecipe motherRecipe(@Nullable Level level, Block motherRock) {
        var holder = MotherRockGrowthRules.findRecipe(level, motherRock);
        return holder == null ? null : holder.value();
    }
}
