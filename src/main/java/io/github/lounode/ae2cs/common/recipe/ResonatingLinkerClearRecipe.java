package io.github.lounode.ae2cs.common.recipe;

import io.github.lounode.ae2cs.common.init.AECSItems;
import io.github.lounode.ae2cs.common.init.AECSRecipeSerializers;
import io.github.lounode.ae2cs.common.item.ResonatingLinkerItem;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;

public class ResonatingLinkerClearRecipe extends CustomRecipe {

    private final CraftingBookCategory category;

    public ResonatingLinkerClearRecipe(CraftingBookCategory category) {
        this.category = category;
    }

    @Override
    public @NotNull CraftingBookCategory category() {
        return category;
    }

    @Override
    public boolean matches(CraftingInput input, @NotNull Level level) {
        ItemStack linker = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }

            if (!stack.is(AECSItems.RESONATING_LINKER.get()) || !linker.isEmpty()) {
                return false;
            }

            linker = stack;
        }

        return !linker.isEmpty() && ResonatingLinkerItem.hasBoundProvider(linker);
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingInput input) {
        return AECSItems.RESONATING_LINKER.toStack();
    }

    @Override
    public @NotNull RecipeSerializer<ResonatingLinkerClearRecipe> getSerializer() {
        return AECSRecipeSerializers.RESONATING_LINKER_CLEAR.get();
    }
}
