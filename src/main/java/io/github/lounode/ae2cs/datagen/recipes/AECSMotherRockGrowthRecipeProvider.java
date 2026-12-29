package io.github.lounode.ae2cs.datagen.recipes;

import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.init.CrystalFamilyBlocks;
import io.github.lounode.ae2cs.datagen.AECSRecipeProvider;
import io.github.lounode.ae2cs.datagen.builder.recipe.MotherRockGrowthRecipeBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class AECSMotherRockGrowthRecipeProvider extends AECSRecipeProvider {

    private static final double AE2_DECAY_CHANCE = 0.1D;
    private static final double TWELVE_DECAY_CHANCE = 1.0D / 12.0D;

    private static final List<String> CREATE_CRYSTAL_INDUSTRY_FAMILIES = List.of(
            "quartz", "rose_quartz", "ancient_debris", "arclight", "diamond", "echo", "emerald",
            "flammable_ice", "glowstone", "lapis", "raw_copper", "raw_gold", "raw_iron", "raw_zinc", "redstone");

    public AECSMotherRockGrowthRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    

    @Override
    protected void buildRecipes() {
        var recipeOutput = this.output;
        internalFamilies(recipeOutput);
        ae2CertusQuartz(recipeOutput);
        vanillaAmethyst(recipeOutput);
        extendedAE(recipeOutput);
        ae2ltOverload(recipeOutput);
        appgenEmber(recipeOutput);
        extendedAEPlusLattra(recipeOutput);
        dataEnergistics(recipeOutput);
        neoEcoEnergizedCrystal(recipeOutput);
        createCrystalIndustry(recipeOutput);
    }

    private static void internalFamilies(RecipeOutput output) {
        for (CrystalFamilyBlocks family : AECSBlocks.getCrystalFamilies()) {
            List<DeferredBlock<? extends Block>> stages = family.stages();
            MotherRockGrowthRecipeBuilder builder = MotherRockGrowthRecipeBuilder.family(
                    blockId(stages.get(0)), blockId(stages.get(1)), blockId(stages.get(2)), blockId(stages.get(3)))
                    .budding(blockId(family.motherRock()));
            String[] products = internalProducts(family.materialId());
            builder.products(idOrNull(products[0]), idOrNull(products[1]));
            builder.save(output, family.materialId());
        }

        MotherRockGrowthRecipeBuilder entro = MotherRockGrowthRecipeBuilder.family(
                id("extendedae:entro_cluster_small"),
                id("extendedae:entro_cluster_medium"),
                id("extendedae:entro_cluster_large"),
                id("extendedae:entro_cluster"))
                .budding(id("ae2cs:entro_budding_rock"))
                .products(id("extendedae:entro_dust"), id("extendedae:entro_crystal"));
        entro.save(output, "entro_mother_rock");
    }

    private static String @Nullable [] internalProducts(String materialId) {
        return switch (materialId) {
            case "nether_quartz" -> new String[] { "ae2cs:nether_quartz_dust", "minecraft:quartz" };
            case "charged_certus_quartz" -> new String[] { "ae2:certus_quartz_dust", "ae2:charged_certus_quartz_crystal" };
            case "ender_quartz" -> new String[] { "ae2:ender_dust", "ae2cs:ender_quartz" };
            case "energized_fluix" -> new String[] { "neoecoae:energized_fluix_crystal_dust", "neoecoae:energized_fluix_crystal" };
            case "fluix" -> new String[] { "ae2:fluix_dust", "ae2:fluix_crystal" };
            case "redstone" -> new String[] { "ae2cs:redstone_crystal_dust", "appflux:redstone_crystal" };
            case "resonating" -> new String[] { "ae2cs:resonating_crystal_dust", "ae2cs:resonating_crystal" };
            case "quantum" -> new String[] { "ae2cs:quantum_crystal_dust", "ae2cs:quantum_crystal" };
            case "link" -> new String[] { "ae2cs:link_crystal_dust", "ae2cs:link_crystal" };
            case "meteor" -> new String[] { "ae2:sky_dust", "ae2cs:meteor_crystal" };
            default -> new String[] { null, null };
        };
    }

    private static void ae2CertusQuartz(RecipeOutput output) {
        MotherRockGrowthRecipeBuilder builder = MotherRockGrowthRecipeBuilder.family(
                id("ae2:small_quartz_bud"),
                id("ae2:medium_quartz_bud"),
                id("ae2:large_quartz_bud"),
                id("ae2:quartz_cluster"))
                .budding(id("ae2:flawless_budding_quartz"))
                .budding(id("ae2:flawed_budding_quartz"), id("ae2:chipped_budding_quartz"), AE2_DECAY_CHANCE)
                .budding(id("ae2:chipped_budding_quartz"), id("ae2:damaged_budding_quartz"), AE2_DECAY_CHANCE)
                .budding(id("ae2:damaged_budding_quartz"), id("ae2:quartz_block"), AE2_DECAY_CHANCE)
                .products(id("ae2:certus_quartz_dust"), id("ae2:certus_quartz_crystal"));
        builder.save(output, "ae2_certus_quartz");
    }

    private static void vanillaAmethyst(RecipeOutput output) {
        MotherRockGrowthRecipeBuilder.family(
                id("minecraft:small_amethyst_bud"),
                id("minecraft:medium_amethyst_bud"),
                id("minecraft:large_amethyst_bud"),
                id("minecraft:amethyst_cluster"))
                .budding(id("minecraft:budding_amethyst"))
                .products(null, id("minecraft:amethyst_shard"))
                .save(output, "minecraft_amethyst");
    }

    private static void extendedAE(RecipeOutput output) {
        MotherRockGrowthRecipeBuilder.family(
                id("extendedae:entro_cluster_small"),
                id("extendedae:entro_cluster_medium"),
                id("extendedae:entro_cluster_large"),
                id("extendedae:entro_cluster"))
                .budding(id("extendedae:entro_budding_fully"))
                .budding(id("extendedae:entro_budding_mostly"), id("extendedae:entro_budding_half"), AE2_DECAY_CHANCE)
                .budding(id("extendedae:entro_budding_half"), id("extendedae:entro_budding_hardly"), AE2_DECAY_CHANCE)
                .budding(id("extendedae:entro_budding_hardly"), id("ae2:quartz_block"), AE2_DECAY_CHANCE)
                .products(id("extendedae:entro_dust"), id("extendedae:entro_crystal"))
                .save(output, "extendedae_entro");
    }

    private static void ae2ltOverload(RecipeOutput output) {
        MotherRockGrowthRecipeBuilder.family(
                id("ae2lt:small_overload_crystal_bud"),
                id("ae2lt:medium_overload_crystal_bud"),
                id("ae2lt:large_overload_crystal_bud"),
                id("ae2lt:overload_crystal_cluster"))
                .budding(id("ae2lt:flawless_budding_overload_crystal"))
                .budding(id("ae2lt:flawed_budding_overload_crystal"), id("ae2lt:cracked_budding_overload_crystal"), TWELVE_DECAY_CHANCE)
                .budding(id("ae2lt:cracked_budding_overload_crystal"), id("ae2lt:damaged_budding_overload_crystal"), TWELVE_DECAY_CHANCE)
                .budding(id("ae2lt:damaged_budding_overload_crystal"), id("ae2lt:overload_crystal_block"), TWELVE_DECAY_CHANCE)
                .products(id("ae2lt:overload_crystal_dust"), id("ae2lt:overload_crystal"))
                .save(output, "ae2lt_overload");
    }

    private static void appgenEmber(RecipeOutput output) {
        MotherRockGrowthRecipeBuilder.family(
                id("appgen:ember_bud_small"),
                id("appgen:ember_bud_medium"),
                id("appgen:ember_bud_large"),
                id("appgen:ember_cluster"))
                .budding(id("appgen:budding_ember_flawless"))
                .budding(id("appgen:budding_ember_flawed"), id("appgen:budding_ember_chipped"), AE2_DECAY_CHANCE)
                .budding(id("appgen:budding_ember_chipped"), id("appgen:budding_ember_damaged"), AE2_DECAY_CHANCE)
                .budding(id("appgen:budding_ember_damaged"), id("appgen:ember_block"), AE2_DECAY_CHANCE)
                .products(id("appgen:ember_dust"), id("appgen:ember_crystal"))
                .save(output, "appgen_ember");
    }

    private static void extendedAEPlusLattra(RecipeOutput output) {
        MotherRockGrowthRecipeBuilder.family(
                id("extendedae_plus:lattra_crystal_bud_small"),
                id("extendedae_plus:lattra_crystal_bud_medium"),
                id("extendedae_plus:lattra_crystal_bud_large"),
                id("extendedae_plus:lattra_crystal_cluster"))
                .budding(id("extendedae_plus:lattra_budding_fully"))
                .budding(id("extendedae_plus:lattra_budding_mostly"), id("extendedae_plus:lattra_budding_half"), AE2_DECAY_CHANCE)
                .budding(id("extendedae_plus:lattra_budding_half"), id("extendedae_plus:lattra_budding_hardly"), AE2_DECAY_CHANCE)
                .budding(id("extendedae_plus:lattra_budding_hardly"), id("extendedae_plus:lattra_crystal_block"), AE2_DECAY_CHANCE)
                .products(id("extendedae_plus:lattra_dust"), id("extendedae_plus:lattra_crystal"))
                .save(output, "extendedae_plus_lattra");
    }

    private static void dataEnergistics(RecipeOutput output) {
        MotherRockGrowthRecipeBuilder.family(
                id("data_energistics:small_data_crystal_bud"),
                id("data_energistics:medium_data_crystal_bud"),
                id("data_energistics:large_data_crystal_bud"),
                id("data_energistics:data_crystal_cluster"))
                .budding(id("data_energistics:budding_data_crystal_4"))
                .budding(id("data_energistics:budding_data_crystal_3"), id("data_energistics:budding_data_crystal_2"), TWELVE_DECAY_CHANCE)
                .budding(id("data_energistics:budding_data_crystal_2"), id("data_energistics:budding_data_crystal_1"), TWELVE_DECAY_CHANCE)
                .budding(id("data_energistics:budding_data_crystal_1"), id("data_energistics:budding_data_crystal_0"), TWELVE_DECAY_CHANCE)
                .products(id("data_energistics:data_dust"), id("data_energistics:data_crystal"))
                .save(output, "data_energistics_data");
    }

    private static void neoEcoEnergizedCrystal(RecipeOutput output) {
        MotherRockGrowthRecipeBuilder.family(
                id("neoecoae:small_energized_crystal_bud"),
                id("neoecoae:medium_energized_crystal_bud"),
                id("neoecoae:large_energized_crystal_bud"),
                id("neoecoae:energized_crystal_cluster"))
                .budding(id("neoecoae:flawless_budding_energized_crystal"))
                .budding(id("neoecoae:flawed_budding_energized_crystal"), id("neoecoae:chipped_budding_energized_crystal"), TWELVE_DECAY_CHANCE)
                .budding(id("neoecoae:chipped_budding_energized_crystal"), id("neoecoae:damaged_budding_energized_crystal"), TWELVE_DECAY_CHANCE)
                .budding(id("neoecoae:damaged_budding_energized_crystal"), id("neoecoae:energized_crystal_block"), TWELVE_DECAY_CHANCE)
                .products(id("neoecoae:energized_crystal_dust"), id("neoecoae:energized_crystal"))
                .save(output, "neoecoae_energized_crystal");
    }

    private static void createCrystalIndustry(RecipeOutput output) {
        Set<String> families = new LinkedHashSet<>(CREATE_CRYSTAL_INDUSTRY_FAMILIES);
        for (Block block : BuiltInRegistries.BLOCK) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals("create_crystal_industry") || !id.getPath().endsWith("_budding") || id.getPath().equals("fluix_budding")) {
                continue;
            }
            families.add(id.getPath().substring(0, id.getPath().length() - "_budding".length()));
        }

        for (String family : families) {
            String namespace = "create_crystal_industry";
            MotherRockGrowthRecipeBuilder builder = MotherRockGrowthRecipeBuilder.family(
                    id(namespace, family + "_small_bud"),
                    id(namespace, family + "_medium_bud"),
                    id(namespace, family + "_large_bud"),
                    id(namespace, family + "_cluster"))
                    .budding(id(namespace, family + "_budding"));
            String[] products = createCrystalIndustryProducts(family);
            builder.products(idOrNull(products[0]), idOrNull(products[1]));
            builder.save(output, namespace + "_" + family);
        }
    }

    private static String @Nullable [] createCrystalIndustryProducts(String family) {
        return switch (family) {
            case "quartz" -> new String[] { "ae2cs:nether_quartz_dust", "minecraft:quartz" };
            case "rose_quartz" -> new String[] { null, "create:rose_quartz" };
            case "ancient_debris" -> new String[] { null, "minecraft:netherite_scrap" };
            case "arclight" -> new String[] { null, "create_crystal_industry:arclight" };
            case "diamond" -> new String[] { "appflux:diamond_dust", "minecraft:diamond" };
            case "echo" -> new String[] { null, "minecraft:echo_shard" };
            case "emerald" -> new String[] { "appflux:emerald_dust", "minecraft:emerald" };
            case "flammable_ice" -> new String[] { null, "create_crystal_industry:flammable_ice" };
            case "glowstone" -> new String[] { "minecraft:glowstone_dust", "minecraft:glowstone_dust" };
            case "lapis" -> new String[] { null, "minecraft:lapis_lazuli" };
            case "raw_copper" -> new String[] { null, "minecraft:raw_copper" };
            case "raw_gold" -> new String[] { null, "minecraft:raw_gold" };
            case "raw_iron" -> new String[] { null, "minecraft:raw_iron" };
            case "raw_zinc" -> new String[] { null, "create:raw_zinc" };
            case "redstone" -> new String[] { "minecraft:redstone", "minecraft:redstone" };
            default -> new String[] { null, null };
        };
    }

    private static Identifier blockId(DeferredBlock<? extends Block> block) {
        return BuiltInRegistries.BLOCK.getKey(block.get());
    }

    private static Identifier id(String id) {
        return Identifier.parse(id);
    }

    private static Identifier id(String namespace, String path) {
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    private static @Nullable Identifier idOrNull(@Nullable String id) {
        return id == null ? null : Identifier.parse(id);
    }

    public static class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider provider, RecipeOutput output) {
            return new AECSMotherRockGrowthRecipeProvider(provider, output);
        }

        @Override
        public String getName() {
            return "AECS Mother Rock Growth Recipes";
        }
    }
}