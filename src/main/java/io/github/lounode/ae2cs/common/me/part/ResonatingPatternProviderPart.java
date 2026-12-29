package io.github.lounode.ae2cs.common.me.part;

import io.github.lounode.ae2cs.common.init.AECSMenus;
import io.github.lounode.ae2cs.common.init.AECSParts;
import io.github.lounode.ae2cs.common.me.logic.ResonatingPatternProviderHost;
import io.github.lounode.ae2cs.common.me.logic.ResonatingPatternProviderLogic;

import appeng.api.AECapabilities;
import appeng.api.parts.IPartItem;
import appeng.api.parts.RegisterPartCapabilitiesEvent;
import appeng.api.stacks.AEItemKey;
import appeng.helpers.patternprovider.PatternProviderLogic;
import appeng.menu.ISubMenu;
import appeng.menu.MenuOpener;
import appeng.menu.locator.MenuHostLocator;
import appeng.parts.crafting.PatternProviderPart;
import appeng.util.SettingsFrom;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ResonatingPatternProviderPart extends PatternProviderPart implements ResonatingPatternProviderHost {









    public ResonatingPatternProviderPart(IPartItem<?> partItem) {
        super(partItem);
    }

    /**
     * 注册能力
     */
    public static void onRegisterCaps(RegisterPartCapabilitiesEvent event) {
        event.register(
                AECapabilities.GENERIC_INTERNAL_INV,
                (part, direction) -> part.getLogic().getReturnInv(),
                ResonatingPatternProviderPart.class);
    }


    @Override
    public boolean isExtended() {
        return getPartItem() == AECSParts.EX_RESONATING_PATTERN_PROVIDER_PART.get();
    }

    @Override
    protected PatternProviderLogic createLogic() {
        int patternSize = isExtended() ? 36 : 9;
        return new ResonatingPatternProviderLogic(getMainNode(), this, patternSize);
    }

    @Override
    public void openMenu(Player player, MenuHostLocator locator) {
        MenuOpener.open(AECSMenus.RESONATING_PATTERN_PROVIDER_MENU.get(), player, locator);
    }

    @Override
    public void returnToMainMenu(Player player, ISubMenu subMenu) {
        MenuOpener.returnTo(AECSMenus.RESONATING_PATTERN_PROVIDER_MENU.get(), player, subMenu.getLocator());
    }

    @Override
    public AEItemKey getTerminalIcon() {
        return AEItemKey.of(getPartItem());
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getPartItem());
    }

    @Override
    public ResonatingPatternProviderLogic getResonatingLogic() {
        return (ResonatingPatternProviderLogic) getLogic();
    }

    @Override
    public void importSettings(SettingsFrom mode, DataComponentMap input, @Nullable Player player) {
        super.importSettings(mode, input, player);
        if (mode == SettingsFrom.DISMANTLE_ITEM || mode == SettingsFrom.MEMORY_CARD) {
            getResonatingLogic().readDefaultsFromSettings(input);
        }
    }

    @Override
    public void exportSettings(SettingsFrom mode, DataComponentMap.Builder output) {
        super.exportSettings(mode, output);
        if (mode == SettingsFrom.DISMANTLE_ITEM || mode == SettingsFrom.MEMORY_CARD) {
            getResonatingLogic().writeDefaultsToSettings(output);
        }
    }

    @Override
    public void addAdditionalDrops(List<ItemStack> drops, boolean wrenched) {
        super.addAdditionalDrops(drops, wrenched);
        getResonatingLogic().writeDefaultsToDrops(drops, getPartItem());
    }

    @Override
    public void markForLogicClientUpdate() {
        if (this.getBlockEntity().getLevel() != null && !this.getBlockEntity().getLevel().isClientSide()) {
            this.getHost().markForUpdate();
        }
    }
}
