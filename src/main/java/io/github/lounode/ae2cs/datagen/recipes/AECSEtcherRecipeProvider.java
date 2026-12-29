package io.github.lounode.ae2cs.datagen.recipes;

import io.github.lounode.ae2cs.common.init.AECSItems;
import io.github.lounode.ae2cs.common.init.AECSTags;
import io.github.lounode.ae2cs.datagen.AECSRecipeProvider;
import io.github.lounode.ae2cs.datagen.builder.recipe.CircuitEtcherRecipeBuilder;

import appeng.core.definitions.AEItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class AECSEtcherRecipeProvider extends AECSRecipeProvider {

    public AECSEtcherRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    

    @Override
    protected void buildRecipes() {
        var recipeOutput = this.output;

        CircuitEtcherRecipeBuilder.etching(AECSItems.RESONATING_PROCESSOR, 36, 57600)
                .require(AECSTags.Items.STORAGE_BLOCK_PURE_CRYSTAL_RESONATING_CRYSTAL, 4)
                .require(AECSTags.Items.STORAGE_BLOCK_PURE_CRYSTAL_METEOR_CRYSTAL, 4)
                .require(AECSTags.Items.STORAGE_BLOCK_SILICON, 4)
                .save(recipeOutput);

        CircuitEtcherRecipeBuilder.etching(AEItems.ENGINEERING_PROCESSOR, 36, 57600)
                .require(Tags.Items.STORAGE_BLOCKS_DIAMOND, 4)
                .require(Tags.Items.STORAGE_BLOCKS_REDSTONE, 4)
                .require(AECSTags.Items.STORAGE_BLOCK_SILICON, 4)
                .save(recipeOutput);

        CircuitEtcherRecipeBuilder.etching(AEItems.LOGIC_PROCESSOR, 36, 57600)
                .require(Tags.Items.STORAGE_BLOCKS_GOLD, 4)
                .require(Tags.Items.STORAGE_BLOCKS_REDSTONE, 4)
                .require(AECSTags.Items.STORAGE_BLOCK_SILICON, 4)
                .save(recipeOutput);

        CircuitEtcherRecipeBuilder.etching(AEItems.CALCULATION_PROCESSOR, 36, 57600)
                .require(AECSTags.Items.STORAGE_BLOCK_CERTUS_QUARTZ, 9)
                .require(Tags.Items.STORAGE_BLOCKS_REDSTONE, 4)
                .require(AECSTags.Items.STORAGE_BLOCK_SILICON, 4)
                .save(recipeOutput);

        CircuitEtcherRecipeBuilder.etching(AECSItems.SIMPLE_PROCESSOR, 36, 57600)
                .require(Blocks.QUARTZ_BLOCK, 9)
                .require(Tags.Items.STORAGE_BLOCKS_REDSTONE, 4)
                .require(AECSTags.Items.STORAGE_BLOCK_SILICON, 4)
                .save(recipeOutput);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput output) {
            return new AECSEtcherRecipeProvider(provider, output);
        }

        @Override
        public String getName() {
            return "AECS Etcher Recipes";
        }
    }
}