package io.github.lounode.ae2cs.integration.emi;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.recipe.crystal_growth.CrystalGrowthRecipe;

import appeng.menu.interfaces.IProgressProvider;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;

import java.util.ArrayList;
import java.util.List;

public class CrystalGrowthCategory extends BasicEmiRecipe {

    public static final EmiRecipeCategory RECIPE_TYPE = new EmiRecipeCategory(AE2CrystalScience.makeId("crystal_growth"),
            EmiStack.of(AECSBlocks.CRYSTAL_GROWTH_CHAMBER_BLOCK)) {

        @Override
        public Component getName() {
            return Component.translatable("ae2cs.integration.jei.recipe_category.crystal_growth");
        }
    };

    public static final ResourceLocation BG = AE2CrystalScience.makeId("textures/gui/recipe/crystal_growth.png");
    private static final int W = 162;
    private static final int H = 62;
    private static final int ANIM_DURATION_MS = 3_000;

    private final CrystalGrowthRecipe recipe;
    private final AdvancedProgressBar energyRateBar;
    private long animStartMs = -1L;

    public CrystalGrowthCategory(RecipeHolder<CrystalGrowthRecipe> holder) {
        super(RECIPE_TYPE, holder.id(), W, H);
        this.recipe = holder.value();

        this.inputs.add(EmiIngredient.of(recipe.ingredient(), 1));
        this.outputs.add(EmiStack.of(recipe.result()));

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
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(BG, 0, 0, W, H, 0, 0, W, H, W, H);

        int xIn = 38;
        int yIn = 21;
        widgets.addSlot(this.inputs.getFirst(), xIn, yIn).drawBack(false);

        int xOut = 106;
        int yOut = yIn;
        widgets.addSlot(this.outputs.getFirst(), xOut, yOut).recipeContext(this).drawBack(false);
        widgets.addDrawable(0, 0, 0, 0, energyRateBar::renderWidget);

        List<Component> tooltips = new ArrayList<>();
        tooltips.add(Component.translatable("ae2cs.integration.jei.crystal_growth.ticks", recipe.ticks()));
        for (CrystalGrowthRecipe.Stage stage : recipe.stages()) {
            tooltips.add(Component.translatable("ae2cs.integration.jei.crystal_growth.stage", stage.percent(),
                    stage.item().getHoverName()));
        }
        widgets.addTooltipText(tooltips, xOut, yOut, 18, 18);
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
