package io.github.lounode.ae2cs.common.block;

import io.github.lounode.ae2cs.common.init.AECSBlocks;

import appeng.block.crafting.PatternProviderBlock;

import net.minecraft.world.level.block.state.BlockBehaviour;

public class MirrorPatternProviderBlock extends PatternProviderBlock {

    public MirrorPatternProviderBlock() {
        super(AECSBlocks.defaultProps());
    }
}