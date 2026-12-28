package io.github.lounode.ae2cs.common.init;

import io.github.lounode.ae2cs.api.ids.AECSConstants;
import io.github.lounode.ae2cs.common.recipe.QuartzKnifeCraftingRecipe;
import io.github.lounode.ae2cs.common.recipe.ResonatingLinkerClearRecipe;
import io.github.lounode.ae2cs.common.recipe.ResonatingPatternUpgradeRecipe;
import io.github.lounode.ae2cs.common.recipe.WirelessUniversalTerminalCombineRecipe;
import io.github.lounode.ae2cs.common.recipe.circuit_etcher.CircuitEtcherRecipe;
import io.github.lounode.ae2cs.common.recipe.circuit_etcher.CircuitEtcherRecipeSerializer;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.CrystalAggregatorRecipeSerializer;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.ResonatingAggregatorFactoryRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.ResonatingAggregatorFactoryRecipeSerializer;
import io.github.lounode.ae2cs.common.recipe.crystal_growth.CrystalGrowthRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_growth.CrystalGrowthRecipeSerializer;
import io.github.lounode.ae2cs.common.recipe.crystal_infuser.CrystalInfuserRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_infuser.CrystalInfuserRecipeSerializer;
import io.github.lounode.ae2cs.common.recipe.crystal_pulverizer.CrystalPulverizerRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_pulverizer.CrystalPulverizerRecipeSerializer;
import io.github.lounode.ae2cs.common.recipe.mother_rock_growth.MotherRockGrowthRecipe;
import io.github.lounode.ae2cs.common.recipe.mother_rock_growth.MotherRockGrowthRecipeSerializer;
import io.github.lounode.ae2cs.common.recipe.pulse_centrifuge.PulseCentrifugeRecipe;
import io.github.lounode.ae2cs.common.recipe.pulse_centrifuge.PulseCentrifugeRecipeSerializer;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class AECSRecipeSerializers {

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, AECSConstants.MODID);

    public static final Supplier<RecipeSerializer<QuartzKnifeCraftingRecipe>> QUARTZ_KNIFE_CRAFTING = RECIPE_SERIALIZERS.register("quartz_knife_crafting",
            QuartzKnifeCraftingRecipe.Serializer::new);

    public static final Supplier<RecipeSerializer<CircuitEtcherRecipe>> CIRCUIT_ETCHER = RECIPE_SERIALIZERS.register("circuit_etcher_recipe_serializer", CircuitEtcherRecipeSerializer::new);

    public static final Supplier<RecipeSerializer<CrystalAggregatorRecipe>> CRYSTAL_AGGREGATOR = RECIPE_SERIALIZERS.register("crystal_aggregator_recipe_serializer", CrystalAggregatorRecipeSerializer::new);

    public static final Supplier<RecipeSerializer<ResonatingAggregatorFactoryRecipe>> RESONATING_AGGREGATOR_FACTORY = RECIPE_SERIALIZERS.register("resonating_aggregator_factory_recipe_serializer",
            ResonatingAggregatorFactoryRecipeSerializer::new);

    public static final Supplier<RecipeSerializer<CrystalPulverizerRecipe>> CRYSTAL_PULVERIZER = RECIPE_SERIALIZERS.register("crystal_pulverizer_recipe_serializer", CrystalPulverizerRecipeSerializer::new);

    public static final Supplier<RecipeSerializer<CrystalInfuserRecipe>> CRYSTAL_INFUSER = RECIPE_SERIALIZERS.register("crystal_infuser_recipe_serializer", CrystalInfuserRecipeSerializer::new);

    public static final Supplier<RecipeSerializer<PulseCentrifugeRecipe>> PULSE_CENTRIFUGE = RECIPE_SERIALIZERS.register("pulse_centrifuge_recipe_serializer", PulseCentrifugeRecipeSerializer::new);

    public static final Supplier<RecipeSerializer<CrystalGrowthRecipe>> CRYSTAL_GROWTH = RECIPE_SERIALIZERS.register("crystal_growth", CrystalGrowthRecipeSerializer::new);

    public static final Supplier<RecipeSerializer<MotherRockGrowthRecipe>> MOTHER_ROCK_GROWTH = RECIPE_SERIALIZERS.register("mother_rock_growth", MotherRockGrowthRecipeSerializer::new);

    public static final Supplier<RecipeSerializer<ResonatingPatternUpgradeRecipe>> RESONATING_PATTERN_UPGRADE = RECIPE_SERIALIZERS.register("resonating_pattern_upgrade", () -> new SimpleCraftingRecipeSerializer<>(ResonatingPatternUpgradeRecipe::new));

    public static final Supplier<RecipeSerializer<ResonatingLinkerClearRecipe>> RESONATING_LINKER_CLEAR = RECIPE_SERIALIZERS.register("resonating_linker_clear", () -> new SimpleCraftingRecipeSerializer<>(ResonatingLinkerClearRecipe::new));

    public static final Supplier<RecipeSerializer<WirelessUniversalTerminalCombineRecipe>> WIRELESS_UNIVERSAL_TERMINAL_COMBINE = RECIPE_SERIALIZERS.register("wireless_universal_terminal_combine", () -> new SimpleCraftingRecipeSerializer<>(WirelessUniversalTerminalCombineRecipe::new));

    public static void register(IEventBus modEventBus) {
        RECIPE_SERIALIZERS.register(modEventBus);
    }
}
