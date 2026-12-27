package io.github.lounode.ae2cs.mixin.looptech;

import io.github.lounode.ae2cs.api.compat.AECSInjectedControllerBlock;

import appeng.api.networking.IGridNode;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.pathing.ChannelMode;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * 独立适配 AE2 LoopTech 的循环集成中枢外壳。
 * 中枢外壳通过 HubNetwork 暴露共享频道池插座；读取该插座的节点容量可直接得到中枢当前共享池总量。
 */
@Pseudo
@Mixin(targets = "com.example.ae2lightoptimizer.hub.HubBlock", remap = false)
public abstract class LoopTechHubBlockMixin implements AECSInjectedControllerBlock {

    @Override
    public boolean ae2cs$providesSharedChannelPool() {
        return true;
    }

    @Override
    public int ae2cs$getSharedChannelPoolCapacity(ChannelMode mode, Level level, BlockPos controllerPos,
                                                  Direction attachedFace) {
        if (level.getBlockEntity(controllerPos) instanceof IInWorldGridNodeHost host) {
            IGridNode node = host.getGridNode(attachedFace);
            if (node != null) {
                int capacity = node.getMaxChannels();
                if (capacity > 0) {
                    return capacity;
                }
            }
        }
        return -1;
    }
}
