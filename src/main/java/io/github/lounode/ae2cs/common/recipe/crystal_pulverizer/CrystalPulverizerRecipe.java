package io.github.lounode.ae2cs.common.recipe.crystal_pulverizer;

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
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import org.jetbrains.annotations.NotNull;

public class CrystalPulverizerRecipe implements Recipe<SingleRecipeInput> {

    private final SizedIngredient input;
    private final ItemStackTemplate result;
    private final SizedFluidIngredient fluidInput;
    private final FluidStack fluidOutput;
    private final int energyCost;

    public CrystalPulverizerRecipe(SizedIngredient input, ItemStackTemplate result, int energyCost) {
        this(input, result, null, FluidStack.EMPTY, energyCost);
    }

    public CrystalPulverizerRecipe(SizedIngredient input, ItemStackTemplate result, SizedFluidIngredient fluidInput,
                                   FluidStack fluidOutput, int energyCost) {
        if (input == null || input.count() <= 0) {
            throw new IllegalArgumentException("Input cannot be empty");
        }
        if (energyCost <= 0) {
            throw new IllegalArgumentException("Time must be positive");
        }

        this.input = input;
        this.result = result;
        this.fluidInput = fluidInput;
        this.fluidOutput = fluidOutput == null ? FluidStack.EMPTY : fluidOutput.copy();
        this.energyCost = energyCost;
    }

    public SizedIngredient input() {
        return input;
    }

    public ItemStack result() {
        return result.create();
    }

    public ItemStackTemplate resultTemplate() {
        return result;
    }

    public SizedFluidIngredient fluidInput() {
        return fluidInput;
    }

    public FluidStack fluidOutput() {
        return fluidOutput.copy();
    }

    public boolean matchesFluid(FluidStack fluid) {
        return fluidInput == null || fluidInput.test(fluid);
    }

    public int energyCost() {
        return energyCost;
    }

    @Override
    public boolean matches(@NotNull SingleRecipeInput singleRecipeInput, @NotNull Level level) {
        return input.test(singleRecipeInput.item());
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull SingleRecipeInput singleRecipeInput) {
        return result.create();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider provider) {
        return result.create();
    }

    @Override
    public @NotNull RecipeSerializer<CrystalPulverizerRecipe> getSerializer() {
        return AECSRecipeSerializers.CRYSTAL_PULVERIZER.get();
    }

    @Override
    public @NotNull RecipeType<CrystalPulverizerRecipe> getType() {
        return AECSRecipeTypes.CRYSTAL_PULVERIZER.get();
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