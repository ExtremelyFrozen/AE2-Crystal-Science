package io.github.lounode.ae2cs.integration.jei;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.api.ids.AECSConstants;
import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.item.CrystalSeedItem;

import appeng.menu.interfaces.IProgressProvider;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CrystalGrowthCategory implements IRecipeCategory<CrystalSeedItem> {

    public static RecipeType<CrystalSeedItem> RECIPE_TYPE = RecipeType.create(AECSConstants.MODID, "crystal_growth",
            CrystalSeedItem.class);

    private static final int ANIM_DURATION_MS = 3_000;

    private final IDrawableStatic background;
    private final IDrawable icon;
    private final AdvancedProgressBar energyRateBar;
    private long animStartMs = -1L;

    public CrystalGrowthCategory(IJeiHelpers jeiHelper) {
        var guiHelper = jeiHelper.getGuiHelper();
        this.background = guiHelper.drawableBuilder(
                AE2CrystalScience.makeId("textures/gui/recipe/crystal_growth.png"),
                0, 0, 162, 62)
                .setTextureSize(162, 62)
                .build();
        this.icon = guiHelper.createDrawableItemLike(AECSBlocks.CRYSTAL_GROWTH_CHAMBER_BLOCK);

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
        energyRateBar.setX(129);
        energyRateBar.setY(21);
    }

    @Override
    public @NotNull RecipeType<CrystalSeedItem> getRecipeType() {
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
    public void draw(@NotNull CrystalSeedItem recipe, @NotNull IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphics guiGraphics, double mouseX, double mouseY) {
        IRecipeCategory.super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY);
        background.draw(guiGraphics);
        energyRateBar.renderWidget(guiGraphics, (int) mouseX, (int) mouseY, 0.0f);
    }

    private int getAnimMsInCycle() {
        long now = Util.getMillis();
        if (animStartMs < 0L) {
            animStartMs = now;
        }
        long elapsed = now - animStartMs;
        return (int) (elapsed % ANIM_DURATION_MS);
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("ae2cs.integration.jei.recipe_category.crystal_growth");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull CrystalSeedItem seedItem, @NotNull IFocusGroup focuses) {
        int xIn = 39;
        int yIn = 22;
        builder.addInputSlot(xIn, yIn).addItemStack(seedItem.getDefaultInstance());

        int xOut = 107;
        int yOut = yIn;
        builder.addOutputSlot(xOut, yOut).addItemStack(seedItem.getGrowTo().getDefaultInstance());
    }
}
