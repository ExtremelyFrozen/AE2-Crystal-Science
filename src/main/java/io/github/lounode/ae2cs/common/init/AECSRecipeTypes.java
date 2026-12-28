package io.github.lounode.ae2cs.common.init;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.api.ids.AECSConstants;
import io.github.lounode.ae2cs.common.recipe.circuit_etcher.CircuitEtcherRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.CrystalAggregatorRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.ResonatingAggregatorFactoryRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_growth.CrystalGrowthRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_infuser.CrystalInfuserRecipe;
import io.github.lounode.ae2cs.common.recipe.crystal_pulverizer.CrystalPulverizerRecipe;
import io.github.lounode.ae2cs.common.recipe.mother_rock_growth.MotherRockGrowthRecipe;
import io.github.lounode.ae2cs.common.recipe.pulse_centrifuge.PulseCentrifugeRecipe;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class AECSRecipeTypes {

    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, AECSConstants.MODID);

    public static final Supplier<RecipeType<CircuitEtcherRecipe>> CIRCUIT_ETCHER = RECIPE_TYPES.register("circuit_etcher_recipe",
            () -> RecipeType.simple(AE2CrystalScience.makeId("circuit_etcher_recipe")));

    public static final Supplier<RecipeType<CrystalAggregatorRecipe>> CRYSTAL_AGGREGATOR = RECIPE_TYPES.register("crystal_aggregator_recipe",
            () -> RecipeType.simple(AE2CrystalScience.makeId("crystal_aggregator_recipe")));

    public static final Supplier<RecipeType<ResonatingAggregatorFactoryRecipe>> RESONATING_AGGREGATOR_FACTORY = RECIPE_TYPES.register("resonating_aggregator_factory_recipe",
            () -> RecipeType.simple(AE2CrystalScience.makeId("resonating_aggregator_factory_recipe")));

    public static final Supplier<RecipeType<CrystalPulverizerRecipe>> CRYSTAL_PULVERIZER = RECIPE_TYPES.register("crystal_pulverizer_recipe",
            () -> RecipeType.simple(AE2CrystalScience.makeId("crystal_pulverizer_recipe")));

    public static final Supplier<RecipeType<CrystalInfuserRecipe>> CRYSTAL_INFUSER = RECIPE_TYPES.register("crystal_infuser_recipe",
            () -> RecipeType.simple(AE2CrystalScience.makeId("crystal_infuser_recipe")));

    public static final Supplier<RecipeType<PulseCentrifugeRecipe>> PULSE_CENTRIFUGE = RECIPE_TYPES.register("pulse_centrifuge_recipe",
            () -> RecipeType.simple(AE2CrystalScience.makeId("pulse_centrifuge_recipe")));

    public static final Supplier<RecipeType<CrystalGrowthRecipe>> CRYSTAL_GROWTH = RECIPE_TYPES.register("crystal_growth",
            () -> RecipeType.simple(AE2CrystalScience.makeId("crystal_growth")));

    public static final Supplier<RecipeType<MotherRockGrowthRecipe>> MOTHER_ROCK_GROWTH = RECIPE_TYPES.register("mother_rock_growth",
            () -> RecipeType.simple(AE2CrystalScience.makeId("mother_rock_growth")));

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
    }
}
