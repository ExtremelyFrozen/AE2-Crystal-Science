package io.github.lounode.ae2cs.common.me.logic;

import appeng.api.config.Actionable;
import appeng.api.config.FuzzyMode;
import appeng.api.config.Settings;
import appeng.api.networking.IGrid;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageHelper;
import appeng.core.definitions.AEItems;
import appeng.helpers.InterfaceLogic;
import appeng.helpers.InterfaceLogicHost;

import net.minecraft.world.item.Item;

/**
 * ME 量子接口逻辑：槽位容量与备货数量使用 64 位长整型，并保持 AE2 接口的原有工作流。
 */
public class QuantumInterfaceLogic extends InterfaceLogic {

    public QuantumInterfaceLogic(IManagedGridNode mainNode, InterfaceLogicHost host, Item item) {
        super(mainNode, host, item, 36);
        for (AEKeyType type : AEKeyTypes.getAll()) {
            getStorage().setCapacity(type, Long.MAX_VALUE);
            getConfig().setCapacity(type, Long.MAX_VALUE);
        }
        getStorage().setCapacity(AEKeyType.items(), Long.MAX_VALUE);
        getStorage().setCapacity(AEKeyType.fluids(), Long.MAX_VALUE);
        getConfig().setCapacity(AEKeyType.items(), Long.MAX_VALUE);
        getConfig().setCapacity(AEKeyType.fluids(), Long.MAX_VALUE);
        getStorage().allowOverstacking = true;
        getConfig().allowOverstacking = true;
    }

    @Override
    protected boolean updateStorage() {
        boolean didSomething = false;
        for (int slot = 0; slot < plannedWork.length; slot++) {
            GenericStack work = plannedWork[slot];
            if (work != null && usePlanLong(slot, work.what(), work.amount())) {
                didSomething = true;
            }
        }
        return didSomething;
    }

    private boolean usePlanLong(int slot, AEKey what, long amount) {
        boolean changed = tryUsePlanLong(slot, what, amount);
        if (changed) {
            updatePlan(slot);
        }
        return changed;
    }

    private boolean tryUsePlanLong(int slot, AEKey what, long amount) {
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return false;
        }

        MEStorage networkInv = grid.getStorageService().getInventory();
        IEnergyService energySrc = grid.getEnergyService();

        if (amount < 0) {
            amount = -amount;

            GenericStack inSlot = getStorage().getStack(slot);
            if (inSlot == null || !what.matches(inSlot) || inSlot.amount() < amount) {
                return true;
            }

            long inserted = StorageHelper.poweredInsert(
                    energySrc,
                    networkInv,
                    what,
                    amount,
                    interfaceRequestSource);
            if (inserted > 0) {
                getStorage().extract(slot, what, inserted, Actionable.MODULATE);
            }
            return inserted > 0;
        }

        if (craftingTracker.isBusy(slot)) {
            return handleCrafting(slot, what, amount);
        }

        if (amount > 0) {
            long canInsert = getStorage().insert(slot, what, amount, Actionable.SIMULATE);
            if (canInsert != amount) {
                return true;
            }

            if (acquireFromNetwork(energySrc, networkInv, slot, what, amount)) {
                return true;
            }

            if (getStorage().getStack(slot) == null && getUpgrades().isInstalled(AEItems.FUZZY_CARD)) {
                FuzzyMode fuzzyMode = getConfigManager().getSetting(Settings.FUZZY_MODE);
                for (var entry : grid.getStorageService().getCachedInventory().findFuzzy(what, fuzzyMode)) {
                    long maxAmount = getStorage().insert(slot, entry.getKey(), amount, Actionable.SIMULATE);
                    if (acquireFromNetwork(energySrc, networkInv, slot, entry.getKey(), maxAmount)) {
                        return true;
                    }
                }
            }

            return handleCrafting(slot, what, amount);
        }

        return false;
    }

    private boolean acquireFromNetwork(IEnergyService energySrc, MEStorage networkInv,
                                       int slot, AEKey what, long amount) {
        long acquired = StorageHelper.poweredExtraction(
                energySrc,
                networkInv,
                what,
                amount,
                interfaceRequestSource);
        if (acquired > 0) {
            long inserted = getStorage().insert(slot, what, acquired, Actionable.MODULATE);
            if (inserted < acquired) {
                throw new IllegalStateException("Bad inventory plan: voided items: " + (acquired - inserted));
            }
            return true;
        }
        return false;
    }

    private boolean handleCrafting(int slot, AEKey key, long amount) {
        IGrid grid = mainNode.getGrid();
        if (grid != null && getUpgrades().isInstalled(AEItems.CRAFTING_CARD) && key != null) {
            return craftingTracker.handleCrafting(
                    slot,
                    key,
                    amount,
                    host.getBlockEntity().getLevel(),
                    grid.getCraftingService(),
                    actionSource);
        }
        return false;
    }
}
