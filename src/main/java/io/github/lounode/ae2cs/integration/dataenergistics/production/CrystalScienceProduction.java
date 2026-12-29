package io.github.lounode.ae2cs.integration.dataenergistics.production;

import appeng.api.inventories.InternalInventory;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.GenericStack;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.helpers.externalstorage.GenericStackInv;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Stub of the optional Data Energistics production wrapper.
 * Data Energistics has no 26.1.2 build, so all multiplication-card effects degrade to vanilla behavior.
 */
public final class CrystalScienceProduction {

    private CrystalScienceProduction() {}

    public static ItemStack boost(ItemStack output, IUpgradeInventory upgrades) {
        return output;
    }

    public static double boostPower(double power, IUpgradeInventory upgrades) {
        return power;
    }

    public static List<GenericStack> boost(List<GenericStack> outputs, IUpgradeInventory upgrades) {
        return outputs;
    }

    public static ItemStack insert(InternalInventory inventory, ItemStack output, boolean simulate,
                                   IUpgradeInventory upgrades) {
        return inventory.addItems(output, simulate);
    }

    public static ItemStack insert(InternalInventory inventory, int slot, ItemStack output, boolean simulate,
                                   IUpgradeInventory upgrades) {
        return inventory.insertItem(slot, output, simulate);
    }

    public static boolean canInsertAll(GenericStackInv inventory, List<GenericStack> outputs,
                                       IActionSource source, IUpgradeInventory upgrades) {
        return true;
    }

    public static void restore(InternalInventory inventory, int slot, ItemStack remainder) {
        // No-op without Data Energistics.
    }
}