package io.github.lounode.ae2cs.api.compat;

import appeng.api.networking.pathing.ChannelMode;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * 由各 mod 独立的 Mixin 注入到目标控制器方块上，用于声明该控制器每个相邻面可提供的频道贡献。
 * 未注入该接口的方块仍按原版控制器逻辑处理。
 */
public interface AECSInjectedControllerBlock {

    default int ae2cs$getControllerChannelContribution(ChannelMode mode) {
        return 32 * mode.getCableCapacityFactor();
    }

    /**
     * 控制器以整个网络共享频道池提供容量时返回 true。
     * 此时广播装置取共享池容量，而不是按相邻面重复累加。
     */
    default boolean ae2cs$providesSharedChannelPool() {
        return false;
    }

    /**
     * 获取该相邻控制器共享池的容量；返回负数表示当前方块面没有可用的频道池。
     *
     * @param attachedFace 相邻方块朝向广播装置的侧面
     */
    default int ae2cs$getSharedChannelPoolCapacity(ChannelMode mode, Level level, BlockPos controllerPos,
                                                   Direction attachedFace) {
        return ae2cs$getControllerChannelContribution(mode);
    }
}
