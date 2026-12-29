package io.github.lounode.ae2cs.integration.jei;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.recipe.crystal_pulverizer.CrystalPulverizerRecipe;

import appeng.menu.interfaces.IProgressProvider;

import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.fluids.FluidStack;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

import net.minecraft.world.item.ItemStack;
public class CrystalPulverizerRecipeCategory implements IRecipeCategory<RecipeHolder<CrystalPulverizerRecipe>> {

    public static IRecipeType<RecipeHolder<CrystalPulverizerRecipe>> RECIPE_TYPE = IRecipeHolderType.create(AE2CrystalScience.makeId("crystal_pulverizer"));

    private static final Rect2i energyTooltipArea = new Rect2i(128, 21, 6, 18);

    private final IDrawableStatic background;
    private final IDrawable icon;
    private final IDrawable fluidCellOverlay;

    private final AdvancedProgressBar energyRateBar;
    private final AdvancedProgressBar workingProgressBar;

    private static final int ANIM_DURATION_MS = 3_000;
    private long animStartMs = -1L;

    public CrystalPulverizerRecipeCategory(IJeiHelpers jeiHelper) {
        var guiHelper = jeiHelper.getGuiHelper();
        this.background = guiHelper.drawableBuilder(
                AE2CrystalScience.makeId("textures/gui/crystal_pulverizer_menu.png"),
                7, 19, 162, 62)
                .setTextureSize(256, 256)
                .build();
        this.icon = guiHelper.createDrawableItemLike(AECSBlocks.CRYSTAL_PULVERIZER_BLOCK);
        this.fluidCellOverlay = guiHelper.drawableBuilder(AECSBlitter.STATES_TEXTURE, 0, 196, 18, 60)
                .setTextureSize(256, 256)
                .build();

        energyRateBar = new AdvancedProgressBar(new IProgressProvider() {

            @Override
            public int getCurrentProgress() {
                return getAnimMsInCycle();
            }

            @Override
            public int getMaxProgress() {
                return ANIM_DURATION_MS;
            }
        }, AECSBlitter.energyBarBase, AECSBlitter.energyBarOverlay, AdvancedProgressBar.FillMode.BOTTOM_TO_TOP);
        energyRateBar.setX(128);
        energyRateBar.setY(21);

        workingProgressBar = new AdvancedProgressBar(new IProgressProvider() {

            @Override
            public int getCurrentProgress() {
                return getAnimMsInCycle();
            }

            @Override
            public int getMaxProgress() {
                return ANIM_DURATION_MS;
            }
        }, AECSBlitter.crystalPulverizerProgressBase, AECSBlitter.crystalPulverizerProgress,
                AdvancedProgressBar.FillMode.LEFT_TO_RIGHT);
        workingProgressBar.setX(64);
        workingProgressBar.setY(22);
    }

    @Override
    public @NotNull IRecipeType<RecipeHolder<CrystalPulverizerRecipe>> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public int getWidth() {
        return background.getWidth();
    }

    @Override
    public int getHeight() {
        return background.getHeight();
    }

    @Override
    public void draw(@NotNull RecipeHolder<CrystalPulverizerRecipe> recipe, @NotNull IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        IRecipeCategory.super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY);
        background.draw(guiGraphics);
        energyRateBar.extractWidgetRenderState(guiGraphics, (int) mouseX, (int) mouseY, 0.0f);
        workingProgressBar.extractWidgetRenderState(guiGraphics, (int) mouseX, (int) mouseY, 0.0f);
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("ae2cs.integration.jei.recipe_category.crystal_pulverizer");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void getTooltip(@NotNull ITooltipBuilder tooltip, @NotNull RecipeHolder<CrystalPulverizerRecipe> recipe,
                           @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        IRecipeCategory.super.getTooltip(tooltip, recipe, recipeSlotsView, mouseX, mouseY);
        if (energyTooltipArea.contains((int) mouseX, (int) mouseY)) {
            tooltip.add(Component.translatable("ae2cs.integration.jei.recipe_category.energy_cost.tooltip", recipe.value().energyCost()));
        }
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull RecipeHolder<CrystalPulverizerRecipe> recipe, @NotNull IFocusGroup focuses) {
        int xIn = 39;
        int yIn = 22;
        var sizedInput = recipe.value().input();
        builder.addInputSlot(xIn, yIn).addItemStacks(sizedInput.ingredient().getValues().stream()
                .map(holder -> new ItemStack(holder.value(), sizedInput.count()))
                .toList());
        if (recipe.value().fluidInput() != null) {
            var fluidInput = recipe.value().fluidInput();
            var fluids = fluidInput.ingredient().fluids();
            if (!fluids.isEmpty()) {
                builder.addInputSlot(2, 2).setFluidRenderer(16_000, true, 16, 58)
                        .setOverlay(fluidCellOverlay, -1, -1)
                        .addFluidStack(fluids.get(0).value(), fluidInput.amount());
            }
        }

        int xOut = 91;
        int yOut = 13;
        for (int i = 0; i < 4; i++) {
            var outputSlot = builder.addOutputSlot(xOut + (i % 2) * 18, yOut + (i / 2) * 18);
            if (i == 0) {
                outputSlot.addItemStack(recipe.value().result().copy());
            }
        }
        FluidStack fluidOutput = recipe.value().fluidOutput();
        if (!fluidOutput.isEmpty()) {
            builder.addOutputSlot(144, 2).setFluidRenderer(16_000, true, 16, 58)
                    .setOverlay(fluidCellOverlay, -1, -1)
                    .addFluidStack(fluidOutput.getFluid(), fluidOutput.getAmount());
        }
    }

    private int getAnimMsInCycle() {
        long now = Util.getMillis();
        if (animStartMs < 0L) {
            animStartMs = now;
        }
        long elapsed = now - animStartMs;
        return (int) (elapsed % ANIM_DURATION_MS);
    }
}
