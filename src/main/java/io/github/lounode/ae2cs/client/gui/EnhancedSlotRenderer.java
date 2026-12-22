package io.github.lounode.ae2cs.client.gui;

import io.github.lounode.ae2cs.client.compat.ReliableRecountCompat;
import io.github.lounode.ae2cs.util.LargeNumberFormat;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.GenericStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 绘制带有 AE 包装堆叠的槽位：图标由 AEKey 绘制，数量使用本模组的大数格式与 Reliable Recount 字体。
 * 直接替换 AE 自带的 StackSizeRenderer 绘制，避免两套数字叠加。
 */
public final class EnhancedSlotRenderer {

    private EnhancedSlotRenderer() {}

    public static boolean renderWrappedStack(GuiGraphics graphics, Font font, Slot slot, ItemStack stack) {
        GenericStack genericStack = GenericStack.unwrapItemStack(stack);
        if (genericStack == null) {
            return false;
        }

        AEKeyRendering.drawInGui(Minecraft.getInstance(), graphics, slot.x, slot.y, genericStack.what());
        if (genericStack.amount() > 0) {
            drawAmount(graphics, font, slot, LargeNumberFormat.formatStackAmount(genericStack.amount()));
        }
        return true;
    }

    public static void drawAmount(GuiGraphics graphics, Font font, Slot slot, String label) {
        Component labelText = ReliableRecountCompat.styleAmount(label);
        int width = font.width(labelText);
        int lineHeight = ReliableRecountCompat.countLineHeight(font.lineHeight);

        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(slot.x + 16 - width, slot.y + 16 - lineHeight, 200);
        graphics.drawString(font, labelText, 0, 0, 0xFFFFFF, true);
        pose.popPose();
    }
}
