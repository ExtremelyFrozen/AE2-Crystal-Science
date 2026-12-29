package io.github.lounode.ae2cs.common.recipe.crystal_infuser;

import io.github.lounode.ae2cs.common.init.AECSRecipeSerializers;
import io.github.lounode.ae2cs.common.init.AECSRecipeTypes;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;

import org.jetbrains.annotations.NotNull;

import java.util.List;

/** A single-seed recipe that produces one to four infused outputs. */
public class CrystalInfuserRecipe implements Recipe<SingleRecipeInput> {

    private final SizedIngredient input;
    private final List<ItemStackTemplate> results;
    private final FluidStack fluidOutput;
    private final int energyCost;

    public CrystalInfuserRecipe(SizedIngredient input, List<ItemStackTemplate> results, int energyCost) {
        this(input, results, FluidStack.EMPTY, energyCost);
    }

    public CrystalInfuserRecipe(SizedIngredient input, List<ItemStackTemplate> results, FluidStack fluidOutput, int energyCost) {
        if (input == null || input.count() <= 0) {
            throw new IllegalArgumentException("Crystal infuser input cannot be empty");
        }
        if (results == null || results.isEmpty() || results.size() > 4 || results.stream().anyMatch(result -> result == null || result.count() <= 0)) {
            throw new IllegalArgumentException("Crystal infuser recipes require 1-4 non-empty results");
        }
        if (energyCost <= 0) {
            throw new IllegalArgumentException("Energy cost must be positive");
        }
        this.input = input;
        this.results = List.copyOf(results);
        this.fluidOutput = fluidOutput == null ? FluidStack.EMPTY : fluidOutput.copy();
        this.energyCost = energyCost;
    }

    public SizedIngredient input() {
        return input;
    }

    public List<ItemStack> results() {
        return results.stream().map(ItemStackTemplate::create).toList();
    }

    public List<ItemStackTemplate> resultTemplates() {
        return results;
    }

    public FluidStack fluidOutput() {
        return fluidOutput.copy();
    }

    public int energyCost() {
        return energyCost;
    }

    @Override
    public boolean matches(@NotNull SingleRecipeInput input, @NotNull Level level) {
        return this.input.test(input.item());
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull SingleRecipeInput input) {
        return results.getFirst().create();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return results.getFirst().create();
    }

    @Override
    public @NotNull RecipeSerializer<CrystalInfuserRecipe> getSerializer() {
        return AECSRecipeSerializers.CRYSTAL_INFUSER.get();
    }

    @Override
    public @NotNull RecipeType<CrystalInfuserRecipe> getType() {
        return AECSRecipeTypes.CRYSTAL_INFUSER.get();
    }
    @Override
    public boolean isSpecial() {
        return true;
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