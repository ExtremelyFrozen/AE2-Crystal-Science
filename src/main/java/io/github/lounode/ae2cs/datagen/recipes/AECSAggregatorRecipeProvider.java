package io.github.lounode.ae2cs.datagen.recipes;

import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.init.AECSEnchantments;
import io.github.lounode.ae2cs.common.init.AECSItems;
import io.github.lounode.ae2cs.common.init.AECSParts;
import io.github.lounode.ae2cs.common.init.AECSTags;
import io.github.lounode.ae2cs.datagen.AECSRecipeProvider;
import io.github.lounode.ae2cs.datagen.builder.recipe.CrystalAggregatorRecipeBuilder;

import appeng.api.util.AEColor;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.datagen.providers.tags.ConventionTags;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class AECSAggregatorRecipeProvider extends AECSRecipeProvider {

    public AECSAggregatorRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public @NotNull String getName() {
        return "AECS Aggregator Recipes";
    }

    @Override
    protected void buildRecipes(@NotNull RecipeOutput recipeOutput, HolderLookup.@NotNull Provider registries) {
        super.buildRecipes(recipeOutput, registries);

        // 谐振晶能聚合工厂
        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.RESONATING_AGGREGATOR_FACTORY_BLOCK.toStack(), 16000)
                .require(AECSBlocks.CRYSTAL_AGGREGATOR_BLOCK, 64)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 32)
                .require(AECSBlocks.METEORITE_PATTERN_PROVIDER_BLOCK, 64)
                .save(recipeOutput);

        // 谐振晶能聚合工厂专用配方
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSBlocks.RESONATING_AGGREGATOR_FACTORY_BLOCK.toStack(), 16000)
                .require(AECSBlocks.CRYSTAL_AGGREGATOR_BLOCK, 16)
                .require(AECSBlocks.METEORITE_PATTERN_PROVIDER_BLOCK, 9)
                .require(AECSItems.RESONATING_PROCESSOR, 16)
                .require(AEParts.SMART_DENSE_CABLE.item(AEColor.TRANSPARENT), 4)
                .require(AEBlocks.QUARTZ_VIBRANT_GLASS, 16)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 8)
                .save(recipeOutput);

        // 谐振晶体催生器
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSBlocks.CRYSTAL_GROWTH_ACCELERATOR_BLOCK.toStack(), 16000)
                .require(AEBlocks.GROWTH_ACCELERATOR, 16)
                .require(AECSItems.CRYSTAL_GROWTH_CORE, 8)
                .require(AECSItems.RESONATING_PROCESSOR, 16)
                .require(AEParts.SMART_DENSE_CABLE.item(AEColor.TRANSPARENT), 4)
                .require(AEBlocks.QUARTZ_VIBRANT_GLASS, 16)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 8)
                .save(recipeOutput);

        // 谐振电路蚀刻工厂
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSBlocks.RESONATING_CIRCUIT_ETCHER_FACTORY_BLOCK.toStack(), 16000)
                .require(AECSBlocks.CIRCUIT_ETCHER_BLOCK, 16)
                .require(AEBlocks.INSCRIBER, 8)
                .require(AECSItems.RESONATING_PROCESSOR, 16)
                .require(AEParts.SMART_DENSE_CABLE.item(AEColor.TRANSPARENT), 4)
                .require(AEBlocks.QUARTZ_VIBRANT_GLASS, 16)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 8)
                .save(recipeOutput);

        // 谐振晶能粉碎工厂
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSBlocks.RESONATING_PULVERIZER_FACTORY_BLOCK.toStack(), 16000)
                .require(AECSBlocks.CRYSTAL_PULVERIZER_BLOCK, 16)
                .require(AECSBlocks.QUARTZ_GRINDSTONE_BLOCK, 8)
                .require(AECSItems.RESONATING_PROCESSOR, 16)
                .require(AEParts.SMART_DENSE_CABLE.item(AEColor.TRANSPARENT), 4)
                .require(AEBlocks.QUARTZ_VIBRANT_GLASS, 16)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 8)
                .save(recipeOutput);

        // 充能共振发电机
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSBlocks.CHARGED_RESONATING_GENERATOR_BLOCK.toStack(), 16000)
                .require(AEBlocks.VIBRATION_CHAMBER, 64)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 8)
                .require(AECSItems.RESONATING_PROCESSOR, 16)
                .require(AECSBlocks.CRYSTAL_VIBRATION_CHAMBER_BLOCK, 16)
                .require(AECSBlocks.CHARGED_CERTUS_QUARTZ_BLOCK, 64)
                .require(AECSItems.PURE_RESONATING_CRYSTAL, 64)
                .save(recipeOutput);

        // 谐振晶体催生工厂
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSBlocks.RESONATING_GROWTH_FACTORY_BLOCK.toStack(), 16000)
                .require(AEBlocks.GROWTH_ACCELERATOR, 128)
                .require(AECSBlocks.CRYSTAL_GROWTH_CHAMBER_BLOCK, 24)
                .require(AECSBlocks.CRYSTAL_GROWTH_ACCELERATOR_BLOCK, 24)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 64)
                .require(AECSItems.RESONATING_PROCESSOR, 16)
                .require(AECSBlocks.RESONATING_CRYSTALS.motherRock(), 64)
                .require(AEParts.SMART_DENSE_CABLE.item(AEColor.TRANSPARENT), 64)
                .require(AECSItems.CRYSTAL_GROWTH_CORE, 24)
                .require(AEBlocks.QUARTZ_VIBRANT_GLASS, 64)
                .save(recipeOutput);

        // ME量子接口
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSBlocks.QUANTUM_INTERFACE_BLOCK.toStack(), 16000)
                .require(AEBlocks.INTERFACE, 2)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 64)
                .require(AECSItems.RESONATING_PROCESSOR, 64)
                .require(AECSItems.RESONATING_STACKING_CARD, 256)
                .require(AECSItems.OVERLOAD_CARD, 64)
                .require(AEItems.SINGULARITY, 256)
                .save(recipeOutput);

        // 谐振堆叠卡
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSItems.RESONATING_STACKING_CARD.toStack(), 16000)
                .require(AEItems.CAPACITY_CARD, 8)
                .require(AEItems.EQUAL_DISTRIBUTION_CARD, 8)
                .require(AECSBlocks.PURE_RESONATING_CRYSTAL_BLOCK, 2)
                .require(AECSItems.RESONATING_PROCESSOR, 4)
                .require(AEItems.MATTER_BALL, 64)
                .save(recipeOutput);

        // 谐振工厂升级
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSItems.RESONATING_FACTORY_UPGRADE.toStack(), 16000)
                .require(AECSItems.RESONATING_PROCESSOR, 16)
                .require(AEParts.SMART_DENSE_CABLE.item(AEColor.TRANSPARENT), 4)
                .require(AEBlocks.QUARTZ_VIBRANT_GLASS, 16)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 8)
                .require(AECSBlocks.PURE_RESONATING_CRYSTAL_BLOCK, 16)
                .require(AEItems.FLUIX_UPGRADE_SMITHING_TEMPLATE, 1)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSBlocks.DEEPSLATE_CERTUS_QUARTZ_ORE.toStack(), 16000)
                .require(AECSItems.PURE_CERTUS_QUARTZ_CRYSTAL, 32)
                .require(AECSItems.CERTUS_QUARTZ_SEED, 32)
                .require(Blocks.DEEPSLATE, 64)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 8)
                .save(recipeOutput);

        // 紫水晶母岩
        CrystalAggregatorRecipeBuilder.factoryAggregating(new ItemStack(Blocks.BUDDING_AMETHYST), 16000)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 64)
                .require(AECSItems.CRYSTAL_GROWTH_CORE, 64)
                .require(Items.AMETHYST_SHARD, 128)
                .require(Blocks.AMETHYST_CLUSTER, 128)
                .require(Blocks.AMETHYST_BLOCK, 128)
                .require(AECSBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE, 1)
                .save(recipeOutput);

        // 谐振水晶母岩
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSBlocks.RESONATING_CRYSTALS.motherRock().toStack(), 16000)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 128)
                .require(AECSItems.CRYSTAL_GROWTH_CORE, 128)
                .require(AECSItems.PURE_RESONATING_CRYSTAL, 128)
                .require(AECSItems.RESONATING_SEED, 128)
                .require(AECSBlocks.PURE_RESONATING_CRYSTAL_BLOCK, 128)
                .require(AECSBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE, 2)
                .save(recipeOutput);

        addMotherRockRecipe(recipeOutput, AECSBlocks.NETHER_QUARTZ_CRYSTALS.motherRock(),
                AECSItems.PURE_NETHER_QUARTZ_CRYSTAL, AECSItems.NETHER_QUARTZ_SEED, Blocks.QUARTZ_BLOCK);
        addMotherRockRecipe(recipeOutput, AECSBlocks.CHARGED_CERTUS_QUARTZ_CRYSTALS.motherRock(),
                AECSItems.PURE_CERTUS_QUARTZ_CRYSTAL, AECSItems.CERTUS_QUARTZ_SEED, AECSBlocks.CHARGED_CERTUS_QUARTZ_BLOCK);
        addMotherRockRecipe(recipeOutput, AECSBlocks.ENDER_QUARTZ_CRYSTALS.motherRock(),
                AECSItems.PURE_ENDER_QUARTZ, AECSItems.ENDER_QUARTZ_SEED, AECSBlocks.PURE_ENDER_QUARTZ_BLOCK);
        addMotherRockRecipe(recipeOutput, AECSBlocks.FLUIX_CRYSTALS.motherRock(),
                AECSItems.PURE_FLUIX_CRYSTAL, AECSItems.FLUIX_CRYSTAL_SEED, AEBlocks.FLUIX_BLOCK);
        addMotherRockRecipe(recipeOutput, AECSBlocks.REDSTONE_CRYSTALS.motherRock(),
                AECSItems.PURE_REDSTONE_CRYSTAL, AECSItems.REDSTONE_CRYSTAL_SEED, AECSBlocks.PURE_REDSTONE_CRYSTAL_BLOCK);
        addMotherRockRecipe(recipeOutput, AECSBlocks.QUANTUM_CRYSTALS.motherRock(),
                AECSItems.PURE_QUANTUM_CRYSTAL, AECSItems.QUANTUM_CRYSTAL_SEED, AECSBlocks.PURE_QUANTUM_CRYSTAL_BLOCK);
        addMotherRockRecipe(recipeOutput, AECSBlocks.LINK_CRYSTALS.motherRock(),
                AECSItems.PURE_LINK_CRYSTAL, AECSItems.LINK_CRYSTAL_SEED, AECSBlocks.PURE_LINK_CRYSTAL_BLOCK);
        addMotherRockRecipe(recipeOutput, AECSBlocks.METEOR_CRYSTALS.motherRock(),
                AECSItems.PURE_METEOR_CRYSTAL, AECSItems.METEOR_SEED, AECSBlocks.PURE_METEOR_CRYSTAL_BLOCK);
        addMotherRockRecipe(recipeOutput, AEBlocks.FLAWLESS_BUDDING_QUARTZ,
                AECSItems.PURE_CERTUS_QUARTZ_CRYSTAL, AECSItems.CERTUS_QUARTZ_SEED, AEBlocks.QUARTZ_BLOCK);

        // 谐振纠缠核心
        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSItems.RESONATING_ENTANGLEMENT_CORE.toStack(), 16000)
                .require(AECSBlocks.PURE_RESONATING_CRYSTAL_BLOCK, 2)
                .require(AEItems.FORMATION_CORE, 1)
                .require(AEItems.ANNIHILATION_CORE, 1)
                .require(AEItems.QUANTUM_ENTANGLED_SINGULARITY, 1)
                .save(recipeOutput);

        // 沉重核心
        CrystalAggregatorRecipeBuilder.factoryAggregating(new ItemStack(Blocks.HEAVY_CORE), 160000)
                .require(Items.NETHER_STAR, 1)
                .require(Items.HEART_OF_THE_SEA, 1)
                .require(Blocks.ANCIENT_DEBRIS, 1)
                .require(Items.WIND_CHARGE, 64)
                .require(Blocks.ANVIL, 64)
                .require(SizedFluidIngredient.of(Fluids.LAVA, 1000))
                .save(recipeOutput);

        // 海洋之心
        CrystalAggregatorRecipeBuilder.factoryAggregating(new ItemStack(Items.HEART_OF_THE_SEA), 80000)
                .require(Blocks.PRISMARINE_BRICKS, 64)
                .require(Items.NAUTILUS_SHELL, 8)
                .require(Blocks.DARK_PRISMARINE, 64)
                .require(Items.PRISMARINE_SHARD, 64)
                .require(Blocks.TURTLE_EGG, 1)
                .require(Items.PRISMARINE_CRYSTALS, 64)
                .require(Blocks.PRISMARINE, 64)
                .require(Items.ENDER_EYE, 16)
                .require(Blocks.SEA_LANTERN, 64)
                .require(SizedFluidIngredient.of(Fluids.WATER, 1000))
                .save(recipeOutput);

        // 谐振样板转换器
        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.RESONATING_PATTERN_CONVERTER, 1, 16000)
                .require(AEItems.BLANK_PATTERN, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .require(AEItems.SINGULARITY, 1)
                .save(recipeOutput);

        // 初级样板供应器
        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.SIMPLE_PATTERN_PROVIDER_BLOCK.toStack(), 4000)
                .require(AECSItems.SIMPLE_PROCESSOR, 1)
                .require(Blocks.CRAFTING_TABLE, 1)
                .require(AECSTags.Items.GEARS_WOOD, 2)
                .save(recipeOutput);

        // 集成接口
        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.INTEGRATED_INTERFACE_BLOCK.toStack(), 16000)
                .require(AEBlocks.PATTERN_PROVIDER, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .require(AEBlocks.INTERFACE, 1)
                .save(recipeOutput);

        // 末影接口
        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.ENDER_INTERFACE_BLOCK.toStack(), 16000)
                .require(AECSTags.Items.GEM_ENDER_QUARTZ, 4)
                .require(AEBlocks.INTERFACE, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .save(recipeOutput);

        // 谐振样板供应器
        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.RESONATING_PATTERN_PROVIDER_BLOCK.toStack(), 16000)
                .require(AEBlocks.PATTERN_PROVIDER, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .require(AECSBlocks.ENDER_INTERFACE_BLOCK, 1)
                .save(recipeOutput);

        // 石英震荡钟
        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.QUARTZ_OSCILLATOR_CLOCK_BLOCK.toStack(), 16000)
                .require(AEParts.LEVEL_EMITTER, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .require(AECSBlocks.SIMPLE_PATTERN_PROVIDER_BLOCK, 1)
                .save(recipeOutput);

        // 末影链接工具
        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.enderLink.toStack(), 16000)
                .require(AEItems.WIRELESS_RECEIVER, 1)
                .require(AECSTags.Items.GEM_ENDER_QUARTZ, 4)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSParts.RESONANT_TEMPLATE_CODING_TERMINAL_PART.toStack(), 128000)
                .require(AEParts.PATTERN_ENCODING_TERMINAL, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .require(AEParts.CRAFTING_TERMINAL, 1)
                .save(recipeOutput, "aggregator/resonant_template_coding_terminal");

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.WIRELESS_RESONANT_TERMINAL.toStack(), 512000)
                .require(AEBlocks.DENSE_ENERGY_CELL, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .require(AECSParts.RESONANT_TEMPLATE_CODING_TERMINAL_PART, 1)
                .save(recipeOutput, "aggregator/wireless_resonant_terminal");

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.LINK_CRYSTAL_DUST, 8, 16000)
                .require(AECSTags.Items.DUST_QUARTZ, 8)
                .require(Items.CHAIN, 16)
                .require(ConventionTags.ENDER_PEARL_DUST, 8)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.LINK_CRYSTAL_SEED, 32, 16000)
                .require(AECSItems.LINK_CRYSTAL_DUST, 16)
                .require(Items.CHAIN, 16)
                .require(AECSTags.Items.DUST_QUARTZ, 8)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.MIRROR_PATTERN_PROVIDER_BLOCK.toStack(), 16000)
                .require(AECSItems.PURE_LINK_CRYSTAL, 4)
                .require(AECSBlocks.SIMPLE_PATTERN_PROVIDER_BLOCK, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .save(recipeOutput, "aggregator/mirror_pattern_provider");

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.MIRROR_LINKER.toStack(), 16000)
                .require(AEItems.WIRELESS_RECEIVER, 1)
                .require(AECSItems.PURE_LINK_CRYSTAL, 4)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .save(recipeOutput, "aggregator/mirror_linker");

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.RESONATING_LINKER.toStack(), 16000)
                .require(AEItems.WIRELESS_RECEIVER, 1)
                .require(AECSItems.PURE_RESONATING_CRYSTAL, 4)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .save(recipeOutput, "aggregator/resonating_linker");

        CrystalAggregatorRecipeBuilder.factoryAggregating(AECSItems.OVERLOAD_CARD.toStack(), 16000)
                .require(AEItems.SPEED_CARD, 8)
                .require(AEBlocks.CRAFTING_ACCELERATOR, 16)
                .require(AECSBlocks.PURE_METEOR_CRYSTAL_BLOCK, 2)
                .require(AECSItems.RESONATING_PROCESSOR, 2)
                .require(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 8)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.RESONATING_MEMORY_CARD.toStack(), 16000)
                .require(AEItems.ENGINEERING_PROCESSOR, 1)
                .require(AEItems.MEMORY_CARD, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .save(recipeOutput, "aggregator/resonating_memory_card");

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.RESONATING_STACKING_CARD.toStack(), 16000)
                .require(AEItems.SPEED_CARD, 10)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 20)
                .require(AECSItems.RESONATING_PROCESSOR, 10)
                .save(recipeOutput, "aggregator/resonating_stacking_card");

        CrystalAggregatorRecipeBuilder.aggregating(AEItems.QUANTUM_ENTANGLED_SINGULARITY, 64, 51200)
                .require(AEItems.SINGULARITY, 32)
                .require(ConventionTags.ENDER_PEARL_DUST, 32)
                .require(AEBlocks.TINY_TNT, 1)
                .save(recipeOutput, "aggregator/quantum_entangled_singularity");

        // 种子
        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.RESONATING_SEED, 32, 51200)
                .require(AECSTags.Items.DUST_RESONATING, 16)
                .require(ConventionTags.FLUIX_DUST, 16)
                .require(ConventionTags.SKY_STONE_DUST, 16)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.CERTUS_QUARTZ_SEED, 32, 51200)
                .require(AEItems.CERTUS_QUARTZ_DUST, 8)
                .require(Blocks.SAND, 32)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.FLUIX_CRYSTAL_SEED, 32, 51200)
                .require(AEItems.FLUIX_DUST, 8)
                .require(Blocks.SAND, 32)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.NETHER_QUARTZ_SEED, 32, 51200)
                .require(AECSTags.Items.DUST_QUARTZ, 8)
                .require(Blocks.SAND, 32)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.ENDER_QUARTZ_SEED, 32, 51200)
                .require(AECSTags.Items.DUST_QUARTZ, 8)
                .require(ConventionTags.ENDER_PEARL_DUST, 8)
                .require(Blocks.END_STONE, 16)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.METEOR_SEED, 32, 51200)
                .require(ConventionTags.SKY_STONE_DUST, 8)
                .require(ConventionTags.CERTUS_QUARTZ_DUST, 8)
                .require(Blocks.GRAVEL, 16)
                .unlockedBy(getHasName(Blocks.GRAVEL), has(Blocks.GRAVEL))
                .save(recipeOutput);

        // 扩展接口系列
        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.EX_ENDER_INTERFACE_BLOCK.toStack(), 16000)
                .require(AECSBlocks.ENDER_INTERFACE_BLOCK, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 2)
                .require(AEItems.CAPACITY_CARD, 3)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.EX_RESONATING_PATTERN_PROVIDER_BLOCK.toStack(), 16000)
                .require(AECSBlocks.RESONATING_PATTERN_PROVIDER_BLOCK, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 2)
                .require(AEItems.CAPACITY_CARD, 3)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.EX_INTEGRATED_INTERFACE_BLOCK.toStack(), 16000)
                .require(AECSBlocks.INTEGRATED_INTERFACE_BLOCK, 1)
                .require(AECSItems.RESONATING_PROCESSOR, 2)
                .require(AEItems.CAPACITY_CARD, 3)
                .save(recipeOutput);

        // ME量子接口
        CrystalAggregatorRecipeBuilder.aggregating(AECSBlocks.QUANTUM_INTERFACE_BLOCK.toStack(), 16000)
                .require(AECSItems.RESONATING_PROCESSOR, 1)
                .require(AECSBlocks.PURE_QUANTUM_CRYSTAL_BLOCK, 1)
                .require(AECSBlocks.EX_INTEGRATED_INTERFACE_BLOCK, 1)
                .save(recipeOutput);

        // 处理器聚合配方
        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.RESONATING_PROCESSOR, 32, 51200)
                .require(AECSItems.RESONATING_CIRCUIT_PRINT, 32)
                .require(ConventionTags.SKY_STONE_DUST, 32)
                .require(AEItems.SILICON_PRINT, 32)
                .save(recipeOutput);
        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.SIMPLE_PROCESSOR, 32, 51200)
                .require(AECSItems.SIMPLE_CIRCUIT_PRINT, 32)
                .require(Tags.Items.DUSTS_REDSTONE, 32)
                .require(AEItems.SILICON_PRINT, 32)
                .save(recipeOutput);
        CrystalAggregatorRecipeBuilder.aggregating(AEItems.LOGIC_PROCESSOR, 32, 51200)
                .require(AEItems.LOGIC_PROCESSOR_PRINT, 32)
                .require(Tags.Items.DUSTS_REDSTONE, 32)
                .require(AEItems.SILICON_PRINT, 32)
                .save(recipeOutput);
        CrystalAggregatorRecipeBuilder.aggregating(AEItems.CALCULATION_PROCESSOR, 32, 51200)
                .require(AEItems.CALCULATION_PROCESSOR_PRINT, 32)
                .require(Tags.Items.DUSTS_REDSTONE, 32)
                .require(AEItems.SILICON_PRINT, 32)
                .save(recipeOutput);
        CrystalAggregatorRecipeBuilder.aggregating(AEItems.ENGINEERING_PROCESSOR, 32, 51200)
                .require(AEItems.ENGINEERING_PROCESSOR_PRINT, 32)
                .require(Tags.Items.DUSTS_REDSTONE, 32)
                .require(AEItems.SILICON_PRINT, 32)
                .save(recipeOutput);

        // 其他配方
        CrystalAggregatorRecipeBuilder.aggregating(AEItems.CERTUS_QUARTZ_CRYSTAL_CHARGED, 32, 51200)
                .require(AECSTags.Items.PURE_CERTUS_QUARTZ_CRYSTAL, 16)
                .require(AEItems.CERTUS_QUARTZ_CRYSTAL, 16)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AEItems.FLUIX_CRYSTAL, 32, 51200)
                .require(AEItems.CERTUS_QUARTZ_CRYSTAL, 8)
                .require(Tags.Items.DUSTS_REDSTONE, 8)
                .require(Tags.Items.GEMS_QUARTZ, 8)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AECSItems.RESONATING_DUST, 32, 51200)
                .require(AECSTags.Items.GEM_SKY_STONE_CRYSTAL, 32)
                .require(Tags.Items.STORAGE_BLOCKS_REDSTONE, 32)
                .require(AECSTags.Items.GEM_ENDER_QUARTZ, 32)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(Blocks.END_STONE, 64, 51200)
                .require(ConventionTags.ENDER_PEARL_DUST, 16)
                .require(Blocks.SAND, 32)
                .require(Blocks.COBBLESTONE, 32)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AEBlocks.FLAWLESS_BUDDING_QUARTZ, 1, 80000)
                .require(AECSItems.CERTUS_QUARTZ_SEED, 6)
                .require(AECSTags.Items.PURE_RESONATING_CRYSTAL, 6)
                .require(AEBlocks.FLAWED_BUDDING_QUARTZ, 6)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AEBlocks.MYSTERIOUS_CUBE, 1, 16000)
                .require(AEBlocks.NOT_SO_MYSTERIOUS_CUBE, 1)
                .require(AECSTags.Items.DUST_RESONATING, 4)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AEItems.SINGULARITY, 1, 320000)
                .require(AEItems.MATTER_BALL, 32)
                .require(AEItems.FLUIX_PEARL, 1)
                .require(AECSTags.Items.DUST_RESONATING, 1)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(AEItems.FLUIX_PEARL, 1, 16000)
                .require(Items.ENDER_PEARL, 1)
                .require(ConventionTags.FLUIX_DUST, 4)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(Items.SLIME_BALL, 1, 16000)
                .require(AECSTags.Items.FLOURS, 1)
                .require(Items.LIME_DYE, 1)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(Items.REDSTONE, 9, 14400)
                .require(Tags.Items.DUSTS_REDSTONE, 1)
                .require(Tags.Items.DYES_RED, 1)
                .require(Items.SUGAR, 8)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(Items.GUNPOWDER, 9, 14400)
                .require(Tags.Items.GUNPOWDERS, 1)
                .require(Tags.Items.DYES_GRAY, 1)
                .require(Items.SUGAR, 8)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(Items.GLOWSTONE_DUST, 9, 14400)
                .require(Tags.Items.DUSTS_GLOWSTONE, 1)
                .require(Tags.Items.DYES_ORANGE, 1)
                .require(Items.SUGAR, 8)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(Blocks.CRYING_OBSIDIAN, 1, 16000)
                .require(Blocks.OBSIDIAN, 1)
                .require(Items.AMETHYST_SHARD, 1)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(Items.GLOW_INK_SAC, 1, 16000)
                .require(Tags.Items.DUSTS_GLOWSTONE, 1)
                .require(Items.INK_SAC, 1)
                .save(recipeOutput);

        CrystalAggregatorRecipeBuilder.aggregating(Blocks.BELL, 1, 16000)
                .require(Tags.Items.RODS_WOODEN, 3)
                .require(Tags.Items.INGOTS_GOLD, 4)
                .save(recipeOutput);

        // 附魔书获取
        CrystalAggregatorRecipeBuilder.aggregating(
                enchantedItem(registries, Items.ENCHANTED_BOOK, 1, AECSEnchantments.ENDER_LINK, 1), 64000)
                .require(Items.BOOK, 1)
                .require(AECSTags.Items.STORAGE_BLOCK_PURE_CRYSTAL_ENDER_QUARTZ, 1)
                .require(AEItems.SINGULARITY, 1)
                .save(recipeOutput, "aggregator/enchanted_book_of_ender_link");
    }

    private static void addMotherRockRecipe(RecipeOutput recipeOutput, ItemLike motherRock,
                                            ItemLike pureCrystal, ItemLike seed, ItemLike crystalBlock) {
        CrystalAggregatorRecipeBuilder.factoryAggregating(new ItemStack(motherRock), 16000)
                .require(AECSItems.RESONATING_ENTANGLEMENT_CORE, 64)
                .require(AECSItems.CRYSTAL_GROWTH_CORE, 64)
                .require(pureCrystal, 128)
                .require(seed, 128)
                .require(crystalBlock, 128)
                .require(AECSBlocks.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE, 1)
                .save(recipeOutput);
    }
}
