package io.github.lounode.ae2cs.common.inventory;

import appeng.util.inv.AppEngInternalInventory;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.function.IntSupplier;

/** Keeps oversized machine stacks out of the vanilla ItemStack persistence codec. */
public class ResonatingStackingInventory extends AppEngInternalInventory {

    private final IntSupplier capacity;
    private final Runnable onChanged;

    public ResonatingStackingInventory(int size, IntSupplier capacity, Runnable onChanged) {
        super(size);
        this.capacity = capacity;
        this.onChanged = onChanged;
    }

    @Override
    public int getSlotLimit(int slot) {
        return capacity.getAsInt();
    }

    public int getItemLimit(ItemStack stack) {
        return stack.isStackable() ? stack.getMaxStackSize() * capacity.getAsInt() / 64 : 1;
    }

    public static boolean canReduceCapacity(int cards, AppEngInternalInventory... inventories) {
        int capacity = 64 << (2 * cards);
        for (var inventory : inventories) {
            for (ItemStack stack : inventory) {
                int limit = stack.isStackable() ? stack.getMaxStackSize() * capacity / 64 : 1;
                if (stack.getCount() > limit) return false;
            }
        }
        return true;
    }

    public static void splitDrops(List<ItemStack> stacks, List<ItemStack> drops) {
        for (ItemStack stack : stacks) {
            for (int remaining = stack.getCount(); remaining > 0;) {
                int amount = Math.min(remaining, stack.getMaxStackSize());
                drops.add(stack.copyWithCount(amount));
                remaining -= amount;
            }
        }
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !isItemValid(slot, stack)) return stack;
        ItemStack current = getStackInSlot(slot);
        if (!current.isEmpty() && !ItemStack.isSameItemSameComponents(current, stack)) return stack;
        int count = Math.min(stack.getCount(), Math.max(0, getItemLimit(stack) - current.getCount()));
        if (count == 0) return stack;
        if (!simulate) setItemDirect(slot, stack.copyWithCount(current.getCount() + count));
        return stack.copyWithCount(stack.getCount() - count);
    }

    @Override
    protected void onContentsChanged(int slot) {
        super.onContentsChanged(slot);
        onChanged.run();
    }

    @Override
    public void writeToNBT(ValueOutput output, String name) {
        var items = output.childrenList(name);
        for (int slot = 0; slot < size(); slot++) {
            ItemStack stack = getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            var item = items.addChild();
            item.putInt("Slot", slot);
            item.putInt("ae2cs_count", stack.getCount());
            item.store("item", ItemStack.CODEC, stack.copyWithCount(1));
        }
    }

    @Override
    public void readFromNBT(ValueInput input, String name) {
        clear();
        for (var item : input.childrenListOrEmpty(name)) {
            int slot = item.getIntOr("Slot", -1);
            if (slot < 0 || slot >= size()) continue;
            ItemStack stack = item.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
            if (!stack.isEmpty()) {
                item.getInt("ae2cs_count").ifPresent(count -> stack.setCount(Math.max(0, count)));
            }
            setItemDirect(slot, stack);
        }
    }
}