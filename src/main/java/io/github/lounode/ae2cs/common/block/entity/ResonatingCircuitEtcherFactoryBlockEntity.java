package io.github.lounode.ae2cs.common.block.entity;

import io.github.lounode.ae2cs.common.init.AECSBlockEntities;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.init.AECSItems;
import io.github.lounode.ae2cs.common.init.AECSRecipeTypes;
import io.github.lounode.ae2cs.common.init.AECSTags;
import io.github.lounode.ae2cs.common.inventory.ResonatingStackingInventory;
import io.github.lounode.ae2cs.common.machine.ResonatingFactoryParallelism;
import io.github.lounode.ae2cs.common.machine.ResonatingInputOrganizer;
import io.github.lounode.ae2cs.common.recipe.circuit_etcher.CircuitEtcherRecipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * 谐振电路蚀刻工厂，使用九个输入槽和三个输出槽批量加工普通蚀刻配方。
 * 同一原料可以分散放在任意多个输入槽中，数量会被合并计算。
 */
public class ResonatingCircuitEtcherFactoryBlockEntity extends CircuitEtcherBlockEntity {

    private boolean organizeInputEnabled;
    private int organizeTickCounter;

    public ResonatingCircuitEtcherFactoryBlockEntity(BlockPos pos, BlockState blockState) {
        super(AECSBlockEntities.RESONATING_CIRCUIT_ETCHER_FACTORY_BLOCK_ENTITY.get(), pos, blockState,
                AECSBlocks.RESONATING_CIRCUIT_ETCHER_FACTORY_BLOCK, 9, 3);
    }

    public boolean isOrganizeInputEnabled() {
        return organizeInputEnabled;
    }

    public void setOrganizeInputEnabled(boolean enabled) {
        if (organizeInputEnabled == enabled) return;
        organizeInputEnabled = enabled;
        organizeTickCounter = 0;
        if (enabled) organizeInput();
        setChanged();
    }

    private void organizeInput() {
        if (getInputInv() instanceof ResonatingStackingInventory stackingInput) {
            // 三行分别对应 slot_1/2/3，整理时只在各自行内前移，避免跨行破坏槽位标签限制。
            ResonatingInputOrganizer.organize(stackingInput, 3);
        }
    }

    @Override
    protected void beforeRecipeTick() {
        if (!organizeInputEnabled) return;
        if (++organizeTickCounter < 20) return;
        organizeTickCounter = 0;
        organizeInput();
    }

    @Override
    public void saveAdditional(CompoundTag data, HolderLookup.Provider registries) {
        super.saveAdditional(data, registries);
        data.putBoolean("organize_input_enabled", organizeInputEnabled);
    }

    @Override
    public void loadTag(CompoundTag data, HolderLookup.Provider registries) {
        super.loadTag(data, registries);
        organizeInputEnabled = data.getBoolean("organize_input_enabled");
    }

    @Override
    protected TagKey<Item> getInputSlotTag(int slot) {
        return switch (slot / 3) {
            case 0 -> AECSTags.Items.CIRCUIT_ETCHER_SLOT_1;
            case 1 -> AECSTags.Items.CIRCUIT_ETCHER_SLOT_2;
            default -> AECSTags.Items.CIRCUIT_ETCHER_SLOT_3;
        };
    }

    @Override
    public boolean isValidInputSlot(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        boolean hasSlotTag = stack.is(AECSTags.Items.CIRCUIT_ETCHER_SLOT_1) ||
                stack.is(AECSTags.Items.CIRCUIT_ETCHER_SLOT_2) ||
                stack.is(AECSTags.Items.CIRCUIT_ETCHER_SLOT_3);
        return !hasSlotTag || stack.is(getInputSlotTag(slot));
    }

    @Override
    protected boolean isResonatingFactory() {
        return true;
    }

    @Override
    public int getParallelism() {
        return ResonatingFactoryParallelism.forCards(getUpgrades().getInstalledUpgrades(AECSItems.OVERLOAD_CARD));
    }

