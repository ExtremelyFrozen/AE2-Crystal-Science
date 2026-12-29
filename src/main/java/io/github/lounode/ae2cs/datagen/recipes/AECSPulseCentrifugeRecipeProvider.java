package io.github.lounode.ae2cs.datagen.recipes;

import io.github.lounode.ae2cs.common.init.AECSItems;
import io.github.lounode.ae2cs.datagen.AECSRecipeProvider;
import io.github.lounode.ae2cs.datagen.builder.recipe.PulseCentrifugeRecipeBuilder;

import appeng.core.definitions.AEItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class AECSPulseCentrifugeRecipeProvider extends AECSRecipeProvider {

    private static final int ENERGY_COST = 51200;

    public AECSPulseCentrifugeRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    

    @Override
    protected void buildRecipes() {
        var recipeOutput = this.output;
        PulseCentrifugeRecipeBuilder.separating(AEItems.CERTUS_QUARTZ_CRYSTAL, 64, ENERGY_COST)
                .require(AECSItems.PURE_CERTUS_QUARTZ_CRYSTAL, 32)
                .save(recipeOutput, "pulse_centrifuge/certus_quartz_crystal");
        PulseCentrifugeRecipeBuilder.separating(AEItems.FLUIX_CRYSTAL, 64, ENERGY_COST)
                .require(AECSItems.PURE_FLUIX_CRYSTAL, 32)
                .save(recipeOutput, "pulse_centrifuge/fluix_crystal");
        PulseCentrifugeRecipeBuilder.separating(Items.QUARTZ, 64, ENERGY_COST)
                .require(AECSItems.PURE_NETHER_QUARTZ_CRYSTAL, 32)
                .save(recipeOutput, "pulse_centrifuge/quartz");
        PulseCentrifugeRecipeBuilder.separating(AECSItems.ENDER_QUARTZ, 64, ENERGY_COST)
                .require(AECSItems.PURE_ENDER_QUARTZ, 32)
                .save(recipeOutput, "pulse_centrifuge/ender_quartz");
        PulseCentrifugeRecipeBuilder.separating(AECSItems.METEOR_CRYSTAL, 64, ENERGY_COST)
                .require(AECSItems.PURE_METEOR_CRYSTAL, 32)
                .save(recipeOutput, "pulse_centrifuge/meteor_crystal");
        PulseCentrifugeRecipeBuilder.separating(AECSItems.RESONATING_CRYSTAL, 64, ENERGY_COST)
                .require(AECSItems.PURE_RESONATING_CRYSTAL, 32)
                .save(recipeOutput, "pulse_centrifuge/resonating_crystal");
        PulseCentrifugeRecipeBuilder.separating(AECSItems.QUANTUM_CRYSTAL, 64, ENERGY_COST)
                .require(AECSItems.PURE_QUANTUM_CRYSTAL, 32)
                .save(recipeOutput, "pulse_centrifuge/quantum_crystal");
        PulseCentrifugeRecipeBuilder.separating(AECSItems.LINK_CRYSTAL, 64, ENERGY_COST)
                .require(AECSItems.PURE_LINK_CRYSTAL, 32)
                .save(recipeOutput, "pulse_centrifuge/link_crystal");
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput output) {
            return new AECSPulseCentrifugeRecipeProvider(provider, output);
        }

        @Override
        public String getName() {
            return "AECS Pulse Centrifuge Recipes";
        }
    }
}