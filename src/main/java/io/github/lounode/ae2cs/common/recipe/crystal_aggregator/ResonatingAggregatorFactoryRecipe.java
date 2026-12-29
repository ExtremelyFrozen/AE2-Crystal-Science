package io.github.lounode.ae2cs.common.recipe.crystal_aggregator;

import org.jetbrains.annotations.NotNull;

import io.github.lounode.ae2cs.common.init.AECSRecipeSerializers;
import io.github.lounode.ae2cs.common.init.AECSRecipeTypes;

import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public record ResonatingAggregatorFactoryRecipe(List<SizedIngredient> required, ItemStack result,
                                                @Nullable SizedFluidIngredient fluidInput, FluidStack fluidOutput,
                                                int energyCost)
        implements Recipe<RecipeInput>, AggregatorRecipe {

    public static final int MAX_INPUTS = 9;

    public ResonatingAggregatorFactoryRecipe {
        required = List.copyOf(required);
        if (required.isEmpty() || required.size() > MAX_INPUTS || required.stream().anyMatch(input -> input.count() <= 0)) {
            throw new IllegalArgumentException("Resonating aggregator factory recipes require 1 to 9 nonempty item ingredients");
        }
        result = result.copy();
        fluidOutput = fluidOutput.copy();
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return findAssignment(Math.min(input.size(), MAX_INPUTS), input::getItem) != null;
    }

    @Override
    public ItemStack assemble(RecipeInput input) {
        return result.copy();
    }

    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    public NonNullList<Ingredient> getIngredients() {
        var ingredients = NonNullList.<Ingredient>create();
        for (var input : required) ingredients.add(input.ingredient());
        return ingredients;
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= required.size();
    }

    @Override
    public RecipeType<ResonatingAggregatorFactoryRecipe> getType() {
        return AECSRecipeTypes.RESONATING_AGGREGATOR_FACTORY.get();
    }

    @Override
    public RecipeSerializer<ResonatingAggregatorFactoryRecipe> getSerializer() {
        return AECSRecipeSerializers.RESONATING_AGGREGATOR_FACTORY.get();
    }
    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public @NotNull PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}