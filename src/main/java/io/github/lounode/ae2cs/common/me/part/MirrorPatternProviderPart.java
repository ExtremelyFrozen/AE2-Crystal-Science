package io.github.lounode.ae2cs.common.me.part;


import io.github.lounode.ae2cs.util.ServerUtil;
import io.github.lounode.ae2cs.common.init.AECSParts;
import io.github.lounode.ae2cs.common.me.logic.MirrorPatternProviderHost;
import io.github.lounode.ae2cs.common.me.logic.MirrorPatternProviderLogic;
import io.github.lounode.ae2cs.common.me.logic.MirroredPatternProviderTarget;

import appeng.api.AECapabilities;
import appeng.api.networking.IGridNodeListener;
import appeng.api.parts.IPartItem;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.api.stacks.AEItemKey;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.menu.locator.MenuHostLocator;
import appeng.parts.crafting.PatternProviderPart;
import appeng.util.SettingsFrom;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

public class MirrorPatternProviderPart extends PatternProviderPart implements MirrorPatternProviderHost {





    public MirrorPatternProviderPart(IPartItem<?> partItem) {
        super(partItem);
    }

    public static void onRegisterCaps(RegisterPartCapabilitiesEvent event) {
        event.register(
                AECapabilities.GENERIC_INTERNAL_INV,
                (part, direction) -> part.getLogic().getReturnInv(),
                MirrorPatternProviderPart.class);
    }


    @Override
    protected PatternProviderLogic createLogic() {
        return new MirrorPatternProviderLogic(getMainNode(), this);
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        getMirroringLogic().refreshMirroredPatternsAfterGridReconnect();
    }

    @Override
    public void openMenu(Player player, MenuHostLocator locator) {
        var targetRef = getMirroringLogic().getMirrorTarget();
        if (targetRef != null) {
            MenuHostLocator targetLocator = targetRef.toMenuLocator(getBlockEntity().getLevel());
            var mirrorTarget = getMirroringLogic().resolveMirrorTargetSource();
            if (mirrorTarget != null && targetLocator != null) {
                mirrorTarget.openMenu(player, targetLocator);
                return;
            }
        }

        if (!player.level().isClientSide()) {
            ServerUtil.sendMessage(player, Component.translatable("ae2cs.msg.mirror_pattern_provider.target_missing"), true);
        }
    }

    @Override
    public AEItemKey getTerminalIcon() {
        return AEItemKey.of(AECSParts.MIRROR_PATTERN_PROVIDER_PART.get());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(AECSParts.MIRROR_PATTERN_PROVIDER_PART.get());
    }

    @Override
    public MirrorPatternProviderLogic getMirroringLogic() {
        return (MirrorPatternProviderLogic) getLogic();
    }

    @Override
    public void importSettings(SettingsFrom mode, DataComponentMap input, @Nullable Player player) {
        super.importSettings(mode, input, player);
        if (mode == SettingsFrom.DISMANTLE_ITEM || mode == SettingsFrom.MEMORY_CARD) {
            getMirroringLogic().readMirrorSettings(input);
            saveChanges();
        }
    }

    @Override
    public void exportSettings(SettingsFrom mode, DataComponentMap.Builder output) {
        super.exportSettings(mode, output);
        if (mode == SettingsFrom.DISMANTLE_ITEM || mode == SettingsFrom.MEMORY_CARD) {
            getMirroringLogic().writeMirrorSettings(output);
        }
    }

    @Override
    public void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        var target = getMirroringLogic().getMirrorTarget();
        data.writeBoolean(target != null);
        if (target != null) {
            target.write(data);
        }
    }

    @Override
    public boolean readFromStream(RegistryFriendlyByteBuf data) {
        boolean redraw = super.readFromStream(data);
        boolean targetChanged = getMirroringLogic().readMirrorTargetFromStream(
                data.readBoolean() ? MirroredPatternProviderTarget.read(data) : null);
        return redraw || targetChanged;
    }

    @Override
    public void markForLogicClientUpdate() {
        if (this.getBlockEntity().getLevel() != null && !this.getBlockEntity().getLevel().isClientSide()) {
            this.getHost().markForUpdate();
        }
    }
}
