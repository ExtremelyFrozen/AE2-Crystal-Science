package io.github.lounode.ae2cs.common.item;

import io.github.lounode.ae2cs.common.init.AECSDataComponents;
import io.github.lounode.ae2cs.common.recipe.crystal_growth.CrystalGrowthRules;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CrystalSeedItem extends Item {

    public CrystalSeedItem(Properties properties) {
        super(properties.component(AECSDataComponents.GROW_PROCESS, 0));
    }

    /**
     * 获取经过的生长刻
     */
    public int getGrowTicks(ItemStack stack) {
        if (stack.getItem() instanceof CrystalSeedItem) {
            return CrystalGrowthRules.getGrowTicks(stack);
        }
        return 0;
    }

    /**
     * 设置经过的生长刻
     */
    public void setGrowTicks(ItemStack stack, int tick) {
        stack.set(AECSDataComponents.GROW_PROCESS, tick);
    }

    /**
     * 获取百分比的生长进度（无世界上下文时按默认时长估算）
     */
    public float getGrowProcess(ItemStack stack) {
        return CrystalGrowthRules.getProgress(null, stack);
    }

    /**
     * 使目标生长一定刻，并返回结束后的物品堆
     */
    public static @NotNull ItemStack grow(@Nullable Level level, @NotNull ItemStack stack, int ticks) {
        if (level == null) {
            return stack;
        }
        return CrystalGrowthRules.grow(level, stack, ticks);
    }

    @EventBusSubscriber
    public static class EventHandler {

        /**
         * 处理水中生长的情况
         */
        @SubscribeEvent
        public static void onItemEntityTick(EntityTickEvent.Post event) {
            Entity entity = event.getEntity();
            if (!(entity instanceof ItemEntity itemEntity)) return;
            if (itemEntity.level().isClientSide()) return;
            if (!itemEntity.isInWater()) return;

            ItemStack stack = itemEntity.getItem();
            itemEntity.setItem(grow(itemEntity.level(), stack, 1));
        }

        /**
         * 为内置种子以及数据包定义的过渡形态统一显示生长进度
         */
        @SubscribeEvent
        public static void onItemTooltip(ItemTooltipEvent event) {
            ItemStack stack = event.getItemStack();
            Level level = event.getEntity() == null ? null : event.getEntity().level();
            boolean isSeed = stack.getItem() instanceof CrystalSeedItem;
            if (!isSeed && !stack.has(AECSDataComponents.GROW_RECIPE) && !CrystalGrowthRules.isGrowable(level, stack)) {
                return;
            }
            float progress = CrystalGrowthRules.getProgress(level, stack);
            event.getToolTip().add(
                    Component.translatable("message.ae2_crystal_seeds.tooltip.seed_growth", String.format("%.2f", progress * 100))
                            .withStyle(ChatFormatting.GRAY));
        }
    }
}
