package io.github.lounode.ae2cs.client.eventlistener;

import io.github.lounode.ae2cs.api.ids.AECSConstants;
import io.github.lounode.ae2cs.common.item.MirrorLinkerItem;
import io.github.lounode.ae2cs.network.c2s.MirrorLinkerBatchApplyPacket;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = AECSConstants.MODID, value = Dist.CLIENT)
public class MirrorLinkerListener {

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!Minecraft.getInstance().hasControlDown()) {
            return;
        }

        if (!(event.getItemStack().getItem() instanceof MirrorLinkerItem)) {
            return;
        }

        if (event.getEntity().isShiftKeyDown()) {
            return;
        }

        event.setUseBlock(TriState.FALSE);
        event.setUseItem(TriState.FALSE);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        ClientPacketDistributor.sendToServer(new MirrorLinkerBatchApplyPacket(event.getPos(),
                event.getHand() == InteractionHand.MAIN_HAND,
                event.getHitVec().getLocation().x,
                event.getHitVec().getLocation().y,
                event.getHitVec().getLocation().z));
    }
}
