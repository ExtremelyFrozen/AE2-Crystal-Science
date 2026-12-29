package io.github.lounode.ae2cs.integration.jade;

import io.github.lounode.ae2cs.common.block.ChargedResonatingGeneratorBlock;
import io.github.lounode.ae2cs.common.block.EnderBroadcasterBlock;
import io.github.lounode.ae2cs.common.block.EnderEmitterBlock;
import io.github.lounode.ae2cs.common.block.MirrorPatternProviderBlock;
import io.github.lounode.ae2cs.common.block.entity.ChargedResonatingGeneratorBlockEntity;
import io.github.lounode.ae2cs.common.block.entity.EnderBroadcasterBlockEntity;
import io.github.lounode.ae2cs.common.block.entity.MirrorPatternProviderBlockEntity;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class AECSJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(EnderEmitterDataProviderServerDataProvider.INSTANCE, EnderEmitterBlock.class);
        registration.registerBlockDataProvider(EnderBroadcasterDataProviderServerDataProvider.INSTANCE, EnderBroadcasterBlockEntity.class);
        registration.registerBlockDataProvider(MirrorPatternProviderDataProviderServerDataProvider.INSTANCE, MirrorPatternProviderBlockEntity.class);
        registration.registerBlockDataProvider(ChargedResonatingGeneratorDataProviderServerDataProvider.INSTANCE, ChargedResonatingGeneratorBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(EnderEmitterDataProvider.INSTANCE, EnderEmitterBlock.class);
        registration.registerBlockComponent(EnderBroadcasterDataProvider.INSTANCE, EnderBroadcasterBlock.class);
        registration.registerBlockComponent(MirrorPatternProviderDataProvider.INSTANCE, MirrorPatternProviderBlock.class);
        registration.registerBlockComponent(ChargedResonatingGeneratorDataProvider.INSTANCE, ChargedResonatingGeneratorBlock.class);
    }
}
