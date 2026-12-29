package io.github.lounode.ae2cs.common.block.entity;

import io.github.lounode.ae2cs.common.init.AECSBlockEntities;
import io.github.lounode.ae2cs.common.init.AECSMenus;
import io.github.lounode.ae2cs.common.me.logic.QuantumInterfaceLogic;
import io.github.lounode.ae2cs.common.me.logic.QuantumInterfaceLogicHost;

import appeng.api.AECapabilities;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.StorageHelper;
import appeng.blockentity.misc.InterfaceBlockEntity;
import appeng.helpers.InterfaceLogic;
import appeng.me.helpers.MachineSource;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

import java.util.List;

/**
 * ME量子接口的方块实体，复用 ME 接口的界面与逻辑，并使用支持大容量与大数备货的逻辑。
 */
public class QuantumInterfaceBlockEntity extends InterfaceBlockEntity implements QuantumInterfaceLogicHost {

    public QuantumInterfaceBlockEntity(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
        super(blockEntityType, pos, blockState);
    }

    @Override
    protected net.minecraft.world.item.Item getItemFromBlockEntity() {
        return getBlockState().getBlock().asItem();
    }

    @Override
    protected InterfaceLogic createLogic() {
        return new QuantumInterfaceLogic(getMainNode(), this, getItemFromBlockEntity().asItem());
    }

    public static void onRegisterCaps(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                AECapabilities.GENERIC_INTERNAL_INV,
                AECSBlockEntities.QUANTUM_INTERFACE_BLOCK_ENTITY.get(),
                (be, direction) -> be.getInterfaceLogic().getStorage());
        event.registerBlockEntity(
                AECapabilities.ME_STORAGE,
                AECSBlockEntities.QUANTUM_INTERFACE_BLOCK_ENTITY.get(),
                (be, direction) -> be.getInterfaceLogic().getInventory());
    }

    @Override
    public void openMenu(Player player, MenuHostLocator locator) {
        MenuOpener.open(AECSMenus.QUANTUM_INTERFACE_MENU.get(), player, locator);
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        MenuOpener.returnTo(AECSMenus.QUANTUM_INTERFACE_MENU.get(), player, subMenu.getLocator());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getItemFromBlockEntity());
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        var logic = getInterfaceLogic();
        var storage = logic.getStorage();
        var grid = getMainNode().getGrid();
        IActionSource source = new MachineSource(this);

        storage.beginBatch();
        try {
            for (int i = 0; i < storage.size(); i++) {
                GenericStack stack = storage.getStack(i);
                if (stack == null) {
                    continue;
                }
                long remaining = stack.amount();
                if (grid != null && level != null && !level.isClientSide()) {
                    long inserted = StorageHelper.poweredInsert(
                            grid.getEnergyService(),
                            grid.getStorageService().getInventory(),
                            stack.what(),
                            remaining,
                            source);
                    if (inserted > 0) {
                        remaining -= inserted;
                    }
                }
                if (remaining > 0 && level != null) {
                    stack.what().addDrops(remaining, drops, level, pos);
                }
                storage.setStack(i, null);
            }
        } finally {
            storage.endBatch();
        }

        for (ItemStack upgrade : logic.getUpgrades()) {
            if (!upgrade.isEmpty()) {
                drops.add(upgrade.copy());
            }
        }
    }
}
