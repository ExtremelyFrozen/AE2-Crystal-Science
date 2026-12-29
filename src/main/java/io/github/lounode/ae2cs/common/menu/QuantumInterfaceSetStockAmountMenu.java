package io.github.lounode.ae2cs.common.menu;



import net.minecraft.network.codec.ByteBufCodecs;
import appeng.menu.guisync.ClientActionKey;
import io.github.lounode.ae2cs.common.init.AECSMenus;
import io.github.lounode.ae2cs.common.me.logic.QuantumInterfaceLogicHost;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.menu.AEBaseMenu;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.menu.locator.MenuHostLocator;
import appeng.menu.slot.InaccessibleSlot;
import appeng.util.inv.AppEngInternalInventory;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;

import java.util.Objects;

// AE原版的SetStockAmountMenu的大数版本，备货数量使用64位长整型
public class QuantumInterfaceSetStockAmountMenu extends AEBaseMenu implements ISubMenu {

    public static final ClientActionKey<Long> ACTION_SET_STOCK_AMOUNT = new ClientActionKey<>("setStockAmount");

    /**
     * This slot is used to synchronize a visual representation of what is to be stocked to the client.
     */
    private final Slot stockedItem;

    /**
     * This item (server-only) indicates what should actually be crafted.
     */
    private AEKey whatToStock;

    @GuiSync(1)
    private String initialAmount = "0";

    @GuiSync(2)
    private String maxAmount = "0";

    private int slot;

    private final QuantumInterfaceLogicHost host;

    public QuantumInterfaceSetStockAmountMenu(int id, Inventory ip, QuantumInterfaceLogicHost host) {
        super(AECSMenus.QUANTUM_INTERFACE_SET_STOCK_AMOUNT_MENU.get(), id, ip, host);
        registerClientAction(ACTION_SET_STOCK_AMOUNT, ByteBufCodecs.LONG, this::confirm);
        this.host = host;
        this.stockedItem = new InaccessibleSlot(new AppEngInternalInventory(1), 0);
        this.addSlot(this.stockedItem, SlotSemantics.MACHINE_OUTPUT);
    }

    @Override
    public QuantumInterfaceLogicHost getHost() {
        return host;
    }

    /**
     * Opens the screen to enter the stocked amount for the given player.
     */
    public static void open(ServerPlayer player, MenuHostLocator locator,
                            int slot,
                            AEKey whatToStock, long initialAmount) {
        MenuOpener.open(AECSMenus.QUANTUM_INTERFACE_SET_STOCK_AMOUNT_MENU.get(), player, locator);

        if (player.containerMenu instanceof QuantumInterfaceSetStockAmountMenu menu) {
            menu.setWhatToStock(slot, whatToStock, initialAmount);
            menu.broadcastChanges();
        }
    }

    public Level getLevel() {
        return this.getPlayerInventory().player.level();
    }

    private void setWhatToStock(int slot, AEKey whatToStock, long initialAmount) {
        this.slot = slot;
        this.whatToStock = Objects.requireNonNull(whatToStock, "whatToStock");
        this.initialAmount = Long.toString(initialAmount);
        this.maxAmount = Long.toString(host.getConfig().getMaxAmount(whatToStock));
        this.stockedItem.set(whatToStock.wrapForDisplayOrFilter());
    }

    public long getMaxAmount() {
        return parseLong(maxAmount);
    }

    /**
     * Changes the amount to be stocked.
     *
     * @param amount The number of items to stock.
     */
    public void confirm(long amount) {
        if (isClientSide()) {
            sendClientAction(ACTION_SET_STOCK_AMOUNT, amount);
            return;
        }

        var config = host.getConfig();

        // In case the config changed don't set anything
        if (!Objects.equals(config.getKey(this.slot), whatToStock)) {
            host.returnToMainMenu(getPlayer(), this);
            return;
        }

        amount = Math.min(amount, config.getMaxAmount(whatToStock));

        if (amount <= 0) {
            config.setStack(slot, null);
        } else {
            config.setStack(slot, new GenericStack(whatToStock, amount));
        }
        host.returnToMainMenu(getPlayer(), this);
    }

    public long getInitialAmount() {
        return parseLong(initialAmount);
    }

    @Nullable
    public AEKey getWhatToStock() {
        var stack = GenericStack.fromItemStack(stockedItem.getItem());
        return stack != null ? stack.what() : null;
    }

    private static long parseLong(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
