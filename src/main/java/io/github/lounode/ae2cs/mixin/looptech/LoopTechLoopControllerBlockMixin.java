package io.github.lounode.ae2cs.mixin.looptech;

import io.github.lounode.ae2cs.api.compat.AECSInjectedControllerBlock;

import appeng.api.networking.IGridNode;
import appeng.api.networking.pathing.ChannelMode;
import appeng.blockentity.networking.ControllerBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * 独立适配 AE2 LoopTech 的循环 ME 控制器。
 * LoopTech 的 LoopControllerChannels.CONTROLLER_CAPACITY 为每个控制器 192，且由集群共享同一个频道池。
 * 通过 AE2 节点的 getMaxChannels() 读取 LoopTech 计算出的集群容量，同时兼容其超算接口的容量翻倍效果。
 */
@Pseudo
@Mixin(targets = "com.example.ae2lightoptimizer.controller.LoopControllerBlock", remap = false)
public abstract class LoopTechLoopControllerBlockMixin implements AECSInjectedControllerBlock {

    @Override
    public boolean ae2cs$providesSharedChannelPool() {
        return true;
    }

    @Override
    public int ae2cs$getSharedChannelPoolCapacity(ChannelMode mode, Level level, BlockPos controllerPos,
                                                  Direction attachedFace) {
        if (level.getBlockEntity(controllerPos) instanceof ControllerBlockEntity controller) {
            IGridNode node = controller.getMainNode().getNode();
            if (node != null) {
                int capacity = node.getMaxChannels();
                if (capacity > 0) {
                    return capacity;
                }
            }
        }
        return 192 * Math.max(0, mode.getCableCapacityFactor());
    }
}
