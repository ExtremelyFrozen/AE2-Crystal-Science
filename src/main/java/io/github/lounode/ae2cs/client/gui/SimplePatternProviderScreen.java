package io.github.lounode.ae2cs.client.gui;

import appeng.client.gui.implementations.PatternProviderScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.menu.implementations.PatternProviderMenu;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 简易样板供应器界面：缓存槽中的大数堆叠使用本模组绘制并适配 Reliable Recount。
 */
public class SimplePatternProviderScreen extends PatternProviderScreen<PatternProviderMenu> {

    public SimplePatternProviderScreen(PatternProviderMenu menu, Inventory playerInventory, Component title,
                                       ScreenStyle style) {
        super(menu, playerInventory, title, style);
    }

    @Override
    protected void renderSlotContents(GuiGraphicsExtractor graphics, ItemStack stack, Slot slot, String countString) {
        if (EnhancedSlotRenderer.renderWrappedStack(graphics, font, slot, stack)) {
            return;
        }
        super.renderSlotContents(graphics, stack, slot, countString);
    }
}
