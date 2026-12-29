package io.github.lounode.ae2cs.datagen.recipes;

import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.datagen.AECSRecipeProvider;
import io.github.lounode.ae2cs.datagen.builder.recipe.CrystalInfuserRecipeBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class AECSInfuserRecipeProvider extends AECSRecipeProvider {

    public AECSInfuserRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    

    @Override
    protected void buildRecipes() {
        var recipeOutput = this.output;
        var output = recipeOutput;

        CrystalInfuserRecipeBuilder.infusing(AECSBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE, 1, 16000)
                .require(AECSBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE, 1)
                .save(output);

        // 晶体注能器当前没有内置配方，只继承 AE2 充能器的配方
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput output) {
            return new AECSInfuserRecipeProvider(provider, output);
        }

        @Override
        public String getName() {
            return "AECS Crystal Infuser Recipes";
        }
    }
}