package io.github.lounode.ae2cs.integration.emi;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.AggregatorRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.ResonatingAggregatorFactoryRecipe;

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

import java.util.Arrays;
import java.util.List;

public class ResonatingAggregatorFactoryRecipeCategory extends BasicEmiRecipe {

    public static final EmiRecipeCategory RECIPE_TYPE = new EmiRecipeCategory(AE2CrystalScience.makeId("resonating_aggregator_factory"),
            EmiStack.of(AECSBlocks.RESONATING_AGGREGATOR_FACTORY_BLOCK)) {

        @Override
        public Component getName() {
            return Component.translatable("block.ae2cs.resonating_aggregator_factory");
        }
    };

    private static final ResourceLocation BG = AE2CrystalScience.makeId("textures/gui/resonating_aggregator_factory_menu.png");
    private static final int W = 162;
    private static final int H = 62;
    private static final int ANIM_DURATION_MS = 3_000;

    private final int itemInputCount;
    private final int energyCost;
    private final EmiIngredient fluidInput;
    private final EmiStack fluidOutput;
    private final boolean factoryRecipe;
    private final AdvancedProgressBar energyRateBar;
    private final AdvancedProgressBar workingProgressBar;
    private long animStartMs = -1L;

    public ResonatingAggregatorFactoryRecipeCategory(RecipeHolder<ResonatingAggregatorFactoryRecipe> holder) {
        this(holder.id(), holder.value(), true);
    }

    public static ResonatingAggregatorFactoryRecipeCategory forSharedRecipe(RecipeHolder<CrystalAggregatorRecipe> holder) {
        var id = holder.id().withPrefix("/resonating_aggregator_factory/shared/");
        return new ResonatingAggregatorFactoryRecipeCategory(id, holder.value(), false);
    }

    private ResonatingAggregatorFactoryRecipeCategory(ResourceLocation id, AggregatorRecipe recipe, boolean factoryRecipe) {
        super(RECIPE_TYPE, id, W, H);
        this.factoryRecipe = factoryRecipe;
        for (var input : recipe.required()) {
            inputs.add(EmiIngredient.of(input.ingredient(), input.count()));
        }
        itemInputCount = inputs.size();
        outputs.add(EmiStack.of(recipe.result().copy()));
        energyCost = recipe.energyCost();

        fluidInput = recipe.fluidInput() == null ? EmiStack.EMPTY : EmiIngredient.of(Arrays.stream(recipe.fluidInput().getFluids())
                .map(fluid -> EmiStack.of(fluid.getFluid(), fluid.getAmount())).toList());
        var output = recipe.fluidOutput();
        fluidOutput = output.isEmpty() ? EmiStack.EMPTY : EmiStack.of(output.getFluid(), output.getAmount());
        if (!fluidInput.isEmpty()) inputs.add(fluidInput);
        if (!fluidOutput.isEmpty()) outputs.add(fluidOutput);

        IProgressProvider animation = new IProgressProvider() {

            @Override
            public int getCurrentProgress() {
                return getAnimMsInCycle();
            }

            @Override
            public int getMaxProgress() {
                return ANIM_DURATION_MS;
            }
        };
        energyRateBar = new AdvancedProgressBar(animation, AECSBlitter.energyBarBase, AECSBlitter.energyBarOverlay,
                AdvancedProgressBar.FillMode.BOTTOM_TO_TOP);
        energyRateBar.setX(132);
        energyRateBar.setY(22);
        workingProgressBar = new AdvancedProgressBar(animation,
                AECSBlitter.resonatingAggregatorFactoryProgressBase,
                AECSBlitter.resonatingAggregatorFactoryProgress,
                AdvancedProgressBar.FillMode.LEFT_TO_RIGHT);
        workingProgressBar.setX(86);
        workingProgressBar.setY(16);
    }

    @Override
    public boolean supportsRecipeTree() {
        return factoryRecipe && super.supportsRecipeTree();
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        widgets.addTexture(BG, 0, 0, W, H, 7, 19, W, H, 256, 256);
        for (int i = 0; i < itemInputCount; i++) {
            widgets.addSlot(inputs.get(i), 26 + i % 3 * 18, 4 + i / 3 * 18).drawBack(false);
        }
        widgets.addSlot(outputs.getFirst(), 112, 4).recipeContext(this).drawBack(false);
        widgets.addDrawable(0, 0, 0, 0, energyRateBar::renderWidget);
        widgets.addDrawable(0, 0, 0, 0, workingProgressBar::renderWidget);
        widgets.addTooltipText(List.of(Component.translatable("ae2cs.integration.jei.recipe_category.energy_cost.tooltip", energyCost)),
                132, 22, 6, 18);
        if (!fluidInput.isEmpty()) {
            widgets.addTank(fluidInput, 1, 1, 18, 60, 16_000).drawBack(false);
            widgets.addTexture(AECSBlitter.STATES_TEXTURE, 1, 1, 18, 60, 0, 196, 18, 60, 256, 256);
        }
        if (!fluidOutput.isEmpty()) {
            widgets.addTank(fluidOutput, 143, 1, 18, 60, 16_000).recipeContext(this).drawBack(false);
            widgets.addTexture(AECSBlitter.STATES_TEXTURE, 143, 1, 18, 60, 0, 196, 18, 60, 256, 256);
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