    @Override
    protected Optional<RecipeHolder<CircuitEtcherRecipe>> findRecipe(Level level) {
        return level.getRecipeManager().byType(AECSRecipeTypes.CIRCUIT_ETCHER.get()).stream()
                .filter(holder -> findRecipeMatch(holder.value()) != null)
                .findFirst();
    }

    /**
     * 工厂允许同一种原料分散在多个输入槽中：按槽位归属汇总数量，而不是要求单个槽位就满足配方数量。
     * 返回值仅作为“匹配成功”的标记（每个原料取其第一个归属槽位），真正的数量计算与扣除见下方覆写。
     */
    @Override
    protected int @Nullable [] findRecipeMatch(CircuitEtcherRecipe recipe) {
        int[] owners = assignSlots(recipe);
        if (owners == null) return null;
        int[] match = new int[recipe.required().size()];
        Arrays.fill(match, -1);
        for (int slot = 0; slot < owners.length; slot++) {
            int owner = owners[slot];
            if (owner >= 0 && match[owner] < 0) match[owner] = slot;
        }
        return match;
    }

    @Override
    protected int getAvailableBatch(CircuitEtcherRecipe recipe, int[] match, int limit) {
        int[] owners = assignSlots(recipe);
        if (owners == null) return 0;
        long[] totals = sumOwned(recipe, owners);
        int batch = limit;
        for (int i = 0; i < totals.length; i++) {
            batch = (int) Math.min(batch, totals[i] / recipe.required().get(i).count());
        }
        return batch;
    }

    @Override
    protected boolean consumeInputs(CircuitEtcherRecipe recipe, int[] match, int batch) {
        int[] owners = assignSlots(recipe);
        if (owners == null) return false;
        long[] totals = sumOwned(recipe, owners);
        long[] remaining = new long[totals.length];
        for (int i = 0; i < totals.length; i++) {
            remaining[i] = (long) recipe.required().get(i).count() * batch;
            if (totals[i] < remaining[i]) return false;
        }
        for (int slot = 0; slot < owners.length; slot++) {
            int owner = owners[slot];
            if (owner < 0 || remaining[owner] <= 0) continue;
            ItemStack stack = getInputInv().getStackInSlot(slot);
            int take = (int) Math.min(stack.getCount(), remaining[owner]);
            getInputInv().setItemDirect(slot, stack.copyWithCount(stack.getCount() - take));
            remaining[owner] -= take;
        }
        return true;
    }

    /**
     * 为每个输入槽分配其所属的配方原料下标（-1 表示不参与）。
     * 若某个槽位同时匹配多个原料，优先分给仍未凑够数量的原料。
     * 任一原料总量不足一次配方时返回 null。
     */
    private int @Nullable [] assignSlots(CircuitEtcherRecipe recipe) {
        List<SizedIngredient> required = recipe.required();
        if (required.isEmpty()) return null;
        int[] owners = new int[getInputInv().size()];
        long[] totals = new long[required.size()];
        for (int slot = 0; slot < owners.length; slot++) {
            owners[slot] = -1;
            ItemStack stack = getInputInv().getStackInSlot(slot);
            if (stack.isEmpty()) continue;
            int fallback = -1;
            for (int i = 0; i < required.size(); i++) {
                if (!required.get(i).ingredient().test(stack)) continue;
                if (fallback < 0) fallback = i;
                if (totals[i] < required.get(i).count()) {
                    owners[slot] = i;
                    break;
                }
            }
            if (owners[slot] < 0) owners[slot] = fallback;
            if (owners[slot] >= 0) totals[owners[slot]] += stack.getCount();
        }
        for (int i = 0; i < totals.length; i++) {
            if (totals[i] < required.get(i).count()) return null;
        }
        return owners;
    }

    private long[] sumOwned(CircuitEtcherRecipe recipe, int[] owners) {
        long[] totals = new long[recipe.required().size()];
        for (int slot = 0; slot < owners.length; slot++) {
            if (owners[slot] >= 0) totals[owners[slot]] += getInputInv().getStackInSlot(slot).getCount();
        }
        return totals;
    }
}
