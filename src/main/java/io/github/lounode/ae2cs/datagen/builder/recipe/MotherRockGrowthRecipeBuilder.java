package io.github.lounode.ae2cs.datagen.builder.recipe;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.common.recipe.mother_rock_growth.MotherRockGrowthRecipe;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class MotherRockGrowthRecipeBuilder {

    private final List<MotherRockGrowthRecipe.Budding> budding = new ArrayList<>();
    private final MotherRockGrowthRecipe.Stages stages;
    private @Nullable ResourceLocation dust;
    private @Nullable ResourceLocation crystal;
    private int priority = 0;

    private MotherRockGrowthRecipeBuilder(MotherRockGrowthRecipe.Stages stages) {
        this.stages = stages;
    }

    public static MotherRockGrowthRecipeBuilder family(ResourceLocation small, ResourceLocation medium,
                                                       ResourceLocation large, ResourceLocation cluster) {
        return new MotherRockGrowthRecipeBuilder(new MotherRockGrowthRecipe.Stages(small, medium, large, cluster));
    }

    public MotherRockGrowthRecipeBuilder budding(ResourceLocation block) {
        budding.add(new MotherRockGrowthRecipe.Budding(block, null));
        return this;
    }

    public MotherRockGrowthRecipeBuilder budding(ResourceLocation block, @Nullable ResourceLocation decayResult,
                                                 double decayChance) {
        MotherRockGrowthRecipe.Decay decay = decayResult == null || decayChance <= 0.0D ? null : new MotherRockGrowthRecipe.Decay(decayResult, decayChance);
        budding.add(new MotherRockGrowthRecipe.Budding(block, decay));
        return this;
    }

    public MotherRockGrowthRecipeBuilder products(@Nullable ResourceLocation dust, @Nullable ResourceLocation crystal) {
        this.dust = dust;
        this.crystal = crystal;
        return this;
    }

    public MotherRockGrowthRecipeBuilder priority(int priority) {
        this.priority = priority;
        return this;
    }

    public void save(RecipeOutput output, String name) {
        ResourceLocation id = AE2CrystalScience.makeId("mother_rock_growth/" + name);
        MotherRockGrowthRecipe recipe = new MotherRockGrowthRecipe(
                budding, stages, new MotherRockGrowthRecipe.Products(dust, crystal), priority);
        output.accept(id, recipe, null);
    }
}
