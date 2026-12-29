package io.github.lounode.ae2cs.integration.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public final class MirrorPatternProviderDataProviderServerDataProvider implements IServerDataProvider<BlockAccessor> {

    public static final MirrorPatternProviderDataProviderServerDataProvider INSTANCE = new MirrorPatternProviderDataProviderServerDataProvider();

    private MirrorPatternProviderDataProviderServerDataProvider() {}

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        MirrorPatternProviderDataProvider.INSTANCE.appendServerData(data, accessor);
    }

    @Override
    public Identifier getUid() {
        return MirrorPatternProviderDataProvider.INSTANCE.getUid();
    }
}