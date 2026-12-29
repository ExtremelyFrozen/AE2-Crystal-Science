package io.github.lounode.ae2cs.integration.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public final class EnderEmitterDataProviderServerDataProvider implements IServerDataProvider<BlockAccessor> {

    public static final EnderEmitterDataProviderServerDataProvider INSTANCE = new EnderEmitterDataProviderServerDataProvider();

    private EnderEmitterDataProviderServerDataProvider() {}

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        EnderEmitterDataProvider.INSTANCE.appendServerData(data, accessor);
    }

    @Override
    public Identifier getUid() {
        return EnderEmitterDataProvider.INSTANCE.getUid();
    }
}