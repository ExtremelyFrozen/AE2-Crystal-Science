package io.github.lounode.ae2cs.datagen.recipes.compat;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.api.ids.AECSConstants;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.init.AECSItems;
import io.github.lounode.ae2cs.common.init.AECSTags;
import io.github.lounode.ae2cs.datagen.AECSRecipeProvider;
import io.github.lounode.ae2cs.datagen.builder.recipe.PulseCentrifugeRecipeBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.api.data.recipe.MechanicalCraftingRecipeBuilder;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class AECSCompatCreateRecipeProvider extends AECSRecipeProvider {

    public AECSCompatCreateRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public @NotNull String getName() {
        return "AECS Create Compat Recipes";
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput originalOut, HolderLookup.@NotNull Provider registries) {
        var compatOut = originalOut.withConditions(modLoaded(AECSConstants.CREATE_ID));
        super.buildRecipes(compatOut, registries);

        packAndUnpack3x3(compatOut, RecipeCategory.MISC, RecipeCategory.MISC,
                AECSItems.PURE_ROSE_QUARTZ, AECSBlocks.PURE_ROSE_QUARTZ_BLOCK);

        // 高纯玫瑰水晶的唯一用处
        var polishedRoseQuartz = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("create", "polished_rose_quartz"));
        stonecutterResultFromTag(compatOut, RecipeCategory.MISC, polishedRoseQuartz, AECSTags.Items.PURE_ROSE_QUARTZ, 2);

        PulseCentrifugeRecipeBuilder.separating(polishedRoseQuartz, 64, 51200)
                .require(AECSItems.PURE_ROSE_QUARTZ, 32)
                .save(compatOut, "pulse_centrifuge/polished_rose_quartz");

        StandardProcessingRecipe.Serializer<CuttingRecipe> cuttingSerializer = AllRecipeTypes.CUTTING.getSerializer();
        new StandardProcessingRecipe.Builder<>(cuttingSerializer.factory(),
                AE2CrystalScience.makeId("mechanical_cutting/polished_rose_quartz_from_pure_rose_quartz"))
                .require(AECSItems.PURE_ROSE_QUARTZ)
                .duration(20)
                .output(polishedRoseQuartz)
                .build(compatOut);

        MechanicalCraftingRecipeBuilder.shapedRecipe(AECSItems.ROSE_QUARTZ_SEED)
                .patternLine("a")
                .key('a', polishedRoseQuartz)
                .build(compatOut, getMechanicalCraftingPath(AECSItems.ROSE_QUARTZ_SEED));
    }

    protected static ResourceLocation getMechanicalCraftingPath(ItemLike output) {
        return AE2CrystalScience.makeId(getPrefixedItemName("mechanical_crafting", output));
    }
}
