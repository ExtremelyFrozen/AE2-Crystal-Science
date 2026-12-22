package io.github.lounode.ae2cs.client.gui;

import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.icon.AECSIcon;
import io.github.lounode.ae2cs.client.gui.subGUI.SideConfigGUI;
import io.github.lounode.ae2cs.client.gui.widgets.AECSAutoModeToggleButton;
import io.github.lounode.ae2cs.client.gui.widgets.AECSBackgroundToggleButton;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.client.gui.widgets.FluidTankWidget;
import io.github.lounode.ae2cs.common.location.SimpleComponents;
import io.github.lounode.ae2cs.common.menu.ResonatingPulverizerFactoryMenu;
import io.github.lounode.ae2cs.integration.RecipeViewerNavigation;

import appeng.client.gui.style.StyleManager;
import appeng.menu.interfaces.IProgressProvider;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class ResonatingPulverizerFactoryGUI extends ResonatingFactoryScreen<ResonatingPulverizerFactoryMenu> {

    // 能量进度条
    private final AdvancedProgressBar energyRateBar;

    // 工作进度条
    private final AdvancedProgressBar workingProgressBar;

    private final AECSAutoModeToggleButton averageButton;

    public ResonatingPulverizerFactoryGUI(ResonatingPulverizerFactoryMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title, StyleManager.loadStyleDoc("/screens/resonating_pulverizer_factory_menu.json"));

        // 进度条基底层：静态背景，渲染在覆盖层之下（渐显进度条 = 基底 + 按进度填充的覆盖层）
        widgets.addBackgroundPanel("progressBarBase");

        this.energyRateBar = new AdvancedProgressBar(new IProgressProvider() {

            @Override
            public int getCurrentProgress() {
                return (int) Math.ceil(getMenu().currentEnergy);
            }

            @Override
            public int getMaxProgress() {
                return (int) Math.ceil(getMenu().maxEnergy);
            }
        }, AECSBlitter.energyBarBase, AECSBlitter.energyBarOverlay, AdvancedProgressBar.FillMode.BOTTOM_TO_TOP, SimpleComponents.ENERGY_PROGRESS_BAR);
        widgets.add("energyRateBar", this.energyRateBar);

        this.workingProgressBar = new AdvancedProgressBar(new IProgressProvider() {

            @Override
            public int getCurrentProgress() {
                return getMenu().recipeProgress;
            }

            @Override
            public int getMaxProgress() {
                return getMenu().recipeNeedTicks;
            }
        }, style.getImage("workingProgressBar"), AdvancedProgressBar.FillMode.LEFT_TO_RIGHT, SimpleComponents.WORKING_PROGRESS_BAR);
        this.workingProgressBar.onClick(() -> RecipeViewerNavigation.show(RecipeViewerNavigation.MachineCategory.CRYSTAL_PULVERIZER));
        widgets.add("workingProgressBar", this.workingProgressBar);

        widgets.add("fluidInput", new FluidTankWidget(8, 20, () -> getMenu().inputFluid,
                () -> getMenu().sendFillFluidInputAction()));
        widgets.add("fluidOutput", new FluidTankWidget(184, 20, () -> getMenu().outputFluid,
                () -> getMenu().sendDrainFluidOutputAction()));

        this.averageButton = new AECSAutoModeToggleButton(false,
                Component.translatable("ae2cs.menu.resonating_pulverizer_factory.average"),
                enabled -> getMenu().sendAverageInputAction());
        this.averageButton.mapBackgroundAll(AECSBackgroundToggleButton.BackgroundSet.toolbar());
        this.averageButton.mapIcon(AECSAutoModeToggleButton.State.DISABLED, AECSIcon.AVERAGE_DISABLED);
        this.averageButton.mapIcon(AECSAutoModeToggleButton.State.ENABLED, AECSIcon.AVERAGE);
        addToLeftToolbar(this.averageButton);
        addToLeftToolbar(SideConfigGUI.iconButton());
    }

    @Override
    protected void updateBeforeRender() {
        super.updateBeforeRender();
        this.averageButton.setBoolean(getMenu().averageInputEnabled);
    }
}
