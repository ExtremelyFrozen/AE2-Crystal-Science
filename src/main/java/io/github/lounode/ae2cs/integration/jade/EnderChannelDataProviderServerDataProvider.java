package io.github.lounode.ae2cs.integration.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public final class EnderChannelDataProviderServerDataProvider implements IServerDataProvider<BlockAccessor> {

    public static final EnderChannelDataProviderServerDataProvider INSTANCE = new EnderChannelDataProviderServerDataProvider();

    private EnderChannelDataProviderServerDataProvider() {}

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        EnderChannelDataProvider.INSTANCE.appendServerData(data, accessor);
    }

    @Override
    public Identifier getUid() {
        return EnderChannelDataProvider.INSTANCE.getUid();
    }
}