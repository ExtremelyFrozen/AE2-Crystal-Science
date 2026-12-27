package io.github.lounode.ae2cs.integration.growthaccelerator;

import appeng.core.definitions.AEBlocks;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.Map;

/**
 * Computes the growth value contributed by an adjacent growth accelerator block.
 * <p>
 * External accelerators are matched by block id so this mod has no compile-time or runtime
 * dependency on them. Directional accelerators are intentionally omitted: they only target
 * budding blocks (mother rock), while the crystal growth chamber processes items directly.
 */
public final class GrowthAcceleratorCompat {

    private static final int AE2_GROWTH_ACCELERATOR_VALUE = 1;

    private static final ResourceLocation BOOSTED_GROWTH_ACCELERATOR = ResourceLocation.fromNamespaceAndPath(
            "growthacceleratortiers", "boosted_growth_accelerator");

    private static final Map<ResourceLocation, Integer> EXTERNAL_GROWTH_VALUES = Map.ofEntries(
            Map.entry(ResourceLocation.fromNamespaceAndPath("ae2growthtiers", "advanced_growth_accelerator"), 2),
            Map.entry(ResourceLocation.fromNamespaceAndPath("ae2growthtiers", "elite_growth_accelerator"), 4),
            Map.entry(ResourceLocation.fromNamespaceAndPath("ae2growthtiers", "ultimate_growth_accelerator"), 8),
            Map.entry(ResourceLocation.fromNamespaceAndPath("ae2growthtiers", "quantum_growth_accelerator"), 16),
            Map.entry(ResourceLocation.fromNamespaceAndPath("growthacceleratortiers", "cranked_growth_accelerator"), 8),
            Map.entry(BOOSTED_GROWTH_ACCELERATOR, 8));

    private GrowthAcceleratorCompat() {}

    /**
     * Returns the growth value this state contributes when adjacent to the crystal growth chamber.
     * Unknown blocks, including the directional growth accelerator, contribute zero.
     */
    public static int growthValue(BlockState state) {
        if (state.getBlock() == AEBlocks.GROWTH_ACCELERATOR.block()) {
            return AE2_GROWTH_ACCELERATOR_VALUE;
        }
        int value = EXTERNAL_GROWTH_VALUES.getOrDefault(BuiltInRegistries.BLOCK.getKey(state.getBlock()), 0);
        return isConflicted(state) ? 0 : value;
    }

    /**
     * Growth Accelerator Tiers marks mutually conflicting boosted/directional accelerators with
     * a {@code conflicted} block state and pauses them. Such accelerators contribute nothing.
     */
    private static boolean isConflicted(BlockState state) {
        for (var property : state.getProperties()) {
            if ("conflicted".equals(property.getName()) && property instanceof BooleanProperty conflictedProperty && state.getValue(conflictedProperty)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Boosted accelerators conflict with each other when they share the same target, so only
     * one adjacent boosted accelerator may contribute to a single crystal growth chamber.
     */
    public static boolean isSinglePerTarget(BlockState state) {
        return BOOSTED_GROWTH_ACCELERATOR.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }
}
