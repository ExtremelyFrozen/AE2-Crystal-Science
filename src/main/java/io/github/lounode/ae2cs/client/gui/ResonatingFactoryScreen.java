package io.github.lounode.ae2cs.client.gui;

import io.github.lounode.ae2cs.client.compat.ReliableRecountCompat;
import io.github.lounode.ae2cs.common.menu.ResonatingFactoryMenu;
import io.github.lounode.ae2cs.common.menu.slot.ResonatingStackingSlot;
import io.github.lounode.ae2cs.util.LargeNumberFormat;

import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Factory screens with compact counts for enlarged machine stacks. */
public class ResonatingFactoryScreen<T extends ResonatingFactoryMenu<?>> extends UpgradeableScreen<T> {

    protected ResonatingFactoryScreen(T menu, Inventory inventory, Component title, ScreenStyle style) {
        super(menu, inventory, title, style);
    }

    @Override
    protected void renderSlotContents(GuiGraphicsExtractor graphics, ItemStack stack, Slot slot, String countString) {
        if (!(slot instanceof ResonatingStackingSlot) || countString != null || stack.getCount() < 100) {
            super.renderSlotContents(graphics, stack, slot, countString);
            return;
        }

        String label = LargeNumberFormat.formatStackAmount(stack.getCount());
        Component labelText = ReliableRecountCompat.styleAmount(label);
        super.renderSlotContents(graphics, stack, slot, "");
        int width = font.width(labelText);
        int lineHeight = ReliableRecountCompat.countLineHeight(font.lineHeight);
        graphics.text(font, labelText, slot.x + 16 - width, slot.y + 16 - lineHeight, 0xFFFFFF, true);
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        var tooltip = super.getTooltipFromContainerItem(stack);
        if (!(hoveredSlot instanceof ResonatingStackingSlot) || stack.getCount() < 100) return tooltip;
        var lines = new ArrayList<>(tooltip);
        lines.add(Component.translatable("ae2cs.gui.resonating_factory.stack_count", stack.getCount())
                .withStyle(ChatFormatting.GRAY));
        return lines;
    }
}
