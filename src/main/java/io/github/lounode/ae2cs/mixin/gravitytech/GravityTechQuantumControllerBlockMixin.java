package io.github.lounode.ae2cs.mixin.gravitytech;

import io.github.lounode.ae2cs.api.compat.AECSInjectedControllerBlock;

import appeng.api.networking.pathing.ChannelMode;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * 独立适配 AE2 Gravity Tech 的量子控制器。
 * QuantumControllerBlock 继承自 ControllerBlock，但原版方块比较无法识别，因此通过注入标记接口计入相邻控制器面。
 * Gravity Tech 的 QuantumChannels.PER_FACE 为 32，与原版致密面容量一致，并受 AE2 频道模式倍率影响。
 */
@Pseudo
@Mixin(targets = "com.lumina.ae2_gvt.quantum.QuantumControllerBlock", remap = false)
public abstract class GravityTechQuantumControllerBlockMixin implements AECSInjectedControllerBlock {

    @Override
    public int ae2cs$getControllerChannelContribution(ChannelMode mode) {
        return 32 * mode.getCableCapacityFactor();
    }
}
