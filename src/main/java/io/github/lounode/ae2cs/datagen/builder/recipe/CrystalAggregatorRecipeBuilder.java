package io.github.lounode.ae2cs.datagen.builder.recipe;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.ResonatingAggregatorFactoryRecipe;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class CrystalAggregatorRecipeBuilder implements RecipeBuilder {

    private static final int AGGREGATOR_MAX_INPUTS = 3;
    private static final SizedIngredient EMPTY = new SizedIngredient(Ingredient.EMPTY, 1);

    private final ItemStack result;
    private final int energyCost;
    private final boolean factoryRecipe;
    private final List<SizedIngredient> inputs = new ArrayList<>(3);
    private @Nullable SizedFluidIngredient fluidInput;
    private FluidStack fluidOutput = FluidStack.EMPTY;

    private final Map<String, Criterion<?>> criteria = new LinkedHashMap<>();

    // 用来自动写配方成就，在没有手写unlockBy条件时，会自动启用
    private final List<ItemPredicate.Builder> autoUnlockPredicates = new ArrayList<>(3);

    private CrystalAggregatorRecipeBuilder(ItemStack result, int energyCost, boolean factoryRecipe) {
        this.result = result;
        this.energyCost = energyCost;
        this.factoryRecipe = factoryRecipe;
    }

    public static CrystalAggregatorRecipeBuilder aggregating(ItemStack result, int energyCost) {
        return new CrystalAggregatorRecipeBuilder(result, energyCost, false);
    }

    public static CrystalAggregatorRecipeBuilder aggregating(ItemLike result, int count, int energyCost) {
        return aggregating(new ItemStack(result, count), energyCost);
    }

    public static CrystalAggregatorRecipeBuilder factoryAggregating(ItemStack result, int energyCost) {
        return new CrystalAggregatorRecipeBuilder(result, energyCost, true);
    }

    /**
     * 添加一个带数量的物品输入。
     */
    public CrystalAggregatorRecipeBuilder require(Ingredient ing, int count) {
        // 空/无效：不添加，不占位
        if (ing == null || ing.isEmpty() || count <= 0) {
            return this;
        }

        int maxInputs = factoryRecipe ? ResonatingAggregatorFactoryRecipe.MAX_INPUTS : AGGREGATOR_MAX_INPUTS;
        if (inputs.size() >= maxInputs) {
            throw new IllegalStateException("Aggregation recipe supports at most " + maxInputs + " item inputs");
        }

        inputs.add(new SizedIngredient(ing, count));
        tryAddAutoUnlockFromIngredient(ing);
        return this;
    }

    // 方便方法：item / tag
    public CrystalAggregatorRecipeBuilder require(ItemLike item, int count) {
        require(Ingredient.of(item), count);
        return this;
    }

    public CrystalAggregatorRecipeBuilder require(TagKey<Item> tag, int count) {
        require(Ingredient.of(tag), count);
        return this;
    }

    public CrystalAggregatorRecipeBuilder require(SizedFluidIngredient ingredient) {
        if (ingredient == null || ingredient.amount() <= 0) {
            throw new IllegalArgumentException("Fluid input must be non-empty");
        }
        this.fluidInput = ingredient;
        return this;
    }

    public CrystalAggregatorRecipeBuilder output(FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            throw new IllegalArgumentException("Fluid output must be non-empty");
        }
        this.fluidOutput = stack.copy();
        return this;
    }

    @Override
    public @NotNull CrystalAggregatorRecipeBuilder unlockedBy(@NotNull String name, @NotNull Criterion<?> criterion) {
        this.criteria.put(name, criterion);
        return this;
    }

    @Override
    public @NotNull CrystalAggregatorRecipeBuilder group(@Nullable String group) {
        // 这个 group 用于配方书分组。对这里没用，保留接口但不写入
        return this;
    }

    @Override
    public @NotNull Item getResult() {
        return result.getItem();
    }

    @Override
    public void save(RecipeOutput output, @NotNull ResourceLocation id) {
        Advancement.Builder adv = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(AdvancementRequirements.Strategy.OR);

        // 如果手写了 unlockedBy，就按手写的来
        if (!this.criteria.isEmpty()) {
            this.criteria.forEach(adv::addCriterion);
        } else {
            // 否则自动生成：拥有任意一个输入即可解锁
            // 如果输入也推不出来，用结果物品兜底，避免 advancement 只有 has_the_recipe 导致循环解锁
            int idx = 0;
            Set<String> usedNames = new HashSet<>();

            for (ItemPredicate.Builder p : this.autoUnlockPredicates) {
                String name = uniqueCriterionName("has_input_" + idx++, usedNames);
                adv.addCriterion(name, InventoryChangeTrigger.TriggerInstance.hasItems(p));
            }

            if (this.autoUnlockPredicates.isEmpty()) {
                adv.addCriterion("has_result",
                        InventoryChangeTrigger.TriggerInstance.hasItems(this.result.getItem()));
            }
        }

        output.accept(id, createRecipe(), adv.build(id.withPrefix("recipes/")));
    }

    private Recipe<?> createRecipe() {
        if (factoryRecipe) {
            return new ResonatingAggregatorFactoryRecipe(inputs, result, fluidInput, fluidOutput, energyCost);
        }

        // 普通聚合配方缺少的输入槽用 EMPTY 填充。
        SizedIngredient a = inputs.size() > 0 ? inputs.get(0) : EMPTY;
        SizedIngredient b = inputs.size() > 1 ? inputs.get(1) : EMPTY;
        SizedIngredient c = inputs.size() > 2 ? inputs.get(2) : EMPTY;

        return new CrystalAggregatorRecipe(a, b, c, result, fluidInput, fluidOutput, energyCost);
    }

    @Override
    public void save(@NotNull RecipeOutput recipeOutput, @NotNull String id) {
        save(recipeOutput, AE2CrystalScience.parseOrMakeId(id));
    }

    @Override
    public void save(@NotNull RecipeOutput recipeOutput) {
        String folder = factoryRecipe ? "resonating_aggregator_factory/" : "aggregator/";
        ResourceLocation path = AE2CrystalScience.makeId(folder + RecipeBuilder.getDefaultRecipeId(getResult()).getPath());
        save(recipeOutput, path);
    }

    // 用于自动生成成就解锁条件
    private void addAutoUnlockPredicateForItem(Item item) {
        MinMaxBounds.Ints countBound = MinMaxBounds.Ints.atLeast(1);

        autoUnlockPredicates.add(
                ItemPredicate.Builder.item()
                        .of(item)
                        .withCount(countBound));
    }

    /**
     * 对 require(Ingredient, count) 做一个尽力推导的自动解锁：Ingredient 始终选用第一个物品作为其解锁条件
     */
    private void tryAddAutoUnlockFromIngredient(Ingredient ing) {
        ItemStack[] stacks = ing.getItems();
        if (stacks.length == 0) return;

        // 去空
        List<Item> items = Arrays.stream(stacks)
                .filter(s -> s != null && !s.isEmpty())
                .map(ItemStack::getItem)
                .distinct()
                .toList();

        if (!items.isEmpty()) {
            addAutoUnlockPredicateForItem(items.getFirst());
        }
    }

    private static String uniqueCriterionName(String base, Set<String> used) {
        String name = base;
        int i = 1;
        while (!used.add(name)) {
            name = base + "_" + i++;
        }
        return name;
    }
}
