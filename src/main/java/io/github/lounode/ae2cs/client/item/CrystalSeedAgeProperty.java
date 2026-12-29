package io.github.lounode.ae2cs.client.item;

import io.github.lounode.ae2cs.common.recipe.crystal_growth.CrystalGrowthRules;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;

import com.mojang.serialization.MapCodec;
import org.jspecify.annotations.Nullable;

public class CrystalSeedAgeProperty implements RangeSelectItemModelProperty {

    public static final MapCodec<CrystalSeedAgeProperty> MAP_CODEC = MapCodec.unit(CrystalSeedAgeProperty::new);

    @Override
    public float get(ItemStack stack, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        return CrystalGrowthRules.getProgress(level, stack);
    }

    @Override
    public MapCodec<CrystalSeedAgeProperty> type() {
        return MAP_CODEC;
    }
}