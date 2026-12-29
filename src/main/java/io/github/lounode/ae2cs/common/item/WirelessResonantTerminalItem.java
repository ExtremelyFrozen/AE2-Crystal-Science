package io.github.lounode.ae2cs.common.item;

import io.github.lounode.ae2cs.common.init.AECSMenus;

import appeng.menu.locator.ItemMenuHostLocator;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.MenuType;

import de.mari_023.ae2wtlib.api.terminal.ItemWT;

public class WirelessResonantTerminalItem extends ItemWT {

    public WirelessResonantTerminalItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public MenuType<?> getMenuType(ItemMenuHostLocator locator, Player player) {
        return AECSMenus.RESONANT_TEMPLATE_CODING_TERM_MENU.get();
    }
}
