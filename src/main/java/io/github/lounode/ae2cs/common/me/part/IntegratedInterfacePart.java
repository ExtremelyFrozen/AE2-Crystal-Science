package io.github.lounode.ae2cs.common.me.part;

import io.github.lounode.ae2cs.common.init.AECSParts;
import io.github.lounode.ae2cs.common.me.logic.IntegratedInterfaceHost;
import io.github.lounode.ae2cs.common.me.logic.IntegratedInterfaceLogic;

import appeng.api.AECapabilities;
import appeng.api.networking.IGridNodeListener;
import appeng.api.parts.IPartCollisionHelper;
import appeng.api.parts.IPartItem;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.api.stacks.AEItemKey;
import appeng.helpers.externalstorage.GenericStackFluidHandler;
import appeng.helpers.externalstorage.GenericStackItemHandler;
import appeng.menu.locator.MenuLocators;
import appeng.parts.AEBasePart;
import appeng.util.SettingsFrom;

import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;

import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public class IntegratedInterfacePart extends AEBasePart implements IntegratedInterfaceHost {IntegratedInterfaceLogic logic = createLogic();
    private int priority;

    public IntegratedInterfacePart(IPartItem<?> partItem) {
        super(partItem);
    }

    /**
     * 注册能力
     */
    public static void onRegisterCaps(RegisterPartCapabilitiesEvent event) {
        event.register(
                AECapabilities.GENERIC_INTERNAL_INV,
                (part, direction) -> part.getLogic().getStorageInv(),
                IntegratedInterfacePart.class);
        event.register(
                AECapabilities.ME_STORAGE,
                (part, direction) -> part.getLogic().getExposedMEStorage(direction),
                IntegratedInterfacePart.class);
        event.register(
                Capabilities.Item.BLOCK,
                (part, direction) -> {
                    var inv = part.getLogic().getStorageInv();
                    return inv != null ? new GenericStackItemHandler(inv) : null;
                },
                IntegratedInterfacePart.class);
        event.register(
                Capabilities.Fluid.BLOCK,
                (part, direction) -> {
                    var inv = part.getLogic().getStorageInv();
                    return inv != null ? new GenericStackFluidHandler(inv) : null;
                },
                IntegratedInterfacePart.class);
    }

    @Override
    protected void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        this.logic.onMainNodeStateChanged();
    }

    @Override
    public void getBoxes(IPartCollisionHelper bch) {
        bch.addBox(2, 2, 14, 14, 14, 16);
        bch.addBox(5, 5, 12, 11, 11, 14);
    }
    @Override
    public boolean onUseWithoutItem(Player player, Vec3 pos) {
        if (!player.level().isClientSide()) {
            openMenu(player, MenuLocators.forPart(this));
        }
        return true;
    }

    @Override
    public IntegratedInterfaceLogic getLogic() {
        return logic;
    }

    @Override
    public EnumSet<Direction> getTargets() {
        return EnumSet.of(getSide());
    }

    @Override
    public void saveChanges() {
        getHost().markForSave();
    }

    @Override
    public AEItemKey getTerminalIcon() {
        return AEItemKey.of(getPartItem());
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public void setPriority(int newValue) {
        this.priority = newValue;
        getHost().markForSave();
    }

    @Override
    public boolean isExtended() {
        return getPartItem() == AECSParts.EX_INTEGRATE_INTERFACE_PART.get();
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getPartItem());
    }

    protected IntegratedInterfaceLogic createLogic() {
        int size = isExtended() ? 36 : 9;
        return new IntegratedInterfaceLogic(this.getMainNode(), this, size, size);
    }

    @Override
    public void importSettings(SettingsFrom mode, DataComponentMap input, @Nullable Player player) {
        super.importSettings(mode, input, player);
        if (mode == SettingsFrom.MEMORY_CARD) {
            logic.importSettings(input, player);
        }
    }

    @Override
    public void exportSettings(SettingsFrom mode, DataComponentMap.Builder builder) {
        super.exportSettings(mode, builder);
        if (mode == SettingsFrom.MEMORY_CARD) {
            logic.exportSettings(builder);
        }
    }

    @Override
    public void writeToNBT(ValueOutput data) {
        super.writeToNBT(data);
        this.logic.save(data);
        data.putInt("priority", this.priority);
    }

    @Override
    public void readFromNBT(ValueInput input) {
        super.readFromNBT(input);
        this.logic.load(input);
        this.priority = input.getIntOr("priority", 0);
    }

    @Override
    public void addAdditionalDrops(List<ItemStack> drops, boolean wrenched) {
        super.addAdditionalDrops(drops, wrenched);
        this.logic.addDrops(drops);
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.logic.cleanContent();
    }
}
