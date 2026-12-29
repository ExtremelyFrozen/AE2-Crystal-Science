package io.github.lounode.ae2cs.datagen.recipes;

import io.github.lounode.ae2cs.common.init.AECSItems;
import io.github.lounode.ae2cs.datagen.AECSRecipeProvider;
import io.github.lounode.ae2cs.datagen.builder.recipe.CrystalGrowthRecipeBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.level.ItemLike;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class AECSCrystalGrowthRecipeProvider extends AECSRecipeProvider {

    public AECSCrystalGrowthRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    

    @Override
    protected void buildRecipes() {
        var recipeOutput = this.output;
        growth(recipeOutput, AECSItems.CERTUS_QUARTZ_SEED.get(), AECSItems.PURE_CERTUS_QUARTZ_CRYSTAL.get());
        growth(recipeOutput, AECSItems.FLUIX_CRYSTAL_SEED.get(), AECSItems.PURE_FLUIX_CRYSTAL.get());
        growth(recipeOutput, AECSItems.NETHER_QUARTZ_SEED.get(), AECSItems.PURE_NETHER_QUARTZ_CRYSTAL.get());
        growth(recipeOutput, AECSItems.ENDER_QUARTZ_SEED.get(), AECSItems.PURE_ENDER_QUARTZ.get());
        growth(recipeOutput, AECSItems.METEOR_SEED.get(), AECSItems.PURE_METEOR_CRYSTAL.get());
        growth(recipeOutput, AECSItems.RESONATING_SEED.get(), AECSItems.PURE_RESONATING_CRYSTAL.get());
        growth(recipeOutput, AECSItems.ENTRO_CRYSTAL_SEED.get(), AECSItems.PURE_ENTRO_CRYSTAL.get());
        growth(recipeOutput, AECSItems.REDSTONE_CRYSTAL_SEED.get(), AECSItems.PURE_REDSTONE_CRYSTAL.get());
        growth(recipeOutput, AECSItems.QUANTUM_CRYSTAL_SEED.get(), AECSItems.PURE_QUANTUM_CRYSTAL.get());
        growth(recipeOutput, AECSItems.ROSE_QUARTZ_SEED.get(), AECSItems.PURE_ROSE_QUARTZ.get());
        growth(recipeOutput, AECSItems.IRRADIATED_SEED.get(), AECSItems.PURE_IRRADIATED_CRYSTAL.get());
        growth(recipeOutput, AECSItems.EMBER_SEED.get(), AECSItems.PURE_EMBER_CRYSTAL.get());
        growth(recipeOutput, AECSItems.LINK_CRYSTAL_SEED.get(), AECSItems.PURE_LINK_CRYSTAL.get());
        growth(recipeOutput, AECSItems.OVERLOAD_CRYSTAL_SEED.get(), AECSItems.PURE_OVERLOAD_CRYSTAL.get());
        growth(recipeOutput, AECSItems.DATA_CRYSTAL_SEED.get(), AECSItems.PURE_DATA_CRYSTAL.get());
        growth(recipeOutput, AECSItems.ENERGIZED_FLUIX_CRYSTAL_SEED.get(), AECSItems.PURE_ENERGIZED_FLUIX_CRYSTAL.get());
        growth(recipeOutput, AECSItems.ENERGIZED_CERTUS_QUARTZ_SEED.get(), AECSItems.PURE_ENERGIZED_CERTUS_QUARTZ_CRYSTAL.get());
        growth(recipeOutput, AECSItems.LATTRA_CRYSTAL_SEED.get(), AECSItems.PURE_LATTRA_CRYSTAL.get());
    }

    private static void growth(RecipeOutput output, ItemLike seed, ItemLike result) {
        String seedPath = BuiltInRegistries.ITEM.getKey(seed.asItem()).getPath();
        CrystalGrowthRecipeBuilder.growing(seed, result)
                .save(output, "crystal_growth/" + seedPath);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput output) {
            return new AECSCrystalGrowthRecipeProvider(provider, output);
        }

        @Override
        public String getName() {
            return "AECS Crystal Growth Recipes";
        }
    }
}