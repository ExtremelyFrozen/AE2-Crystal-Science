package io.github.lounode.ae2cs.common.recipe.mother_rock_growth;

import io.github.lounode.ae2cs.common.init.AECSRecipeSerializers;
import io.github.lounode.ae2cs.common.init.AECSRecipeTypes;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Data-driven definition for a mother-rock family used by crystal growth machines.
 */
public class MotherRockGrowthRecipe implements Recipe<SingleRecipeInput> {

    public record Decay(ResourceLocation result, double chance) {

        public Decay {
            Objects.requireNonNull(result, "decay result");
            if (chance < 0.0D || chance > 1.0D) {
                throw new IllegalArgumentException("Mother rock decay chance must be between 0 and 1");
            }
        }
    }

    public record Budding(ResourceLocation block, @Nullable Decay decay) {

        public Budding {
            Objects.requireNonNull(block, "budding block");
        }

        public Optional<Decay> decayOptional() {
            return Optional.ofNullable(decay);
        }
    }

    public record Stages(ResourceLocation small, ResourceLocation medium, ResourceLocation large,
                         ResourceLocation cluster) {

        public Stages {
            Objects.requireNonNull(small, "small stage");
            Objects.requireNonNull(medium, "medium stage");
            Objects.requireNonNull(large, "large stage");
            Objects.requireNonNull(cluster, "cluster stage");
        }

        public @Nullable ResourceLocation get(int stage) {
            return switch (stage) {
                case 0 -> small;
                case 1 -> medium;
                case 2 -> large;
                case 3 -> cluster;
                default -> null;
            };
        }
    }

    public record Products(@Nullable ResourceLocation dust, @Nullable ResourceLocation crystal) {

        public static final Products NONE = new Products(null, null);

        public Optional<ResourceLocation> dustOptional() {
            return Optional.ofNullable(dust);
        }

        public Optional<ResourceLocation> crystalOptional() {
            return Optional.ofNullable(crystal);
        }

        public boolean isEmpty() {
            return dust == null && crystal == null;
        }
    }

    private final List<Budding> budding;
    private final Stages stages;
    private final Products products;
    private final int priority;

    public MotherRockGrowthRecipe(List<Budding> budding, Stages stages, Products products, int priority) {
        if (budding == null || budding.isEmpty()) {
            throw new IllegalArgumentException("Mother rock growth recipe requires at least one budding block");
        }
        if (stages == null) {
            throw new IllegalArgumentException("Mother rock growth recipe requires stages");
        }
        Set<ResourceLocation> seenBlocks = new HashSet<>();
        for (Budding entry : budding) {
            if (entry == null) {
                throw new IllegalArgumentException("Mother rock growth budding entry cannot be null");
            }
            if (!seenBlocks.add(entry.block())) {
                throw new IllegalArgumentException("Duplicate budding block " + entry.block());
            }
        }
        this.budding = List.copyOf(budding);
        this.stages = stages;
        this.products = products == null ? Products.NONE : products;
        this.priority = priority;
    }

    public List<Budding> budding() {
        return budding;
    }

    public Stages stages() {
        return stages;
    }

    public Products products() {
        return products;
    }

    public int priority() {
        return priority;
    }

    public boolean containsBlock(ResourceLocation blockId) {
        for (Budding entry : budding) {
            if (entry.block().equals(blockId)) {
                return true;
            }
        }
        return false;
    }

    public @Nullable Decay decayFor(ResourceLocation blockId) {
        for (Budding entry : budding) {
            if (entry.block().equals(blockId)) {
                return entry.decay();
            }
        }
        return null;
    }

    @Override
    public boolean matches(@NotNull SingleRecipeInput input, @NotNull Level level) {
        return false;
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull SingleRecipeInput input, HolderLookup.@NotNull Provider registries) {
        return MotherRockGrowthRules.itemStack(stages.cluster());
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public @NotNull ItemStack getResultItem(HolderLookup.@NotNull Provider registries) {
        return MotherRockGrowthRules.itemStack(stages.cluster());
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return AECSRecipeSerializers.MOTHER_ROCK_GROWTH.get();
    }

    @Override
    public @NotNull RecipeType<?> getType() {
        return AECSRecipeTypes.MOTHER_ROCK_GROWTH.get();
    }
}
