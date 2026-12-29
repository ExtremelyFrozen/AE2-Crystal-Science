package io.github.lounode.ae2cs.common.menu.linker.broadcast;


import io.github.lounode.ae2cs.util.ServerUtil;
import io.github.lounode.ae2cs.api.linker.broadcast.BroadcastFrequencyBand;
import io.github.lounode.ae2cs.api.linker.broadcast.FrequencyBandManager;
import io.github.lounode.ae2cs.api.submenu.CustomReturnableSubMenu;
import io.github.lounode.ae2cs.common.block.entity.EnderEmitterBlockEntity;
import io.github.lounode.ae2cs.common.init.AECSMenus;

import appeng.menu.AEBaseMenu;
import appeng.menu.MenuOpener;
import appeng.menu.guisync.ClientActionKey;
import appeng.menu.guisync.GuiSync;
import appeng.menu.locator.MenuHostLocator;

import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;

public class EnderEmitterFrequencyBandLinkMenu extends AEBaseMenu implements CustomReturnableSubMenu {

    private static final ClientActionKey<String> LINK_TO_BAND = new ClientActionKey<>("link_to_band");

    private final EnderEmitterBlockEntity host;

    @GuiSync(1)
    public String selectedBand = "";

    @GuiSync(2)
    public boolean connected = false;

    public EnderEmitterFrequencyBandLinkMenu(int id, Inventory playerInventory, EnderEmitterBlockEntity host) {
        super(AECSMenus.ENDER_EMITTER_FREQUENCY_BAND_LINK_MENU.get(), id, playerInventory, host);
        this.host = host;

        registerClientAction(LINK_TO_BAND, ByteBufCodecs.STRING_UTF8, this::linkToBand);
    }

    public void sendLinkToBand(String password) {
        sendClientAction(LINK_TO_BAND, password);
    }

    private void linkToBand(String password) {
        if (selectedBand == null || selectedBand.isEmpty()) return;
        BroadcastFrequencyBand band = FrequencyBandManager.getBand(this.selectedBand);
        if (band == null) return;

        boolean permissionValid = band.canAccess(getPlayer().getUUID()) || band.validPassword(password);
        if (!permissionValid) {
            ServerUtil.sendMessage(getPlayer(), Component.translatable("ae2cs.msg.band_link.password_error"), true);
            return;
        }

        host.connectToBand(this.selectedBand);
        MenuOpener.open(AECSMenus.ENDER_EMITTER_MENU.get(), getPlayer(), getLocator());
    }

    @Override
    public void broadcastChanges() {
        connected = selectedBand != null && !selectedBand.isEmpty() && selectedBand.equals(host.getBandName());
        super.broadcastChanges();
    }

    public static void open(ServerPlayer player, MenuHostLocator locator, String selectedBand) {
        MenuOpener.open(AECSMenus.ENDER_EMITTER_FREQUENCY_BAND_LINK_MENU.get(), player, locator);

        if (player.containerMenu instanceof EnderEmitterFrequencyBandLinkMenu menu) {
            menu.setSelectedBand(selectedBand);
            menu.broadcastChanges();
        }
    }

    private void setSelectedBand(String band) {
        selectedBand = band;
    }

    @Override
    public MenuType<?> getReturnToMenuType() {
        return AECSMenus.ENDER_EMITTER_MENU.get();
    }

    @Override
    public EnderEmitterBlockEntity getHost() {
        return host;
    }
}
