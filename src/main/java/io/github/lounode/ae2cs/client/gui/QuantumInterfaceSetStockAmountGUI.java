package io.github.lounode.ae2cs.client.gui;

import io.github.lounode.ae2cs.common.menu.QuantumInterfaceSetStockAmountMenu;
import io.github.lounode.ae2cs.util.LargeNumberFormat;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.implementations.AESubScreen;
import appeng.client.gui.style.StyleManager;
import appeng.client.gui.widgets.AE2Button;
import appeng.client.gui.widgets.AETextField;
import appeng.core.localization.GuiText;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;

public class QuantumInterfaceSetStockAmountGUI extends AEBaseScreen<QuantumInterfaceSetStockAmountMenu> {

    private static final String[] FACTOR_LABELS = { "10", "100", "1000", "10000" };

    private final AETextField amount;
    private final List<AE2Button> increaseButtons = new ArrayList<>();
    private final List<AE2Button> decreaseButtons = new ArrayList<>();

    private boolean amountInitialized;

    public QuantumInterfaceSetStockAmountGUI(QuantumInterfaceSetStockAmountMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, StyleManager.loadStyleDoc("/screens/quantum_set_stock_amount.json"));

        widgets.addButton("save", GuiText.Set.text(), this::confirm);

        AESubScreen.addBackButton(menu, "back", widgets);

        this.amount = widgets.addTextField("amountToStockInput");
        this.amount.setMaxLength(32);
        this.amount.setValue("0");

        for (int i = 0; i < FACTOR_LABELS.length; i++) {
            int exponent = i + 1;
            String label = FACTOR_LABELS[i];
            this.increaseButtons.add(widgets.addButton("mul" + label, Component.literal("×" + label),
                    () -> applyQuickOperation(exponent, false)));
            this.decreaseButtons.add(widgets.addButton("div" + label, Component.literal("÷" + label),
                    () -> applyQuickOperation(exponent, true)));
        }
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();

        if (!this.amountInitialized) {
            var whatToStock = menu.getWhatToStock();
            if (whatToStock != null) {
                this.amount.setValue(Long.toString(menu.getInitialAmount()));
                this.amountInitialized = true;
            }
        }

        boolean rootMode = Minecraft.getInstance().hasControlDown();
        for (int i = 0; i < FACTOR_LABELS.length; i++) {
            this.increaseButtons.get(i).setMessage(Component.literal(rootMode ? "^" + (i + 2) : "×" + FACTOR_LABELS[i]));
            this.decreaseButtons.get(i).setMessage(Component.literal(rootMode ? "√" + (i + 2) : "÷" + FACTOR_LABELS[i]));
        }
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
            confirm();
            return true;
        }
        return super.keyPressed(event);
    }

    private void applyQuickOperation(int exponent, boolean divide) {
        OptionalLong parsed = LargeNumberFormat.parse(this.amount.getValue());
        if (parsed.isEmpty()) {
            this.amount.setTextColor(0xFF5555);
            return;
        }

        long current = parsed.getAsLong();
        long result;
        if (Minecraft.getInstance().hasControlDown()) {
            result = divide ? LargeNumberFormat.root(current, exponent + 1) : LargeNumberFormat.pow(current, exponent + 1);
        } else {
            result = divide ? LargeNumberFormat.divideByPowerOfTen(current, exponent) : LargeNumberFormat.multiplyByPowerOfTen(current, exponent);
        }

        this.amount.setTextColor(0xFFFFFF);
        this.amount.setValue(Long.toString(result));
    }

    private void confirm() {
        OptionalLong parsed = LargeNumberFormat.parse(this.amount.getValue());
        if (parsed.isEmpty()) {
            this.amount.setTextColor(0xFF5555);
            return;
        }
        this.amount.setTextColor(0xFFFFFF);
        menu.confirm(parsed.getAsLong());
    }
}
