package io.github.lounode.ae2cs.integration.jei;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.recipe.crystal_growth.CrystalGrowthRecipe;

import appeng.menu.interfaces.IProgressProvider;

import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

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
public class CrystalGrowthCategory implements IRecipeCategory<RecipeHolder<CrystalGrowthRecipe>> {

    public static final IRecipeType<RecipeHolder<CrystalGrowthRecipe>> RECIPE_TYPE = IRecipeHolderType.create(
            AE2CrystalScience.makeId("crystal_growth"));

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
    public @NotNull IRecipeType<RecipeHolder<CrystalGrowthRecipe>> getRecipeType() {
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
    public void draw(@NotNull RecipeHolder<CrystalGrowthRecipe> recipe, @NotNull IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        IRecipeCategory.super.draw(recipe, recipeSlotsView, guiGraphics, mouseX, mouseY);
        background.draw(guiGraphics);
        energyRateBar.extractWidgetRenderState(guiGraphics, (int) mouseX, (int) mouseY, 0.0f);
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
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull RecipeHolder<CrystalGrowthRecipe> holder,
                          @NotNull IFocusGroup focuses) {
        CrystalGrowthRecipe recipe = holder.value();
        int xIn = 39;
        int yIn = 22;
        builder.addInputSlot(xIn, yIn).addItemStacks(recipe.ingredient().items().map(h -> new ItemStack(h.value())).toList());

        int xOut = 107;
        int yOut = yIn;
        builder.addOutputSlot(xOut, yOut).addItemStack(recipe.result());
    }

    @Override
    public void getTooltip(@NotNull ITooltipBuilder tooltip, @NotNull RecipeHolder<CrystalGrowthRecipe> holder,
                           @NotNull IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX < 107 || mouseX >= 125 || mouseY < 22 || mouseY >= 40) {
            return;
        }
        CrystalGrowthRecipe recipe = holder.value();
        tooltip.add(Component.translatable("ae2cs.integration.jei.crystal_growth.ticks", recipe.ticks()));
        for (CrystalGrowthRecipe.Stage stage : recipe.stages()) {
            tooltip.add(Component.translatable("ae2cs.integration.jei.crystal_growth.stage", stage.percent(),
                    stage.item().getHoverName()));
        }
    }
}
