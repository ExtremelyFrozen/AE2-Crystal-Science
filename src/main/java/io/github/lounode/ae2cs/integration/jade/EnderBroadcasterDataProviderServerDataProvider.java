package io.github.lounode.ae2cs.integration.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public final class EnderBroadcasterDataProviderServerDataProvider implements IServerDataProvider<BlockAccessor> {

    public static final EnderBroadcasterDataProviderServerDataProvider INSTANCE = new EnderBroadcasterDataProviderServerDataProvider();

    private EnderBroadcasterDataProviderServerDataProvider() {}

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        EnderBroadcasterDataProvider.INSTANCE.appendServerData(data, accessor);
    }

    @Override
    public Identifier getUid() {
        return EnderBroadcasterDataProvider.INSTANCE.getUid();
    }
}