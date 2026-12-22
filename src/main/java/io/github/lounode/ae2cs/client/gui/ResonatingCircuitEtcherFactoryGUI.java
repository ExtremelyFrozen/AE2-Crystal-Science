package io.github.lounode.ae2cs.client.gui;

import io.github.lounode.ae2cs.client.gui.icon.AECSIcon;
import io.github.lounode.ae2cs.client.gui.subGUI.SideConfigGUI;
import io.github.lounode.ae2cs.client.gui.widgets.AECSAutoModeToggleButton;
import io.github.lounode.ae2cs.client.gui.widgets.AECSBackgroundToggleButton;
import io.github.lounode.ae2cs.common.menu.CircuitEtcherMenu;

import appeng.client.gui.style.StyleManager;
import appeng.menu.SlotSemantics;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ResonatingCircuitEtcherFactoryGUI extends CircuitEtcherGUI {

    private final AECSAutoModeToggleButton organizeButton;

    public ResonatingCircuitEtcherFactoryGUI(CircuitEtcherMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, StyleManager.loadStyleDoc("/screens/resonating_circuit_etcher_factory_menu.json"),
                false);
        this.organizeButton = new AECSAutoModeToggleButton(false,
                Component.translatable("ae2cs.menu.organize_input"),
                enabled -> getMenu().sendOrganizeInputAction());
        this.organizeButton.mapBackgroundAll(AECSBackgroundToggleButton.BackgroundSet.toolbar());
        this.organizeButton.mapIcon(AECSAutoModeToggleButton.State.DISABLED, AECSIcon.ORGANIZE_DISABLED);
        this.organizeButton.mapIcon(AECSAutoModeToggleButton.State.ENABLED, AECSIcon.ORGANIZE);
        addToLeftToolbar(this.organizeButton);
        addToLeftToolbar(SideConfigGUI.iconButton());
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        this.organizeButton.setBoolean(getMenu().organizeInputEnabled);
    }

    @Override
    protected void init() {
        super.init();
        // The supplied artwork has 19-pixel column spacing; AE2's standard grid uses 18.
        var inputSlots = getMenu().getSlots(SlotSemantics.MACHINE_INPUT);
        var origin = style.getSlots().get(SlotSemantics.MACHINE_INPUT.id());
        for (int index = 0; index < inputSlots.size(); index++) {
            var slot = inputSlots.get(index);
            slot.x = origin.getLeft() + index % 3 * 19;
            slot.y = origin.getTop() + index / 3 * 18;
        }
    }
}
