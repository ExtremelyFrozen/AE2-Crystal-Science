package io.github.lounode.ae2cs.common.item.upgrades;

import io.github.lounode.ae2cs.api.util.BlockDefinitionSupplier;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.init.AECSParts;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEParts;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import org.jetbrains.annotations.NotNull;

import java.util.List;

public class IntegratedInterfaceUpgradeItem extends UpgradeItem {

    public IntegratedInterfaceUpgradeItem(Properties properties) {
        super(properties);

        registerBlockReplaceInfo(BlockDefinitionSupplier.of(AEBlocks.INTERFACE), AECSBlocks.INTEGRATED_INTERFACE_BLOCK);
        registerBlockReplaceInfo(BlockDefinitionSupplier.of(AEBlocks.PATTERN_PROVIDER), AECSBlocks.INTEGRATED_INTERFACE_BLOCK);
        registerPartReplaceInfo(AEParts.INTERFACE, AECSParts.INTEGRATE_INTERFACE_PART);
        registerPartReplaceInfo(AEParts.PATTERN_PROVIDER, AECSParts.INTEGRATE_INTERFACE_PART);
    }

    @Override
    public void appendHoverText(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay tooltipDisplay, java.util.function.Consumer<Component> tooltipOutput, net.minecraft.world.item.TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipDisplay, tooltipOutput, tooltipFlag);

        tooltipOutput.accept(Component.translatable("ae2cs.item.integrated_interface_upgrade.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
