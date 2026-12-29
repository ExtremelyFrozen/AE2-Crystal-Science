package io.github.lounode.ae2cs.common.menu;

import io.github.lounode.ae2cs.common.init.AECSMenus;

import appeng.helpers.InterfaceLogicHost;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.SlotSemantics;
import appeng.menu.implementations.InterfaceMenu;
import appeng.menu.slot.AppEngSlot;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.List;

/**
 * ME 量子接口菜单：使用与扩展集成接口一致的四页槽位布局，并在数量设置子界面中使用支持长整型数量的版本。
 */
public class QuantumInterfaceMenu extends InterfaceMenu {

    private static final ClientActionKey<Integer> OPEN_SET_AMOUNT_ACTION = new ClientActionKey<>("quantum_open_set_amount");

    public final int pageSize = 4;
    public int pageIndex = 0;

    public QuantumInterfaceMenu(int id, Inventory ip, InterfaceLogicHost host) {
        super(AECSMenus.QUANTUM_INTERFACE_MENU.get(), id, ip, host);

        registerClientAction(OPEN_SET_AMOUNT_ACTION, ByteBufCodecs.INT, this::handleOpenSetAmountMenu);

        for (Slot slot : getSlots(SlotSemantics.CONFIG)) {
            if (slot instanceof AppEngSlot appEngSlot) {
                appEngSlot.inventory = new LongConfigMenuInventory(host.getConfig());
            }
        }
        for (Slot slot : getSlots(SlotSemantics.STORAGE)) {
            if (slot instanceof AppEngSlot appEngSlot) {
                appEngSlot.inventory = new LongConfigMenuInventory(host.getStorage());
            }
        }

        if (isClientSide()) {
            togglePage(pageIndex);
        }
    }

    public void onTogglePageButton(int delta) {
        if (!isClientSide()) {
            return;
        }
        int nextPage = Math.floorMod(pageIndex + delta, pageSize);
        if (nextPage != pageIndex) {
            togglePage(nextPage);
        }
    }

    public void togglePage(int newPageIndex) {
        pageIndex = Math.max(0, Math.min(pageSize - 1, newPageIndex));
        int activeStart = pageIndex * 9;
        int activeEnd = activeStart + 9;

        List<Slot> configSlots = getSlots(SlotSemantics.CONFIG);
        for (int i = 0; i < configSlots.size(); i++) {
            if (configSlots.get(i) instanceof AppEngSlot appEngSlot) {
                appEngSlot.setSlotEnabled(i >= activeStart && i < activeEnd);
                appEngSlot.y = 53;
            }
        }

        List<Slot> storageSlots = getSlots(SlotSemantics.STORAGE);
        for (int i = 0; i < storageSlots.size(); i++) {
            if (storageSlots.get(i) instanceof AppEngSlot appEngSlot) {
                appEngSlot.setSlotEnabled(i >= activeStart && i < activeEnd);
                appEngSlot.y = 71;
            }
        }
    }

    @Override
    public void openSetAmountMenu(int configSlot) {
        if (isClientSide()) {
            sendClientAction(OPEN_SET_AMOUNT_ACTION, configSlot);
            return;
        }
        handleOpenSetAmountMenu(configSlot);
    }

    private void handleOpenSetAmountMenu(int configSlot) {
        var stack = getHost().getConfig().getStack(configSlot);
        if (stack != null) {
            QuantumInterfaceSetStockAmountMenu.open(
                    (ServerPlayer) getPlayer(),
                    getLocator(),
                    configSlot,
                    stack.what(),
                    stack.amount());
        }
    }
}
