package io.github.lounode.ae2cs.common.block.entity;

import io.github.lounode.ae2cs.AE2CrystalScience.Mods;
import io.github.lounode.ae2cs.api.cap.ProvideCaps;
import io.github.lounode.ae2cs.api.submenu.CustomReturnableSubMenuHost;
import io.github.lounode.ae2cs.common.init.AECSBlockEntities;
import io.github.lounode.ae2cs.common.init.AECSBlockProperties;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.init.AECSItems;
import io.github.lounode.ae2cs.common.init.AECSRecipeTypes;
import io.github.lounode.ae2cs.common.init.AECSTags;
import io.github.lounode.ae2cs.common.inventory.ResonatingFactoryUpgradeInventory;
import io.github.lounode.ae2cs.common.inventory.ResonatingStackingInventory;
import io.github.lounode.ae2cs.common.machine.MachineEnergyModel;
import io.github.lounode.ae2cs.common.machine.component.AppEngInvComponent;
import io.github.lounode.ae2cs.common.machine.component.InvPort;
import io.github.lounode.ae2cs.common.machine.component.SideConfigComponent;
import io.github.lounode.ae2cs.common.recipe.circuit_etcher.CircuitEtcherRecipe;
import io.github.lounode.ae2cs.common.recipe.input.ThreeItemStackRecipeInput;
import io.github.lounode.ae2cs.integration.dataenergistics.production.CrystalScienceProduction;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.core.definitions.AEItems;
import appeng.util.inv.AppEngInternalInventory;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.IItemHandler;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ProvideCaps(IItemHandler.class)
public class CircuitEtcherBlockEntity extends AENetworkedSelfPoweredBlockEntity implements IUpgradeableObject,
                                      CustomReturnableSubMenuHost {

    /**
     * 基础能量消耗，每tick 200AE，每多一个加速卡，则此数值翻倍，同时机器运行速率也翻倍。
     * <p>
     * 目前最大四张加速卡，则最大速率为16倍，同时最大每tick消耗也为16倍，即3200AE每tick
     */
    private static final double BASIC_ENERGY_COST_PER_TICK = 200;

    /**
     * 升级仓
     */
    private final IUpgradeInventory upgrades;

    /**
     * 当前执行的配方
     */
    private int speedCards = 0;
    private int overclockCards = 0;

    @Nullable
    private RecipeHolder<CircuitEtcherRecipe> activeRecipe;

    /**
     * 当前执行配方的id，在重新加载时保证机器运行进展不会因为配方检查被刷新掉
     */
    @Nullable
    private Identifier activeRecipeId;

    /**
     * activeRecipe 对应的槽位映射（required[i] 使用哪个输入槽 0/1/2）
     */
    private int @Nullable [] activeMatch;

    /**
     * 该配方需要的总能量
     */
    private int activeRecipeEnergyCost = 0;
    private int batchEnergyCost;

    /**
     * 当前配方进度
     */
    private double recipeProgress = 0;

    /**
     * 是否需要更新配方状态
     */
    private boolean needRefreshRecipeState = true;

    public CircuitEtcherBlockEntity(BlockPos pos, BlockState blockState) {
        this(AECSBlockEntities.CIRCUIT_ETCHER_BLOCK_ENTITY.get(), pos, blockState, AECSBlocks.CIRCUIT_ETCHER_BLOCK);
    }

    protected CircuitEtcherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, ItemLike upgradableItem) {
        this(type, pos, blockState, upgradableItem, 3, 1);
    }

    protected CircuitEtcherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState, ItemLike upgradableItem,
                                       int inputSlots, int outputSlots) {
        super(type, pos, blockState,
                upgradableItem == AECSBlocks.RESONATING_CIRCUIT_ETCHER_FACTORY_BLOCK ? 8_000_000 : 80_000,
                false, AccessRestriction.WRITE);
        upgrades = upgradableItem == AECSBlocks.RESONATING_CIRCUIT_ETCHER_FACTORY_BLOCK ? new ResonatingFactoryUpgradeInventory(upgradableItem, this::onUpgradesChanged,
                cards -> ResonatingStackingInventory.canReduceCapacity(cards, getInputInv(), getOutputInv())) : UpgradeInventories.forMachine(upgradableItem, 4, this::onUpgradesChanged);

        getMainNode().setIdlePowerUsage(0);

        AppEngInternalInventory inputInv = createInventory(inputSlots, () -> {
            needRefreshRecipeState = true;
            setChanged();
        }, true);
        AppEngInternalInventory outputInv = createInventory(outputSlots, this::setChanged, false);

        AppEngInvComponent invComponent = new AppEngInvComponent();
        invComponent.addPort(InvPort.INPUT, inputInv);
        invComponent.addPort(InvPort.WORK, inputInv);
        invComponent.addPort(InvPort.OUTPUT, outputInv);
        getMachineComponents().add(invComponent);
        getMachineComponents().add(new SideConfigComponent());
    }

    private AppEngInternalInventory createInventory(int slots, Runnable onChanged, boolean inputInventory) {
        if (upgrades instanceof ResonatingFactoryUpgradeInventory) {
            return new ResonatingStackingInventory(slots, this::getStackCapacity, onChanged) {

                @Override
                public boolean isItemValid(int slot, ItemStack stack) {
                    return (!inputInventory || isValidInputSlot(slot, stack)) && super.isItemValid(slot, stack);
                }
            };
        }
        return new AppEngInternalInventory(slots) {

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return (!inputInventory || isValidInputSlot(slot, stack)) && super.isItemValid(slot, stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                onChanged.run();
            }
        };
    }

    protected TagKey<Item> getInputSlotTag(int slot) {
        return switch (slot) {
            case 0 -> AECSTags.Items.CIRCUIT_ETCHER_SLOT_1;
            case 1 -> AECSTags.Items.CIRCUIT_ETCHER_SLOT_2;
            default -> AECSTags.Items.CIRCUIT_ETCHER_SLOT_3;
        };
    }

    public boolean isValidInputSlot(int slot, ItemStack stack) {
        return !stack.isEmpty() && stack.is(getInputSlotTag(slot));
    }

    public int getStackCapacity() {
        return 64 << (2 * upgrades.getInstalledUpgrades(AECSItems.RESONATING_STACKING_CARD));
    }

    public AppEngInternalInventory getInputInv() {
        return getMachineComponents().getService(AppEngInvComponent.class).port(InvPort.INPUT);
    }

    public AppEngInternalInventory getOutputInv() {
        return getMachineComponents().getService(AppEngInvComponent.class).port(InvPort.OUTPUT);
    }

    public int getActiveRecipeEnergyCost() {
        return batchEnergyCost;
    }

    public int getRecipeProgress() {
        return (int) Math.min(Integer.MAX_VALUE, Math.round(recipeProgress));
    }

    protected int getParallelism() {
        return 1;
    }

    protected boolean isResonatingFactory() {
        return false;
    }

    protected void updateEnergyCapacity() {
        if (isResonatingFactory()) {
            int stackingCards = Math.min(2, upgrades.getInstalledUpgrades(AECSItems.RESONATING_STACKING_CARD));
            setMaxEnergy(8_000_000.0 * (1L << (2 * stackingCards)));
        }
    }

    protected void beforeRecipeTick() {}

    public void checkActive(boolean active) {
        if (level == null || level.isClientSide()) return;
        BlockState state = getBlockState();
        if (state.hasProperty(AECSBlockProperties.ACTIVE) && state.getValue(AECSBlockProperties.ACTIVE) != active) {
            level.setBlock(worldPosition, getBlockState().setValue(AECSBlockProperties.ACTIVE, active), 2);
        }
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    private void onUpgradesChanged() {
        this.overclockCards = Math.min(upgrades.getMaxInstalled(AECSItems.OVERLOAD_CARD), upgrades.getInstalledUpgrades(AECSItems.OVERLOAD_CARD));
        this.speedCards = overclockCards > 0 ? 0 : Math.min(4, upgrades.getInstalledUpgrades(AEItems.SPEED_CARD));
        updateEnergyCapacity();
        saveChanges();
    }

    @Override
    public void serverTick() {
        super.serverTick();

        if (getLevel() == null || getLevel().isClientSide()) return;

        beforeRecipeTick();
        checkActive(getAECurrentPower() > 0);

        // 1) 更新/确认活动配方
        if (needRefreshRecipeState) {
            updateActiveRecipe();
            needRefreshRecipeState = false;
        }
        if (activeRecipe == null || activeMatch == null) {
            recipeProgress = 0;
            batchEnergyCost = 0;
            return;
        }

        Level level = getLevel();
        CircuitEtcherRecipe recipe = activeRecipe.value();
        ThreeItemStackRecipeInput input = ThreeItemStackRecipeInput.of(
                activeMatch.length > 0 ? getInputInv().getStackInSlot(activeMatch[0]) : ItemStack.EMPTY,
                activeMatch.length > 1 ? getInputInv().getStackInSlot(activeMatch[1]) : ItemStack.EMPTY,
                activeMatch.length > 2 ? getInputInv().getStackInSlot(activeMatch[2]) : ItemStack.EMPTY);
        ItemStack result = recipe.assemble(input);
        if (Mods.DATA_ENERGISTICS.isLoaded()) {
            result = CrystalScienceProduction.boost(result, upgrades);
        }
        if (result.isEmpty()) return;
        int batch = getAvailableBatch(recipe, activeMatch, getParallelism());
        ItemStack requested = result.copyWithCount(result.getCount() * batch);
        ItemStack remainder = Mods.DATA_ENERGISTICS.isLoaded() ? CrystalScienceProduction.insert(getOutputInv(), requested, true, upgrades) : getOutputInv().simulateAdd(requested);
        int outputRoom = requested.getCount() - remainder.getCount();
        batch = Math.min(batch, outputRoom / result.getCount());
        if (batch == 0) return;
        int baseEnergy = Math.max(1, activeRecipeEnergyCost);
        double targetEnergy = isResonatingFactory() ? MachineEnergyModel.factoryBatchEnergy(baseEnergy, batch, overclockCards) : MachineEnergyModel.ordinaryTotalEnergy(baseEnergy, speedCards, overclockCards);
        batchEnergyCost = (int) Math.ceil(targetEnergy);
        double energyPerTick = isResonatingFactory() ? MachineEnergyModel.factoryEnergyPerTick(baseEnergy, batch, overclockCards) : MachineEnergyModel.ordinaryEnergyPerTick(baseEnergy, speedCards, overclockCards);

        // 2) 若未完成：推进进度 + 扣能量
        if (recipeProgress < batchEnergyCost) {
            if (getAECurrentPower() <= 0) return;

            double neededEnergy = Math.min(energyPerTick, batchEnergyCost - recipeProgress);
            double actualCost = extractAEPower(neededEnergy, Actionable.MODULATE);
            recipeProgress = Math.min(recipeProgress + actualCost, batchEnergyCost);
            setChanged();
        }

        // 3) 已经完成：消耗资源并产出
        if (recipeProgress >= batchEnergyCost) {
            if (!consumeInputs(recipe, activeMatch, batch)) {
                // 输入不够：清缓存和状态，等待刷新
                recipeProgress = 0;
                activeRecipe = null;
                activeMatch = null;
                activeRecipeEnergyCost = 0;
                return;
            }

            ItemStack output = result.copyWithCount(result.getCount() * batch);
            if (Mods.DATA_ENERGISTICS.isLoaded()) {
                CrystalScienceProduction.insert(getOutputInv(), output, false, upgrades);
            } else {
                getOutputInv().addItems(output);
            }
            recipeProgress -= batchEnergyCost;
            setChanged();
        }
    }

    // 计算能量消耗（保留给子类扩展）
    private double getEnergyPerTick() {
        return MachineEnergyModel.ordinaryEnergyPerTick(activeRecipeEnergyCost, speedCards, overclockCards);
    }

    protected Optional<RecipeHolder<CircuitEtcherRecipe>> findRecipe(Level level) {
        var input = ThreeItemStackRecipeInput.of(
                getInputInv().getStackInSlot(0),
                getInputInv().getStackInSlot(1),
                getInputInv().getStackInSlot(2));

        return level.getServer().getRecipeManager().getRecipeFor(
                AECSRecipeTypes.CIRCUIT_ETCHER.get(),
                input,
                level);
    }

    protected int @Nullable [] findRecipeMatch(CircuitEtcherRecipe recipe) {
        return recipe.findMatch(ThreeItemStackRecipeInput.of(
                getInputInv().getStackInSlot(0),
                getInputInv().getStackInSlot(1),
                getInputInv().getStackInSlot(2)));
    }

    /**
     * 更新配方状态
     */
    private void updateActiveRecipe() {
        if (getLevel() == null || getLevel().isClientSide()) return;

        var opt = findRecipe(getLevel());

        // 没有任何匹配配方：清空状态
        if (opt.isEmpty()) {
            activeRecipe = null;
            activeMatch = null;
            activeRecipeEnergyCost = 0;
            recipeProgress = 0;
            return;
        }

        var holder = opt.get();
        var recipe = holder.value();

        int[] match = findRecipeMatch(recipe);
        if (match == null) {
            // 理论上不该发生（因为 getRecipeFor 已经匹配过），但保底
            activeRecipe = null;
            activeMatch = null;
            activeRecipeEnergyCost = 0;
            recipeProgress = 0;
            return;
        }

        // 配方未变：保持进度，仅刷新 match/time
        if (activeRecipe != null && activeRecipe.id().equals(holder.id())) {
            activeMatch = match;
            activeRecipeEnergyCost = recipe.energyCost();
            return;
        }

        // 配方变了：切换配方，重置进度
        activeRecipe = holder;
        activeMatch = match;
        activeRecipeEnergyCost = recipe.energyCost();
        recipeProgress = 0;
    }

    /**
     * 计算当前输入最多能执行多少批次（不超过 limit）
     */
    protected int getAvailableBatch(CircuitEtcherRecipe recipe, int[] match, int limit) {
        int batch = limit;
        for (int i = 0; i < match.length; i++) {
            batch = Math.min(batch, getInputInv().getStackInSlot(match[i]).getCount() / recipe.required().get(i).count());
        }
        return batch;
    }

    /**
     * 尝试从输入槽中按照match提供的索引表来抽取当前配方所需资源，如果都能成功则返回true
     */
    protected boolean consumeInputs(CircuitEtcherRecipe recipe, int[] match, int batch) {
        List<SizedIngredient> required = recipe.required();
        // 先进行模拟抽取
        for (int i = 0; i < required.size(); i++) {
            int slot = match[i];
            int amount = required.get(i).count() * batch;

            if (getInputInv().getStackInSlot(slot).getCount() < amount) return false;
        }

        // 执行扣除
        for (int i = 0; i < required.size(); i++) {
            int slot = match[i];
            int amount = required.get(i).count() * batch;

            ItemStack stack = getInputInv().getStackInSlot(slot);
            getInputInv().setItemDirect(slot, stack.copyWithCount(stack.getCount() - amount));
        }
        return true;
    }

    @Override
    public void saveAdditional(ValueOutput data) {
        super.saveAdditional(data);
        upgrades.writeToNBT(data, "upgrades");
        data.putDouble("recipe_progress", recipeProgress);
        if (activeRecipe != null) {
            data.putString("active_recipe_id", activeRecipe.id().toString());
        }
    }

    @Override
    public void loadTag(ValueInput data) {
        super.loadTag(data);
        upgrades.readFromNBT(data, "upgrades");
        recipeProgress = data.getDoubleOr("recipe_progress", 0);
        data.getString("active_recipe_id").ifPresent(id -> activeRecipeId = Identifier.parse(id));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        onUpgradesChanged();
        if (activeRecipeId != null && level != null) {
            Optional<RecipeHolder<?>> opt = level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, activeRecipeId));
            opt.ifPresent(recipeHolder -> activeRecipe = (RecipeHolder<CircuitEtcherRecipe>) recipeHolder);
        }
        updateActiveRecipe();
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        if (upgrades instanceof ResonatingFactoryUpgradeInventory) {
            List<ItemStack> raw = new ArrayList<>();
            super.addAdditionalDrops(level, pos, raw);
            ResonatingStackingInventory.splitDrops(raw, drops);
        } else {
            super.addAdditionalDrops(level, pos, drops);
        }
        for (ItemStack stack : upgrades) {
            drops.add(stack);
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        upgrades.clear();
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getItemFromBlockEntity());
    }
}
