package io.github.lounode.ae2cs.common.recipe.crystal_growth;

import io.github.lounode.ae2cs.common.init.AECSRecipeSerializers;
import io.github.lounode.ae2cs.common.init.AECSRecipeTypes;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CrystalGrowthRecipe implements Recipe<SingleRecipeInput> {

    public static final int DEFAULT_TICKS = 600;

    public static final class Stage {

        private final int percent;
        private final ItemStackTemplate item;

        public Stage(int percent, ItemStack item) {
            this(percent, item == null || item.isEmpty() ? null : ItemStackTemplate.fromNonEmptyStack(item));
        }

        public Stage(int percent, ItemStackTemplate item) {
            if (percent < 1 || percent > 99) {
                throw new IllegalArgumentException("Crystal growth stage percent must be between 1 and 99");
            }
            if (item == null || item.count() != 1) {
                throw new IllegalArgumentException("Crystal growth stage item must be a single non-empty item");
            }
            this.percent = percent;
            this.item = item;
        }

        public int percent() {
            return percent;
        }

        public ItemStack item() {
            return item.create();
        }

        public ItemStackTemplate itemTemplate() {
            return item;
        }
    }

    private final Ingredient ingredient;
    private final ItemStackTemplate result;
    private final int ticks;
    private final List<Stage> stages;
    private final int priority;

    public CrystalGrowthRecipe(Ingredient ingredient, ItemStack result, int ticks, List<Stage> stages, int priority) {
        this(ingredient, result == null || result.isEmpty() ? null : ItemStackTemplate.fromNonEmptyStack(result), ticks, stages, priority);
    }

    public CrystalGrowthRecipe(Ingredient ingredient, ItemStackTemplate result, int ticks, List<Stage> stages, int priority) {
        if (ingredient == null) {
            throw new IllegalArgumentException("Crystal growth ingredient cannot be empty");
        }
        if (result == null || result.count() <= 0) {
            throw new IllegalArgumentException("Crystal growth result must be a non-empty item");
        }
        if (ticks <= 0) {
            throw new IllegalArgumentException("Crystal growth ticks must be positive");
        }
        List<Stage> stageList = stages == null ? List.of() : List.copyOf(stages);
        int previousPercent = 0;
        for (Stage stage : stageList) {
            if (stage.percent() <= previousPercent) {
                throw new IllegalArgumentException("Crystal growth stages must be ordered by strictly increasing percent");
            }
            previousPercent = stage.percent();
        }

        this.ingredient = ingredient;
        this.result = result;
        this.ticks = ticks;
        this.stages = stageList;
        this.priority = priority;
    }

    public Ingredient ingredient() {
        return ingredient;
    }

    public ItemStack result() {
        return result.create();
    }

    public ItemStackTemplate resultTemplate() {
        return result;
    }

    public int ticks() {
        return ticks;
    }

    public List<Stage> stages() {
        return stages;
    }

    public int priority() {
        return priority;
    }

    @Override
    public boolean matches(@NotNull SingleRecipeInput input, @NotNull Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull SingleRecipeInput input) {
        return result.create();
    }

    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 1;
    }

    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return result.create();
    }

    @Override
    public @NotNull RecipeSerializer<CrystalGrowthRecipe> getSerializer() {
        return AECSRecipeSerializers.CRYSTAL_GROWTH.get();
    }

    @Override
    public @NotNull RecipeType<CrystalGrowthRecipe> getType() {
        return AECSRecipeTypes.CRYSTAL_GROWTH.get();
    }
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public @NotNull PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}