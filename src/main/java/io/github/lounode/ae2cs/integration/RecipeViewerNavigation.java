package io.github.lounode.ae2cs.integration;

import io.github.lounode.ae2cs.integration.jei.JeiPlugin;

import net.neoforged.fml.ModList;

public final class RecipeViewerNavigation {

    private RecipeViewerNavigation() {}

    public static void show(MachineCategory category) {
        if (ModList.get().isLoaded("jei")) {
            JeiPlugin.showRecipes(category);
        }
    }

    public enum MachineCategory {
        CIRCUIT_ETCHER,
        CRYSTAL_AGGREGATOR,
        RESONATING_AGGREGATOR_FACTORY,
        CRYSTAL_PULVERIZER,
        CRYSTAL_INFUSER,
        PULSE_CENTRIFUGE,
        ENTROPY_REACTION
    }
}