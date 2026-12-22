package io.github.lounode.ae2cs.common.recipe.crystal_aggregator;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.IntFunction;

public interface AggregatorRecipe {

    List<SizedIngredient> required();

    ItemStack result();

    @Nullable
    SizedFluidIngredient fluidInput();

    FluidStack fluidOutput();

    int energyCost();

    default boolean matchesFluid(FluidStack fluid) {
        var ingredient = fluidInput();
        return ingredient == null || ingredient.test(fluid);
    }

    @Nullable
    default int[] findAssignment(int slotCount, IntFunction<ItemStack> stackAt) {
        var ingredients = required();
        if (ingredients.isEmpty() || ingredients.size() > slotCount) return null;

        int[] candidates = new int[ingredients.size()];
        for (int index = 0; index < ingredients.size(); index++) {
            var ingredient = ingredients.get(index);
            for (int slot = 0; slot < slotCount; slot++) {
                if (ingredient.test(stackAt.apply(slot))) candidates[index] |= 1 << slot;
            }
            if (candidates[index] == 0) return null;
        }

        int[] slots = new int[ingredients.size()];
        // Each used-slot mask identifies the current ingredient and the remaining slots.
        return assign(candidates, slots, new boolean[1 << slotCount], 0, 0) ? slots : null;
    }

    private static boolean assign(int[] candidates, int[] slots, boolean[] failed, int ingredientIndex, int usedSlots) {
        if (ingredientIndex == candidates.length) return true;
        if (failed[usedSlots]) return false;

        int available = candidates[ingredientIndex] & ~usedSlots;
        while (available != 0) {
            int slot = Integer.numberOfTrailingZeros(available);
            int slotBit = 1 << slot;
            slots[ingredientIndex] = slot;
            if (assign(candidates, slots, failed, ingredientIndex + 1, usedSlots | slotBit)) return true;
            available &= ~slotBit;
        }
        failed[usedSlots] = true;
        return false;
    }
}
