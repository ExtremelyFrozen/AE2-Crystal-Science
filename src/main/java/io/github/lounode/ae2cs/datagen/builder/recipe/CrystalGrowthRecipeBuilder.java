package io.github.lounode.ae2cs.datagen.builder.recipe;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.common.recipe.crystal_growth.CrystalGrowthRecipe;

import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CrystalGrowthRecipeBuilder implements RecipeBuilder {

    private final List<CrystalGrowthRecipe.Stage> stages = new ArrayList<>();
    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();
    private final ItemStack result;
    private @Nullable Ingredient ingredient;
    private int ticks = CrystalGrowthRecipe.DEFAULT_TICKS;
    private int priority = 0;

    private CrystalGrowthRecipeBuilder(ItemStack result) {
        this.result = result.copy();
    }

    public static CrystalGrowthRecipeBuilder growing(ItemLike input, ItemLike result) {
        return new CrystalGrowthRecipeBuilder(new ItemStack(result)).require(input);
    }

    public static CrystalGrowthRecipeBuilder growing(Ingredient input, ItemStack result) {
        return new CrystalGrowthRecipeBuilder(result).require(input);
    }

    public CrystalGrowthRecipeBuilder require(ItemLike input) {
        return require(Ingredient.of(input));
    }

    public CrystalGrowthRecipeBuilder require(TagKey<Item> input) {
        return require(ingredient(input));
    }

    public CrystalGrowthRecipeBuilder require(Ingredient input) {
        if (input != null) {
            ingredient = input;
        }
        return this;
    }

    public CrystalGrowthRecipeBuilder ticks(int ticks) {
        this.ticks = ticks;
        return this;
    }

    public CrystalGrowthRecipeBuilder priority(int priority) {
        this.priority = priority;
        return this;
    }

    public CrystalGrowthRecipeBuilder stage(int percent, ItemLike item) {
        return stage(percent, new ItemStack(item));
    }

    public CrystalGrowthRecipeBuilder stage(int percent, ItemStack item) {
        stages.add(new CrystalGrowthRecipe.Stage(percent, item));
        return this;
    }

    @Override
    public @NotNull CrystalGrowthRecipeBuilder unlockedBy(@NotNull String name, @NotNull Criterion<?> criterion) {
        criteria.put(name, criterion);
        return this;
    }

    @Override
    public @NotNull CrystalGrowthRecipeBuilder group(@Nullable String group) {
        return this;
    }

    private static Ingredient ingredient(TagKey<Item> tag) {
        return Ingredient.of(net.minecraft.core.HolderSet.emptyNamed(BuiltInRegistries.ITEM, tag));
    }

    public @NotNull Item getResult() {
        return result.getItem();
    }

    @Override
    public @NotNull ResourceKey<Recipe<?>> defaultId() {
        return ResourceKey.create(Registries.RECIPE, AE2CrystalScience.makeId("crystal_growth/" + BuiltInRegistries.ITEM.getKey(getResult()).getPath()));
    }

    @Override
    public void save(@NotNull RecipeOutput output, @NotNull ResourceKey<Recipe<?>> id) {
        Identifier recipeId = id.identifier();
        if (ingredient == null) {
            throw new IllegalStateException("CrystalGrowthRecipe requires one input: " + id);
        }
        var advancement = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(AdvancementRequirements.Strategy.OR);
        if (criteria.isEmpty()) {
            Item unlockItem = ingredient.items().map(holder -> holder.value()).findFirst().orElse(getResult());
            advancement.addCriterion("has_input", InventoryChangeTrigger.TriggerInstance.hasItems(unlockItem));
        } else {
            criteria.forEach(advancement::addCriterion);
        }

        CrystalGrowthRecipe recipe = new CrystalGrowthRecipe(ingredient, result, ticks, stages, priority);
        output.accept(id, recipe, advancement.build(recipeId.withPrefix("recipes/")));
    }

    @Override
    public void save(@NotNull RecipeOutput output, @NotNull String id) {
        save(output, ResourceKey.create(Registries.RECIPE, AE2CrystalScience.parseOrMakeId(id)));
    }

    @Override
    public void save(@NotNull RecipeOutput output) {
        save(output, ResourceKey.create(Registries.RECIPE, AE2CrystalScience.makeId("crystal_growth/" + BuiltInRegistries.ITEM.getKey(getResult()).getPath())));
    }
}
