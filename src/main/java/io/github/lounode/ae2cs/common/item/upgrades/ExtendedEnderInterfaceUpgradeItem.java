package io.github.lounode.ae2cs.common.item.upgrades;

import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.init.AECSParts;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ExtendedEnderInterfaceUpgradeItem extends UpgradeItem {

    public ExtendedEnderInterfaceUpgradeItem(Properties properties) {
        super(properties);

        registerBlockReplaceInfo(AECSBlocks.ENDER_INTERFACE_BLOCK, AECSBlocks.EX_ENDER_INTERFACE_BLOCK);
        registerPartReplaceInfo(AECSParts.ENDER_INTERFACE_PART, AECSParts.EX_ENDER_INTERFACE_PART);
    }

    @Override
    public void appendHoverText(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay tooltipDisplay, java.util.function.Consumer<Component> tooltipOutput, net.minecraft.world.item.TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipOutput, tooltipFlag);

        tooltipOutput.accept(Component.translatable("ae2cs.item.extended_ender_interface_upgrade.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
