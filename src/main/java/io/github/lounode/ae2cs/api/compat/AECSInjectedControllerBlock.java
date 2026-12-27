package io.github.lounode.ae2cs.api.compat;

import appeng.api.networking.pathing.ChannelMode;

/**
 * 由各 mod 独立的 Mixin 注入到目标控制器方块上，用于声明该控制器每个相邻面可提供的频道贡献。
 * 未注入该接口的方块仍按原版控制器逻辑处理。
 */
public interface AECSInjectedControllerBlock {

    default int ae2cs$getControllerChannelContribution(ChannelMode mode) {
        return 32 * mode.getCableCapacityFactor();
    }
}
