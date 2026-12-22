package io.github.lounode.ae2cs.datagen.recipes;

import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.datagen.AECSRecipeProvider;
import io.github.lounode.ae2cs.datagen.builder.recipe.CrystalInfuserRecipeBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class AECSInfuserRecipeProvider extends AECSRecipeProvider {

    public AECSInfuserRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public @NotNull String getName() {
        return "AECS Crystal Infuser Recipes";
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput output, HolderLookup.@NotNull Provider registries) {
        super.buildRecipes(output, registries);

        CrystalInfuserRecipeBuilder.infusing(AECSBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE, 1, 16000)
                .require(AECSBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE, 1)
                .save(output);

        // 晶体注能器当前没有内置配方，只继承 AE2 充能器的配方
    }
}
