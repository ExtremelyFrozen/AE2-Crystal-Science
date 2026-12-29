package io.github.lounode.ae2cs.integration.jei;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.recipe.pulse_centrifuge.PulseCentrifugeRecipe;

import appeng.menu.interfaces.IProgressProvider;

import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluids;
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
import java.util.List;

public class PulseCentrifugeRecipeCategory implements IRecipeCategory<RecipeHolder<PulseCentrifugeRecipe>> {

    public static final IRecipeType<RecipeHolder<PulseCentrifugeRecipe>> RECIPE_TYPE = IRecipeHolderType.create(AE2CrystalScience.makeId("pulse_centrifuge"));

    private static final Rect2i ENERGY_TOOLTIP_AREA = new Rect2i(128, 21, 6, 18);
    private static final int ANIMATION_DURATION_MS = 3_000;
    private static final int FLUID_PER_OPERATION = 1_000;
    private static final int FLUID_DISPLAY_CAPACITY = 16_000;
    private static final int[][] OUTPUT_POSITIONS = { { 91, 13 }, { 109, 13 }, { 91, 31 }, { 109, 31 } };

    private final IDrawableStatic background;
    private final IDrawable icon;
    private final IDrawable fluidCellOverlay;
    private final AdvancedProgressBar energyRateBar;
    private final AdvancedProgressBar workingProgressBar;
    private long animationStart = -1;

    public PulseCentrifugeRecipeCategory(IJeiHelpers helpers) {
        var guiHelper = helpers.getGuiHelper();
        background = guiHelper.drawableBuilder(
                AE2CrystalScience.makeId("textures/gui/pulse_centrifuge_menu.png"),
                7, 19, 162, 62)
                .setTextureSize(256, 256)
                .build();
        icon = guiHelper.createDrawableItemLike(AECSBlocks.PULSE_CENTRIFUGE_BLOCK);
        fluidCellOverlay = guiHelper.drawableBuilder(AECSBlitter.STATES_TEXTURE, 0, 196, 18, 60)
                .setTextureSize(256, 256)
                .build();
        IProgressProvider animation = new IProgressProvider() {

            @Override
            public int getCurrentProgress() {
                return getAnimationProgress();
            }

            @Override
            public int getMaxProgress() {
                return ANIMATION_DURATION_MS;
            }
        };
        energyRateBar = new AdvancedProgressBar(animation, AECSBlitter.energyBarBase, AECSBlitter.energyBarOverlay,
                AdvancedProgressBar.FillMode.BOTTOM_TO_TOP);
        energyRateBar.setX(128);
        energyRateBar.setY(21);
        workingProgressBar = new AdvancedProgressBar(animation,
                AECSBlitter.pulseCentrifugeProgressBase, AECSBlitter.pulseCentrifugeProgress,
                AdvancedProgressBar.FillMode.LEFT_TO_RIGHT);
        workingProgressBar.setX(65);
        workingProgressBar.setY(19);
    }

    @Override
    public @NotNull IRecipeType<RecipeHolder<PulseCentrifugeRecipe>> getRecipeType() {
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
    public void draw(@NotNull RecipeHolder<PulseCentrifugeRecipe> recipe, @NotNull IRecipeSlotsView slots,
                     @NotNull GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        IRecipeCategory.super.draw(recipe, slots, graphics, mouseX, mouseY);
        background.draw(graphics);
        energyRateBar.extractWidgetRenderState(graphics, (int) mouseX, (int) mouseY, 0);
        workingProgressBar.extractWidgetRenderState(graphics, (int) mouseX, (int) mouseY, 0);
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("ae2cs.integration.jei.recipe_category.pulse_centrifuge");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void getTooltip(@NotNull ITooltipBuilder tooltip, @NotNull RecipeHolder<PulseCentrifugeRecipe> recipe,
                           @NotNull IRecipeSlotsView slots, double mouseX, double mouseY) {
        IRecipeCategory.super.getTooltip(tooltip, recipe, slots, mouseX, mouseY);
        if (ENERGY_TOOLTIP_AREA.contains((int) mouseX, (int) mouseY)) {
            tooltip.add(Component.translatable("ae2cs.integration.jei.recipe_category.energy_cost.tooltip",
                    recipe.value().energyCost()));
        }
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder,
                          @NotNull RecipeHolder<PulseCentrifugeRecipe> holder,
                          @NotNull IFocusGroup focuses) {
        PulseCentrifugeRecipe recipe = holder.value();
        builder.addInputSlot(2, 2).setFluidRenderer(FLUID_DISPLAY_CAPACITY, true, 16, 58)
                .setOverlay(fluidCellOverlay, -1, -1)
                .addFluidStack(Fluids.WATER, FLUID_PER_OPERATION);
        var sizedInput = recipe.input();
        builder.addInputSlot(39, 22).addItemStacks(sizedInput.ingredient().getValues().stream()
                .map(h -> new ItemStack(h.value(), sizedInput.count()))
                .toList());
        List<ItemStack> results = recipe.results();
        for (int i = 0; i < results.size(); i++) {
            builder.addOutputSlot(OUTPUT_POSITIONS[i][0], OUTPUT_POSITIONS[i][1])
                    .addItemStack(results.get(i));
        }
        FluidStack fluidOutput = recipe.fluidOutput();
        if (!fluidOutput.isEmpty()) {
            builder.addOutputSlot(144, 2).setFluidRenderer(FLUID_DISPLAY_CAPACITY, true, 16, 58)
                    .setOverlay(fluidCellOverlay, -1, -1)
                    .addFluidStack(fluidOutput.getFluid(), fluidOutput.getAmount());
        }
    }

    private int getAnimationProgress() {
        long now = Util.getMillis();
        if (animationStart < 0) animationStart = now;
        return (int) ((now - animationStart) % ANIMATION_DURATION_MS);
    }
}
