package io.github.lounode.ae2cs.client.gui;

import io.github.lounode.ae2cs.client.gui.icon.AdaptedAE2Icon;
import io.github.lounode.ae2cs.client.gui.icon.IButtonIcon;
import io.github.lounode.ae2cs.client.gui.widgets.AECSIconButton;
import io.github.lounode.ae2cs.common.menu.QuantumInterfaceMenu;

import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.stacks.GenericStack;
import appeng.util.Icon;
import appeng.client.gui.implementations.UpgradeableScreen;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.widgets.IconButton;
import appeng.client.gui.widgets.ServerSettingToggleButton;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.core.definitions.AEItems;
import appeng.core.localization.ButtonToolTips;
import appeng.menu.SlotSemantics;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * ME 量子接口界面：使用扩展集成接口的分页布局，去掉样板槽部分，并保留长整型数量显示与提示。
 */
public class QuantumInterfaceScreen extends UpgradeableScreen<QuantumInterfaceMenu> {

    private final SettingToggleButton<FuzzyMode> fuzzyMode;
    private final List<Button> amountButtons = new ArrayList<>();

    private final AECSIconButton nextPageButton;
    private final AECSIconButton prevPageButton;

    public QuantumInterfaceScreen(QuantumInterfaceMenu menu, Inventory inv, Component title, ScreenStyle style) {
        super(menu, inv, title, style);

        this.fuzzyMode = new ServerSettingToggleButton<>(Settings.FUZZY_MODE, FuzzyMode.IGNORE_ALL);
        this.addToLeftToolbar(this.fuzzyMode);

        nextPageButton = new AECSIconButton(button -> menu.onTogglePageButton(1)) {

            @Override
            protected @NotNull IButtonIcon getIcon() {
                return AdaptedAE2Icon.ARROW_RIGHT;
            }
        };
        nextPageButton.setMessage(Component.translatable("ae2cs.menu.button.next_page"));
        this.addToLeftToolbar(nextPageButton);

        prevPageButton = new AECSIconButton(button -> menu.onTogglePageButton(-1)) {

            @Override
            protected @NotNull IButtonIcon getIcon() {
                return AdaptedAE2Icon.ARROW_LEFT;
            }
        };
        prevPageButton.setMessage(Component.translatable("ae2cs.menu.button.prev_page"));
        this.addToLeftToolbar(prevPageButton);

        widgets.addOpenPriorityButton();

        List<Slot> configSlots = menu.getSlots(SlotSemantics.CONFIG);
        for (int i = 0; i < configSlots.size(); i++) {
            SetAmountButton button = new SetAmountButton(btn -> {
                int idx = amountButtons.indexOf(btn);
                Slot configSlot = configSlots.get(idx);
                menu.openSetAmountMenu(configSlot.getSlotIndex());
            });
            button.setDisableBackground(true);
            button.setMessage(ButtonToolTips.InterfaceSetStockAmount.text());
            widgets.add("amtButton" + (1 + i), button);
            amountButtons.add(button);
        }
    }

    @Override
    protected void renderSlotContents(GuiGraphicsExtractor graphics, ItemStack stack, Slot slot, String countString) {
        if (EnhancedSlotRenderer.renderWrappedStack(graphics, font, slot, stack)) {
            return;
        }
        super.renderSlotContents(graphics, stack, slot, countString);
    }

    @Override
    public void drawFG(GuiGraphicsExtractor graphics, int offsetX, int offsetY, int mouseX, int mouseY) {
        super.drawFG(graphics, offsetX, offsetY, mouseX, mouseY);
        if (menu.pageSize > 1) {
            Component pageText = Component.translatable("gui.ae2cs.page_indicator",
                    menu.pageIndex + 1, menu.pageSize);
            graphics.text(font, pageText, 8, 17, 4210752, false);
        }
    }

    @Override
    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        List<Component> tooltip = new ArrayList<>(super.getTooltipFromContainerItem(stack));
        if (hoveredSlot != null && isAmountSlot(hoveredSlot)) {
            long amount = getDisplayedAmount(stack);
            if (amount > 0) {
                tooltip.add(Component.translatable("gui.ae2cs.quantity", Long.toString(amount))
                        .withStyle(ChatFormatting.GRAY));
            }
        }
        return tooltip;
    }

    private boolean isAmountSlot(Slot slot) {
        for (Slot configSlot : menu.getSlots(SlotSemantics.CONFIG)) {
            if (configSlot == slot) {
                return true;
            }
        }
        for (Slot storageSlot : menu.getSlots(SlotSemantics.STORAGE)) {
            if (storageSlot == slot) {
                return true;
            }
        }
        return false;
    }

    private static long getDisplayedAmount(ItemStack stack) {
        GenericStack genericStack = GenericStack.fromItemStack(stack);
        if (genericStack != null) {
            return genericStack.amount();
        }
        return stack.getCount();
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        this.fuzzyMode.set(menu.getFuzzyMode());
        this.fuzzyMode.setVisibility(menu.hasUpgrade(AEItems.FUZZY_CARD));

        this.prevPageButton.setVisibility(menu.pageSize > 1 && menu.pageIndex != 0);
        this.nextPageButton.setVisibility(menu.pageSize > 1 && menu.pageIndex != menu.pageSize - 1);

        int activeStart = menu.pageIndex * 9;
        int activeEnd = activeStart + 9;
        var configSlots = menu.getSlots(SlotSemantics.CONFIG);
        for (int i = 0; i < amountButtons.size(); i++) {
            var button = amountButtons.get(i);
            var item = configSlots.get(i).getItem();
            button.visible = i >= activeStart && i < activeEnd && !item.isEmpty();
        }
    }

    private static class SetAmountButton extends IconButton {

        public SetAmountButton(OnPress onPress) {
            super(onPress);
        }

        @Override
        protected Icon getIcon() {
            return isHoveredOrFocused() ? Icon.COG : Icon.COG_DISABLED;
        }
    }
}
