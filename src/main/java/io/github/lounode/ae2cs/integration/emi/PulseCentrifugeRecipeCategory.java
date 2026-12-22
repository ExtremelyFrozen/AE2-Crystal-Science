package io.github.lounode.ae2cs.integration.emi;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.recipe.pulse_centrifuge.PulseCentrifugeRecipe;

import appeng.menu.interfaces.IProgressProvider;

import net.minecraft.Util;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;

import java.util.List;

public class PulseCentrifugeRecipeCategory extends BasicEmiRecipe {

    public static final EmiRecipeCategory RECIPE_TYPE = new EmiRecipeCategory(
            AE2CrystalScience.makeId("pulse_centrifuge"), EmiStack.of(AECSBlocks.PULSE_CENTRIFUGE_BLOCK)) {

        @Override
        public Component getName() {
            return Component.translatable("ae2cs.integration.jei.recipe_category.pulse_centrifuge");
        }
    };

    private static final ResourceLocation MENU_TEXTURE = AE2CrystalScience.makeId("textures/gui/pulse_centrifuge_menu.png");
    private static final Rect2i ENERGY_TOOLTIP_AREA = new Rect2i(128, 21, 6, 18);
    private static final int ANIMATION_DURATION_MS = 3_000;
    private static final int FLUID_PER_OPERATION = 1_000;
    private static final int FLUID_DISPLAY_CAPACITY = 16_000;
    private static final int[][] OUTPUT_POSITIONS = { { 91, 13 }, { 109, 13 }, { 91, 31 }, { 109, 31 } };

    private final PulseCentrifugeRecipe recipe;
    private final EmiStack waterInput = EmiStack.of(Fluids.WATER, FLUID_PER_OPERATION);
    private final EmiStack fluidOutput;
    private final AdvancedProgressBar energyRateBar;
    private final AdvancedProgressBar workingProgressBar;
    private long animationStart = -1;

    public PulseCentrifugeRecipeCategory(RecipeHolder<PulseCentrifugeRecipe> holder) {
        super(RECIPE_TYPE, holder.id(), 162, 62);
        recipe = holder.value();
        inputs.add(EmiIngredient.of(recipe.input().ingredient(), recipe.input().count()));
        for (ItemStack result : recipe.results()) {
            outputs.add(EmiStack.of(result));
        }
        FluidStack recipeFluidOutput = recipe.fluidOutput();
        fluidOutput = recipeFluidOutput.isEmpty() ? EmiStack.EMPTY : EmiStack.of(recipeFluidOutput.getFluid(), recipeFluidOutput.getAmount());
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
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(MENU_TEXTURE, 0, 0, 162, 62, 7, 19, 162, 62, 256, 256);
        widgets.addTank(waterInput, 1, 1, 18, 60, FLUID_DISPLAY_CAPACITY).drawBack(false);
        widgets.addTexture(AECSBlitter.STATES_TEXTURE, 1, 1, 18, 60, 0, 196, 18, 60, 256, 256);
        widgets.addSlot(inputs.getFirst(), 39, 22).drawBack(false);
        for (int i = 0; i < outputs.size(); i++) {
            widgets.addSlot(outputs.get(i), OUTPUT_POSITIONS[i][0] - 1, OUTPUT_POSITIONS[i][1] - 1)
                    .recipeContext(this)
                    .drawBack(false);
        }
        if (!fluidOutput.isEmpty()) {
            widgets.addTank(fluidOutput, 143, 1, 18, 60, FLUID_DISPLAY_CAPACITY).recipeContext(this).drawBack(false);
            widgets.addTexture(AECSBlitter.STATES_TEXTURE, 143, 1, 18, 60, 0, 196, 18, 60, 256, 256);
        }
        widgets.addDrawable(0, 0, 0, 0, energyRateBar::renderWidget);
        widgets.addDrawable(0, 0, 0, 0, workingProgressBar::renderWidget);
        widgets.addTooltipText(List.of(Component.translatable(
                "ae2cs.integration.jei.recipe_category.energy_cost.tooltip", recipe.energyCost())),
                ENERGY_TOOLTIP_AREA.getX(), ENERGY_TOOLTIP_AREA.getY(),
                ENERGY_TOOLTIP_AREA.getWidth(), ENERGY_TOOLTIP_AREA.getHeight());
    }

    private int getAnimationProgress() {
        long now = Util.getMillis();
        if (animationStart < 0) animationStart = now;
        return (int) ((now - animationStart) % ANIMATION_DURATION_MS);
    }
}
