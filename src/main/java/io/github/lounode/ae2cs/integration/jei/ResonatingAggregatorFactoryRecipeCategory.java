package io.github.lounode.ae2cs.integration.jei;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.ResonatingAggregatorFactoryRecipe;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import java.util.Arrays;

public class ResonatingAggregatorFactoryRecipeCategory implements IRecipeCategory<RecipeHolder<ResonatingAggregatorFactoryRecipe>> {

    public static final RecipeType<RecipeHolder<ResonatingAggregatorFactoryRecipe>> RECIPE_TYPE = RecipeType
            .createRecipeHolderType(AE2CrystalScience.makeId("resonating_aggregator_factory"));

    private final IDrawable icon;
    private final IDrawable slot;
    private final IDrawable arrow;

    public ResonatingAggregatorFactoryRecipeCategory(IJeiHelpers helpers) {
        var gui = helpers.getGuiHelper();
        icon = gui.createDrawableItemLike(AECSBlocks.RESONATING_AGGREGATOR_FACTORY_BLOCK);
        slot = gui.getSlotDrawable();
        arrow = gui.createAnimatedRecipeArrow(60);
    }

    @Override
    public RecipeType<RecipeHolder<ResonatingAggregatorFactoryRecipe>> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.ae2cs.resonating_aggregator_factory");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return 160;
    }

    @Override
    public int getHeight() {
        return 60;
    }

    @Override
    public void draw(RecipeHolder<ResonatingAggregatorFactoryRecipe> recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        arrow.draw(graphics, 82, 22);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<ResonatingAggregatorFactoryRecipe> recipe, IRecipeSlotsView slots, double mouseX, double mouseY) {
        if (mouseX >= 82 && mouseX < 106 && mouseY >= 22 && mouseY < 39) {
            tooltip.add(Component.translatable("ae2cs.integration.jei.recipe_category.energy_cost.tooltip", recipe.value().energyCost()));
        }
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ResonatingAggregatorFactoryRecipe> holder, IFocusGroup focuses) {
        var recipe = holder.value();
        for (int i = 0; i < recipe.required().size(); i++) {
            builder.addInputSlot(24 + i % 3 * 18, 4 + i / 3 * 18)
                    .setBackground(slot, -1, -1)
                    .addItemStacks(Arrays.asList(recipe.required().get(i).getItems()));
        }
        builder.addOutputSlot(112, 22).setBackground(slot, -1, -1).addItemStack(recipe.result().copy());

        if (recipe.fluidInput() != null) {
            var input = builder.addInputSlot(1, 1).setFluidRenderer(16_000, true, 18, 58);
            for (var fluid : recipe.fluidInput().getFluids()) {
                input.addFluidStack(fluid.getFluid(), fluid.getAmount());
            }
        }
        var fluidOutput = recipe.fluidOutput();
        if (!fluidOutput.isEmpty()) {
            builder.addOutputSlot(141, 1).setFluidRenderer(16_000, true, 18, 58)
                    .addFluidStack(fluidOutput.getFluid(), fluidOutput.getAmount());
        }
    }
}
