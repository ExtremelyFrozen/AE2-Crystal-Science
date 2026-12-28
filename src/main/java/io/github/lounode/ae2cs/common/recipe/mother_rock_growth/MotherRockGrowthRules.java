package io.github.lounode.ae2cs.common.recipe.mother_rock_growth;

import io.github.lounode.ae2cs.common.init.AECSRecipeTypes;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.Nullable;

public final class MotherRockGrowthRules {

    private MotherRockGrowthRules() {}

    public static @Nullable RecipeHolder<MotherRockGrowthRecipe> findRecipe(@Nullable Level level, @Nullable Block block) {
        if (block == null || block == net.minecraft.world.level.block.Blocks.AIR) {
            return null;
        }
        return findRecipe(level, BuiltInRegistries.BLOCK.getKey(block));
    }

    public static @Nullable RecipeHolder<MotherRockGrowthRecipe> findRecipe(@Nullable Level level, @Nullable ResourceLocation blockId) {
        if (level == null || blockId == null) {
            return null;
        }
        RecipeHolder<MotherRockGrowthRecipe> best = null;
        for (RecipeHolder<MotherRockGrowthRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(AECSRecipeTypes.MOTHER_ROCK_GROWTH.get())) {
            if (!holder.value().containsBlock(blockId)) {
                continue;
            }
            if (best == null || isBetterMatch(holder, best)) {
                best = holder;
            }
        }
        return best;
    }

    private static boolean isBetterMatch(RecipeHolder<MotherRockGrowthRecipe> candidate,
                                         RecipeHolder<MotherRockGrowthRecipe> current) {
        int candidatePriority = candidate.value().priority();
        int currentPriority = current.value().priority();
        if (candidatePriority != currentPriority) {
            return candidatePriority > currentPriority;
        }
        return candidate.id().compareTo(current.id()) < 0;
    }

    public static boolean isDecayTarget(@Nullable Level level, @Nullable Block block) {
        if (level == null || block == null || block == net.minecraft.world.level.block.Blocks.AIR) {
            return false;
        }
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);
        for (RecipeHolder<MotherRockGrowthRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(AECSRecipeTypes.MOTHER_ROCK_GROWTH.get())) {
            for (MotherRockGrowthRecipe.Budding entry : holder.value().budding()) {
                if (entry.decay() != null && entry.decay().result().equals(blockId)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static @Nullable Block block(ResourceLocation id) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
    }

    public static ItemStack itemStack(@Nullable ResourceLocation id) {
        if (id == null) {
            return ItemStack.EMPTY;
        }
        return BuiltInRegistries.ITEM.getOptional(id).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }
}
