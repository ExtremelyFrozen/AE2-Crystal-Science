package io.github.lounode.ae2cs.integration.jade;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.common.block.entity.ChargedResonatingGeneratorBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Shows AE2's suppressed status for the charged resonating generator when another passive
 * generator in the same network suppresses it.
 */
public final class ChargedResonatingGeneratorDataProvider
                                                          implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

    public static final ChargedResonatingGeneratorDataProvider INSTANCE = new ChargedResonatingGeneratorDataProvider();

    private static final String SUPPRESSED = "suppressed";
    private static final ResourceLocation UID = AE2CrystalScience.makeId("charged_resonating_generator");

    private ChargedResonatingGeneratorDataProvider() {}

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (!(accessor.getBlockEntity() instanceof ChargedResonatingGeneratorBlockEntity generator)) {
            return;
        }

        data.putBoolean(SUPPRESSED, generator.isSuppressed());
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (data == null || !data.getBoolean(SUPPRESSED)) {
            return;
        }

        tooltip.add(Component.translatable("waila.ae2.Suppressed").withStyle(ChatFormatting.RED));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
