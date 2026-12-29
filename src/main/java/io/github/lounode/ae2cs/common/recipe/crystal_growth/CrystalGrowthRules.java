package io.github.lounode.ae2cs.common.recipe.crystal_growth;

import io.github.lounode.ae2cs.common.init.AECSDataComponents;
import io.github.lounode.ae2cs.common.init.AECSRecipeTypes;
import io.github.lounode.ae2cs.common.item.CrystalSeedItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class CrystalGrowthRules {

    private CrystalGrowthRules() {}

    public static @Nullable RecipeHolder<CrystalGrowthRecipe> findActiveRecipe(@Nullable Level level, ItemStack stack) {
        if (level == null || stack == null || stack.isEmpty()) {
            return null;
        }

        var server = level.getServer();
        if (server == null) {
            return null;
        }
        var recipeManager = server.getRecipeManager();
        Identifier activeRecipeId = stack.get(AECSDataComponents.GROW_RECIPE);
        if (activeRecipeId != null) {
            Optional<RecipeHolder<?>> holder = recipeManager.byKey(ResourceKey.create(Registries.RECIPE, activeRecipeId));
            if (holder.isPresent() && holder.get().value() instanceof CrystalGrowthRecipe) {
                @SuppressWarnings("unchecked")
                RecipeHolder<CrystalGrowthRecipe> growthRecipe = (RecipeHolder<CrystalGrowthRecipe>) holder.get();
                return growthRecipe;
            }
            // 配方重载后暂时缺失时保留生长进度，不重新套用其他配方
            return null;
        }

        RecipeHolder<CrystalGrowthRecipe> best = null;
        Collection<RecipeHolder<CrystalGrowthRecipe>> recipes = recipeManager.recipeMap().byType(AECSRecipeTypes.CRYSTAL_GROWTH.get());
        for (RecipeHolder<CrystalGrowthRecipe> holder : recipes) {
            if (!holder.value().ingredient().test(stack)) {
                continue;
            }
            if (best == null || isBetterMatch(holder, best)) {
                best = holder;
            }
        }
        return best;
    }

    private static boolean isBetterMatch(RecipeHolder<CrystalGrowthRecipe> candidate,
                                         RecipeHolder<CrystalGrowthRecipe> current) {
        int candidatePriority = candidate.value().priority();
        int currentPriority = current.value().priority();
        if (candidatePriority != currentPriority) {
            return candidatePriority > currentPriority;
        }
        return candidate.id().compareTo(current.id()) < 0;
    }

    public static boolean isGrowable(@Nullable Level level, ItemStack stack) {
        return findActiveRecipe(level, stack) != null;
    }

    public static boolean canEnterGrowthSlot(@Nullable Level level, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (stack.has(AECSDataComponents.GROW_RECIPE)) {
            return true;
        }
        if (level == null) {
            return stack.getItem() instanceof CrystalSeedItem;
        }
        return findActiveRecipe(level, stack) != null;
    }

    public static int getGrowTicks(ItemStack stack) {
        return stack.getOrDefault(AECSDataComponents.GROW_PROCESS, 0);
    }

    public static float getProgress(@Nullable Level level, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0F;
        }
        int elapsed = Math.max(0, getGrowTicks(stack));
        RecipeHolder<CrystalGrowthRecipe> holder = findActiveRecipe(level, stack);
        int totalTicks = holder == null ? CrystalGrowthRecipe.DEFAULT_TICKS : holder.value().ticks();
        return Mth.clamp((float) elapsed / totalTicks, 0F, 1F);
    }

    public static ItemStack grow(Level level, ItemStack stack, int ticks) {
        if (level == null || level.isClientSide() || stack == null || stack.isEmpty() || ticks <= 0) {
            return stack;
        }

        RecipeHolder<CrystalGrowthRecipe> holder = findActiveRecipe(level, stack);
        if (holder == null) {
            return stack;
        }

        CrystalGrowthRecipe recipe = holder.value();
        Identifier recipeId = holder.id().identifier();
        int elapsed = Math.max(0, getGrowTicks(stack));
        int nextElapsed = (int) Math.min((long) recipe.ticks(), (long) elapsed + ticks);

        if (nextElapsed >= recipe.ticks()) {
            long totalCount = (long) stack.getCount() * recipe.result().getCount();
            int maxCount = Math.max(1, recipe.result().getMaxStackSize());
            int resultCount = (int) Math.min(totalCount, maxCount);
            ItemStack result = recipe.result().copyWithCount(resultCount);
            result.remove(AECSDataComponents.GROW_RECIPE);
            return result;
        }

        CrystalGrowthRecipe.Stage reachedStage = null;
        for (CrystalGrowthRecipe.Stage stage : recipe.stages()) {
            if ((long) nextElapsed * 100L >= (long) stage.percent() * recipe.ticks()) {
                reachedStage = stage;
            }
        }

        if (reachedStage == null) {
            stack.set(AECSDataComponents.GROW_PROCESS, nextElapsed);
            stack.set(AECSDataComponents.GROW_RECIPE, recipeId);
            return stack;
        }

        if (isSameStageItem(stack, reachedStage.item())) {
            stack.set(AECSDataComponents.GROW_PROCESS, nextElapsed);
            stack.set(AECSDataComponents.GROW_RECIPE, recipeId);
            return stack;
        }

        ItemStack stageStack = reachedStage.item().copyWithCount(stack.getCount());
        stageStack.set(AECSDataComponents.GROW_PROCESS, nextElapsed);
        stageStack.set(AECSDataComponents.GROW_RECIPE, recipeId);
        return stageStack;
    }

    private static boolean isSameStageItem(ItemStack current, ItemStack template) {
        if (!current.is(template.getItem())) {
            return false;
        }
        ItemStack left = current.copy();
        left.remove(AECSDataComponents.GROW_PROCESS);
        left.remove(AECSDataComponents.GROW_RECIPE);
        ItemStack right = template.copy();
        right.remove(AECSDataComponents.GROW_PROCESS);
        right.remove(AECSDataComponents.GROW_RECIPE);
        return ItemStack.isSameItemSameComponents(left, right);
    }
}
