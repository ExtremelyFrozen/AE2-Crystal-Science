package io.github.lounode.ae2cs.integration.jade;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;

import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;

public final class ChargedResonatingGeneratorDataProviderServerDataProvider implements IServerDataProvider<BlockAccessor> {

    public static final ChargedResonatingGeneratorDataProviderServerDataProvider INSTANCE = new ChargedResonatingGeneratorDataProviderServerDataProvider();

    private ChargedResonatingGeneratorDataProviderServerDataProvider() {}

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        ChargedResonatingGeneratorDataProvider.INSTANCE.appendServerData(data, accessor);
    }

    @Override
    public Identifier getUid() {
        return ChargedResonatingGeneratorDataProvider.INSTANCE.getUid();
    }
}