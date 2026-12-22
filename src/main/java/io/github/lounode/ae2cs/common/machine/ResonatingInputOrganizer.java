package io.github.lounode.ae2cs.common.machine;

import io.github.lounode.ae2cs.common.inventory.ResonatingStackingInventory;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class ResonatingInputOrganizer {

    private ResonatingInputOrganizer() {}

    /**
     * 将相同物品堆叠尽量合并到单个物品堆，并按槽位顺序前移，空槽留在末尾。
     *
     * @return 输入槽内容发生变化时返回 true
     */
    public static boolean organize(ResonatingStackingInventory input) {
        return organize(input, input.size());
    }

    /**
     * 按分组整理输入槽，分组内前移并合并，分组之间不移动物品（用于带槽位标签限制的多行布局）。
     */
    public static boolean organize(ResonatingStackingInventory input, int groupSize) {
        if (groupSize <= 0) return false;
        boolean changed = false;
        for (int groupStart = 0; groupStart < input.size(); groupStart += groupSize) {
            int groupEnd = Math.min(groupStart + groupSize, input.size());
            List<ItemStack> consolidated = new ArrayList<>();
            for (int slot = groupStart; slot < groupEnd; slot++) {
                ItemStack stack = input.getStackInSlot(slot);
                if (stack.isEmpty()) continue;

                int remaining = stack.getCount();
                int limit = Math.max(1, input.getItemLimit(stack));
                for (ItemStack existing : consolidated) {
                    if (!ItemStack.isSameItemSameComponents(existing, stack)) continue;
                    int moved = Math.min(remaining, Math.max(0, limit - existing.getCount()));
                    if (moved <= 0) continue;
                    existing.grow(moved);
                    remaining -= moved;
                    if (remaining <= 0) break;
                }
                while (remaining > 0) {
                    int amount = Math.min(remaining, limit);
                    consolidated.add(stack.copyWithCount(amount));
                    remaining -= amount;
                }
            }

            for (int slot = groupStart; slot < groupEnd; slot++) {
                int index = slot - groupStart;
                ItemStack next = index < consolidated.size() ? consolidated.get(index) : ItemStack.EMPTY;
                if (ItemStack.matches(input.getStackInSlot(slot), next)) continue;
                input.setItemDirect(slot, next);
                changed = true;
            }
        }
        return changed;
    }
}
