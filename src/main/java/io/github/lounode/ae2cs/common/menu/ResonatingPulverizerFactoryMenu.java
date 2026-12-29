package io.github.lounode.ae2cs.common.menu;


import appeng.menu.guisync.ClientActionKey;
import io.github.lounode.ae2cs.api.networking.FluidTankState;
import io.github.lounode.ae2cs.common.block.entity.ResonatingPulverizerFactoryBlockEntity;
import io.github.lounode.ae2cs.common.init.AECSMenus;
import io.github.lounode.ae2cs.common.menu.slot.ResonatingStackingSlot;

import appeng.api.util.IConfigManager;
import appeng.menu.SlotSemantics;
import appeng.menu.guisync.GuiSync;
import appeng.util.inv.AppEngInternalInventory;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

public class ResonatingPulverizerFactoryMenu extends ResonatingFactoryMenu<ResonatingPulverizerFactoryBlockEntity> {

    private static final ClientActionKey<Void> FILL_FLUID_INPUT_ACTION = new ClientActionKey<>("fill_fluid_input");
    private static final ClientActionKey<Void> DRAIN_FLUID_OUTPUT_ACTION = new ClientActionKey<>("drain_fluid_output");
    private static final ClientActionKey<Void> AVERAGE_INPUT_ACTION = new ClientActionKey<>("average_input");

    @GuiSync(10)
    public int recipeProgress;

    @GuiSync(11)
    public int recipeNeedTicks;

    @GuiSync(12)
    public double currentEnergy;

    @GuiSync(13)
    public double maxEnergy;

    @GuiSync(14)
    public FluidTankState inputFluid = new FluidTankState(FluidStack.EMPTY, 16_000);

    @GuiSync(15)
    public FluidTankState outputFluid = new FluidTankState(FluidStack.EMPTY, 16_000);

    @GuiSync(16)
    public boolean averageInputEnabled;

    public ResonatingPulverizerFactoryMenu(int id, Inventory ip, ResonatingPulverizerFactoryBlockEntity host) {
        super(AECSMenus.RESONATING_PULVERIZER_FACTORY_MENU.get(), id, ip, host);
        registerClientAction(FILL_FLUID_INPUT_ACTION, this::fillFluidInput);
        registerClientAction(DRAIN_FLUID_OUTPUT_ACTION, this::drainFluidOutput);
        registerClientAction(AVERAGE_INPUT_ACTION, this::toggleAverageInput);
    }

    @Override
    protected void setupInventorySlots() {
        AppEngInternalInventory inputInv = getHost().getInputInv();
        AppEngInternalInventory outputInv = getHost().getOutputInv();
        for (int i = 0; i < inputInv.size(); i++) {
            ResonatingStackingSlot inputSlot = new ResonatingStackingSlot(inputInv, i);
            this.addSlot(inputSlot, SlotSemantics.MACHINE_INPUT);
        }
        for (int i = 0; i < outputInv.size(); i++) {
            ResonatingStackingSlot outputSlot = new ResonatingStackingSlot(outputInv, i) {

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            };
            this.addSlot(outputSlot, SlotSemantics.MACHINE_OUTPUT);
        }
    }

    @Override
    protected void loadSettingsFromHost(IConfigManager cm) {}

    public void sendFillFluidInputAction() {
        sendClientAction(FILL_FLUID_INPUT_ACTION);
    }

    public void sendDrainFluidOutputAction() {
        sendClientAction(DRAIN_FLUID_OUTPUT_ACTION);
    }

    public void sendAverageInputAction() {
        sendClientAction(AVERAGE_INPUT_ACTION);
    }

    private void toggleAverageInput() {
        getHost().setAverageInputEnabled(!getHost().isAverageInputEnabled());
    }

    private void fillFluidInput() {
        var result = FluidUtil.tryEmptyContainer(getCarried(), getHost().getFluidTanks().input(), Integer.MAX_VALUE, getPlayer(), true);
        if (result.isSuccess()) setCarried(result.getResult());
    }

    private void drainFluidOutput() {
        var result = FluidUtil.tryFillContainer(getCarried(), getHost().getFluidTanks().output(), Integer.MAX_VALUE, getPlayer(), true);
        if (result.isSuccess()) setCarried(result.getResult());
    }

    @Override
    public void broadcastChanges() {
        // 并行后一个周期的总能量是单份能量乘以并行数，进度条要按这个上限才能正常显示比例
        recipeNeedTicks = getHost().getActiveRecipeEnergyCost();
        recipeProgress = getHost().getRecipeProgress();
        maxEnergy = getHost().getAEMaxPower();
        currentEnergy = getHost().getAECurrentPower();
        inputFluid = new FluidTankState(getHost().getFluidTanks().input().getFluid(), getHost().getFluidTanks().input().getCapacity());
        outputFluid = new FluidTankState(getHost().getFluidTanks().output().getFluid(), getHost().getFluidTanks().output().getCapacity());
        averageInputEnabled = getHost().isAverageInputEnabled();

        super.broadcastChanges();
    }
}
