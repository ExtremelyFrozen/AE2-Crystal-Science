package io.github.lounode.ae2cs.common.menu;

import appeng.api.stacks.GenericStack;
import appeng.helpers.externalstorage.GenericStackInv;
import appeng.util.ConfigMenuInventory;

import net.minecraft.world.item.ItemStack;

/**
 * 保留 64 位库存数量的菜单包装器。
 * <p>
 * AE2 默认的 {@link ConfigMenuInventory#setItemDirect(int, ItemStack)} 会先把封装堆叠转成普通
 * {@link ItemStack}，数量超过 {@link Integer#MAX_VALUE} 时会被截断。这里直接使用
 * {@link GenericStack#fromItemStack(ItemStack)} 保留完整的 long 数量。
 */
public class LongConfigMenuInventory extends ConfigMenuInventory {

    public LongConfigMenuInventory(GenericStackInv inv) {
        super(inv);
    }

    @Override
    public void setItemDirect(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            getDelegate().setStack(slot, null);
            return;
        }

        GenericStack genericStack = GenericStack.fromItemStack(stack);
        if (genericStack == null || !getDelegate().isAllowedIn(slot, genericStack.what())) {
            return;
        }
        getDelegate().setStack(slot, genericStack);
    }
}
