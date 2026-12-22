package io.github.lounode.ae2cs.integration.emi;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.AggregatorRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.ResonatingAggregatorFactoryRecipe;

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

    private final int itemInputCount;
    private final int energyCost;
    private final EmiIngredient fluidInput;
    private final EmiStack fluidOutput;
    private final boolean factoryRecipe;

    public ResonatingAggregatorFactoryRecipeCategory(RecipeHolder<ResonatingAggregatorFactoryRecipe> holder) {
        this(holder.id(), holder.value(), true);
    }

    public static ResonatingAggregatorFactoryRecipeCategory forSharedRecipe(RecipeHolder<CrystalAggregatorRecipe> holder) {
        var id = holder.id().withPrefix("/resonating_aggregator_factory/shared/");
        return new ResonatingAggregatorFactoryRecipeCategory(id, holder.value(), false);
    }

    private ResonatingAggregatorFactoryRecipeCategory(ResourceLocation id, AggregatorRecipe recipe, boolean factoryRecipe) {
        super(RECIPE_TYPE, id, 160, 60);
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
    }

    @Override
    public boolean supportsRecipeTree() {
        return factoryRecipe && super.supportsRecipeTree();
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        for (int i = 0; i < itemInputCount; i++) {
            widgets.addSlot(inputs.get(i), 23 + i % 3 * 18, 3 + i / 3 * 18);
        }
        widgets.addSlot(outputs.getFirst(), 111, 21).recipeContext(this);
        widgets.addFillingArrow(82, 22, 3_000);
        widgets.addTooltipText(List.of(Component.translatable("ae2cs.integration.jei.recipe_category.energy_cost.tooltip", energyCost)), 82, 22, 24, 17);
        if (!fluidInput.isEmpty()) widgets.addTank(fluidInput, 1, 1, 18, 58, 16_000);
        if (!fluidOutput.isEmpty()) widgets.addTank(fluidOutput, 141, 1, 18, 58, 16_000).recipeContext(this);
    }
}
