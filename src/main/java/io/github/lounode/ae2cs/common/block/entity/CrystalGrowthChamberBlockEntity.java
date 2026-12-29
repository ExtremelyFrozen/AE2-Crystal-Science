package io.github.lounode.ae2cs.common.block.entity;

import io.github.lounode.ae2cs.AE2CrystalScience.Mods;
import io.github.lounode.ae2cs.api.cap.ProvideCaps;
import io.github.lounode.ae2cs.api.submenu.CustomReturnableSubMenuHost;
import io.github.lounode.ae2cs.common.init.*;
import io.github.lounode.ae2cs.common.machine.MachineEnergyModel;
import io.github.lounode.ae2cs.common.machine.component.AppEngInvComponent;
import io.github.lounode.ae2cs.common.machine.component.InvPort;
import io.github.lounode.ae2cs.common.machine.component.SideConfigComponent;
import io.github.lounode.ae2cs.common.recipe.crystal_growth.CrystalGrowthRules;
import io.github.lounode.ae2cs.common.recipe.mother_rock_growth.MotherRockGrowthRecipe;
import io.github.lounode.ae2cs.common.recipe.mother_rock_growth.MotherRockGrowthRules;
import io.github.lounode.ae2cs.integration.dataenergistics.production.CrystalScienceProduction;
import io.github.lounode.ae2cs.integration.growthaccelerator.GrowthAcceleratorCompat;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.storage.IStorageService;
import appeng.api.storage.MEStorage;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.blockentity.networking.CableBusBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.decorative.solid.BuddingCertusQuartzBlock;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

import org.jetbrains.annotations.Nullable;

import java.util.List;

@ProvideCaps(IItemHandler.class)
public class CrystalGrowthChamberBlockEntity extends AENetworkedSelfPoweredBlockEntity implements IUpgradeableObject,
                                             CustomReturnableSubMenuHost {

    /**
     * 晶体催生仓提供的基础生长值
     */
    private static final int growthProgressBase = 1;

    /**
     * 每张加速卡提供的生长值
     */
    private static final int growthProgressPerSpeedCard = 1;

    /**
     * 周围每个催生器提供的生长值，兼容拓展模组时按档位加权
     */
    private static final int growthProgressPerGrowth = 1;

    /**
     * 每个工作消耗的AE能量，每张加速卡再额外增加一次该数值
     */
    private static final double energyPerGrowth = 100;

    /**
     * 周围六个方向晶体催生器累计提供的生长值
     */
    private int growthNum = 0;

    // 升级卡仓 4卡槽 包含四个加速卡
    private final IUpgradeInventory upgrades;

    private int workTickCountDown = 10;
    private int speedCards = 0;
    private int overclockCards = 0;
    private int acceleratorTargetStage = 3;

    /**
     * The accelerator's slot inventory is server-side machine data and is not guaranteed to
     * be present on the client. Keep this compact render-only copy synchronized explicitly.
     */
    @Nullable
    private Block acceleratorDisplayBlock;

    public CrystalGrowthChamberBlockEntity(BlockPos pos, BlockState state) {
        super(AECSBlockEntities.CRYSTAL_GROWTH_CHAMBER.get(), pos, state,
                40000, false, AccessRestriction.WRITE);

        getMainNode().setIdlePowerUsage(0.0);

        boolean accelerator = state.is(AECSBlocks.CRYSTAL_GROWTH_ACCELERATOR_BLOCK.get());
        this.upgrades = UpgradeInventories.forMachine(
                accelerator ? AECSBlocks.CRYSTAL_GROWTH_ACCELERATOR_BLOCK : AECSBlocks.CRYSTAL_GROWTH_CHAMBER_BLOCK,
                4,
                this::onUpgradesChanged);
        AppEngInternalInventory inventory = new AppEngInternalInventory(accelerator ? 1 : 54) {

            @Override
            protected void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                setChanged();
                if (accelerator && level != null && !level.isClientSide()) {
                    updateAcceleratorDisplayBlock();
                    checkActive(!getStackInSlot(0).isEmpty());
                    markForUpdate();
                }
            }
        };
        if (accelerator) {
            // A catalyst is consumed/degraded as one physical mother rock. Stacking here
            // would make the rendered top and the per-cycle degradation ambiguous.
            inventory.setMaxStackSize(0, 1);
        }
        inventory.setFilter(new IAEItemFilter() {

            // 这里限定只允许水晶种子进入，但不限制输出，以便UI中能手动拿取任意物品
            @Override
            public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                return stack != null && !stack.isEmpty() && (accelerator ? isAcceleratorInput(level, stack) : CrystalGrowthRules.canEnterGrowthSlot(level, stack));
            }
        });

        FilteredInternalInventory exposeInv = new FilteredInternalInventory(inventory, new IAEItemFilter() {

            @Override
            public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                return stack != null && !stack.isEmpty() && (accelerator ? isAcceleratorInput(level, stack) : CrystalGrowthRules.canEnterGrowthSlot(level, stack));
            }

            @Override
            public boolean allowExtract(InternalInventory inv, int slot, int amount) {
                return accelerator || !CrystalGrowthRules.isGrowable(level, inv.getStackInSlot(slot));
            }
        });

        AppEngInvComponent invComponent = new AppEngInvComponent();
        invComponent.addPort(InvPort.WORK, inventory);
        getMachineComponents().add(invComponent);
        invComponent.setWrap(InvPort.WORK, exposeInv);
        getMachineComponents().add(new SideConfigComponent());
    }

    /**
     * 取当前网络的MEStorage
     */
    public @Nullable MEStorage getNetworkInventory() {
        IGrid grid = getMainNode().getGrid();
        if (grid == null) return null;
        IStorageService ss = grid.getStorageService();
        return ss != null ? ss.getInventory() : null;
    }

    /**
     * 存储槽
     */
    public InternalInventory getInternalInventory() {
        return getMachineComponents().getService(AppEngInvComponent.class).port(InvPort.WORK);
    }

    public void checkActive(boolean active) {
        if (level == null || level.isClientSide()) return;
        BlockState state = getBlockState();
        if (state.hasProperty(AECSBlockProperties.ACTIVE) && state.getValue(AECSBlockProperties.ACTIVE) != active) {
            level.setBlock(worldPosition, getBlockState().setValue(AECSBlockProperties.ACTIVE, active), 2);
        }
    }

    private void updateAcceleratorDisplayBlock() {
        if (!isAccelerator()) {
            acceleratorDisplayBlock = null;
            return;
        }

        ItemStack stack = getInternalInventory().getStackInSlot(0);
        Block block = stack.isEmpty() ? null : Block.byItem(stack.getItem());
        acceleratorDisplayBlock = block != null && isAcceleratorDisplayBlock(level, block, stack) ? block : null;
    }

    private static boolean isAcceleratorDisplayBlock(@Nullable Level level, Block block, ItemStack stack) {
        return isAcceleratorInput(level, stack) || MotherRockGrowthRules.isDecayTarget(level, block);
    }

    @Nullable
    public Block getAcceleratorDisplayBlock() {
        return acceleratorDisplayBlock;
    }

    public boolean hasAcceleratorCatalyst() {
        return acceleratorDisplayBlock != null && isAcceleratorInput(level, acceleratorDisplayBlock.asItem().getDefaultInstance());
    }

    /* 对外返回升级仓 */
    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    public int getAcceleratorTargetStage() {
        return acceleratorTargetStage;
    }

    public void setAcceleratorTargetStage(int stage) {
        if (level == null || level.isClientSide() || !isAccelerator()) {
            return;
        }
        acceleratorTargetStage = Math.clamp(stage, 0, 3);
        setChanged();
        markForUpdate();
    }

    // The machine inventory is handled by the AE2 base class; upgrades are not.
    @Override
    public void saveAdditional(ValueOutput tag) {
        super.saveAdditional(tag);
        this.upgrades.writeToNBT(tag, "upgrades");
        tag.putInt("accelerator_target_stage", acceleratorTargetStage);
    }

    @Override
    public void loadTag(ValueInput tag) {
        super.loadTag(tag);
        String upgradeKey = tag.childrenList("upgrades").isPresent() ? "upgrades" : "interface_upgrades";
        this.upgrades.readFromNBT(tag, upgradeKey);
        acceleratorTargetStage = tag.getInt("accelerator_target_stage").map(v -> Math.clamp(v, 0, 3)).orElse(3);
    }

    // load完成之后，且level被注入后
    @Override
    public void onLoad() {
        super.onLoad();
        onUpgradesChanged(); // 加载后刷新一次升级状态
        updateGrowthNum();
        if (isAccelerator() && level != null && !level.isClientSide()) {
            updateAcceleratorDisplayBlock();
            markForUpdate();
        }
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeBoolean(acceleratorDisplayBlock != null);
        if (acceleratorDisplayBlock != null) {
            data.writeIdentifier(BuiltInRegistries.BLOCK.getKey(acceleratorDisplayBlock));
        }
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        boolean redraw = super.readFromStream(data);
        Block previous = acceleratorDisplayBlock;
        acceleratorDisplayBlock = data.readBoolean() ? BuiltInRegistries.BLOCK.get(data.readIdentifier()).map(net.minecraft.core.Holder.Reference::value).orElse(null) : null;
        return redraw || previous != acceleratorDisplayBlock;
    }

    private void onUpgradesChanged() {
        this.overclockCards = Math.min(2, upgrades.getInstalledUpgrades(AECSItems.OVERLOAD_CARD));
        this.speedCards = overclockCards > 0 ? 0 : upgrades.getInstalledUpgrades(AEItems.SPEED_CARD);
        this.workTickCountDown = Math.min(workTickCountDown, getWorkInterval());
        setChanged();
    }

    private int getWorkInterval() {
        if (overclockCards > 0) {
            return overclockCards == 1 ? 4 : 1;
        }
        if (isAccelerator() && speedCards > 0) {
            return Math.max(1, 10 >> Math.min(speedCards, 3));
        }
        return 10;
    }

    @Override
    public void serverTick() {
        super.serverTick();

        if (level == null || level.isClientSide()) return;

        if (isAccelerator()) {
            serverTickAccelerator();
            return;
        }

        --workTickCountDown;
        if (workTickCountDown > 0) return;

        if (level.getRandom().nextFloat() < 0.1F)
            updateGrowthNum();

        checkActive(getAECurrentPower() > 0);

        double energyCost = MachineEnergyModel.ordinaryTotalEnergy(energyPerGrowth, speedCards, overclockCards);
        if (getAECurrentPower() < energyCost) return;

        int growthTick = growthProgressBase + speedCards * growthProgressPerSpeedCard + growthNum * growthProgressPerGrowth;

        boolean worked = false;
        for (int i = 0; i < getInternalInventory().size(); ++i) {
            ItemStack stack = getInternalInventory().getStackInSlot(i);
            if (stack.isEmpty() || !CrystalGrowthRules.isGrowable(level, stack)) continue;

            worked = true;
            ItemStack result = CrystalGrowthRules.grow(level, stack, growthTick * 10);
            if (Mods.DATA_ENERGISTICS.isLoaded() && result.getItem() != stack.getItem() && !result.has(AECSDataComponents.GROW_RECIPE)) {
                result = CrystalScienceProduction.boost(result, upgrades);
            }
            getInternalInventory().setItemDirect(i, result);
        }
        if (worked)
            extractAEPower(energyCost, Actionable.MODULATE);

        setChanged();

        workTickCountDown = getWorkInterval();
    }

    private boolean isAccelerator() {
        return getBlockState().is(AECSBlocks.CRYSTAL_GROWTH_ACCELERATOR_BLOCK.get());
    }

    static boolean isAcceleratorInput(@Nullable Level level, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Block block = Block.byItem(stack.getItem());
        if (isBuiltinMotherRock(block)) {
            return true;
        }
        return MotherRockGrowthRules.findRecipe(level, block) != null;
    }

    private static boolean isBuiltinMotherRock(Block block) {
        return block instanceof io.github.lounode.ae2cs.common.block.CrystalMotherRockBlock || block instanceof BuddingCertusQuartzBlock || block == Blocks.BUDDING_AMETHYST;
    }

    private void serverTickAccelerator() {
        ItemStack stack = getInternalInventory().getStackInSlot(0);
        boolean powered = getAECurrentPower() > 0;
        checkActive(powered);

        --workTickCountDown;
        if (workTickCountDown > 0) return;
        workTickCountDown = getWorkInterval();

        if (!isAcceleratorInput(level, stack)) {
            return;
        }

        double energyCost = MachineEnergyModel.ordinaryTotalEnergy(energyPerGrowth, speedCards, overclockCards);
        if (getAECurrentPower() < energyCost) {
            return;
        }

        Block block = Block.byItem(stack.getItem());
        if (!forceAcceleratorGrowth(block)) {
            return;
        }

        extractAEPower(energyCost, Actionable.MODULATE);
        var decay = motherRockDecay(level, block);
        ItemStack degraded = decay != null && decay.roll(level.getRandom()) ? new ItemStack(decay.result(), stack.getCount()) : ItemStack.EMPTY;
        if (!degraded.isEmpty()) {
            getInternalInventory().setItemDirect(0, degraded);
            updateAcceleratorDisplayBlock();
            markForUpdate();
        }
        checkActive(true);
        setChanged();
    }

    private boolean forceAcceleratorGrowth(Block block) {
        if (block instanceof io.github.lounode.ae2cs.common.block.CrystalMotherRockBlock motherRock) {
            return motherRock.forceTopGrowth((net.minecraft.server.level.ServerLevel) level, worldPosition,
                    acceleratorTargetStage);
        }

        MotherRockGrowthRecipe recipe = motherRecipe(block);
        if (recipe == null) {
            return false;
        }
        MotherRockGrowthRecipe.Stages stages = recipe.stages();
        return growUp(
                MotherRockGrowthRules.block(stages.small()),
                MotherRockGrowthRules.block(stages.medium()),
                MotherRockGrowthRules.block(stages.large()),
                MotherRockGrowthRules.block(stages.cluster()),
                acceleratorTargetStage);
    }

    private @Nullable MotherRockGrowthRecipe motherRecipe(Block block) {
        var holder = MotherRockGrowthRules.findRecipe(level, block);
        return holder == null ? null : holder.value();
    }

    private boolean growUp(@Nullable Block small, @Nullable Block medium, @Nullable Block large, @Nullable Block cluster,
                           int targetStage) {
        if (small == null || medium == null || large == null || cluster == null || level == null) {
            return false;
        }

        BlockPos targetPos = worldPosition.above();
        BlockState targetState = level.getBlockState(targetPos);

        // 顺序检查生长阶段：母岩 → 小 → 中 → 大 → 完整
        // targetStage: 0=Small, 1=Medium, 2=Large, 3=Cluster (最大允许的阶段)
        Block nextStage;
        if (io.github.lounode.ae2cs.common.block.CrystalMotherRockBlock.canClusterGrowAtState(targetState)) {
            // 空气上可以生长小阶段（总是允许）
            nextStage = small;
        } else if (facesUp(targetState, small)) {
            if (targetStage < 1) return false;  // targetStage < 1 时停止在小阶段
            nextStage = medium;
        } else if (facesUp(targetState, medium)) {
            if (targetStage < 2) return false;  // targetStage < 2 时停止在中阶段
            nextStage = large;
        } else if (facesUp(targetState, large)) {
            if (targetStage < 3) return false;  // targetStage < 3 时停止在大阶段
            nextStage = cluster;
        } else {
            return false;
        }

        BlockState nextState = nextStage.defaultBlockState();
        if (!nextState.hasProperty(net.minecraft.world.level.block.AmethystClusterBlock.FACING) ||
                !nextState.hasProperty(net.minecraft.world.level.block.AmethystClusterBlock.WATERLOGGED)) {
            return false;
        }
        nextState = nextState
                .setValue(net.minecraft.world.level.block.AmethystClusterBlock.FACING, Direction.UP)
                .setValue(net.minecraft.world.level.block.AmethystClusterBlock.WATERLOGGED,
                        targetState.getFluidState().getType() == net.minecraft.world.level.material.Fluids.WATER);
        level.setBlockAndUpdate(targetPos, nextState);
        return true;
    }

    private static boolean facesUp(BlockState state, Block block) {
        return state.is(block) && state.hasProperty(net.minecraft.world.level.block.AmethystClusterBlock.FACING) && state.getValue(net.minecraft.world.level.block.AmethystClusterBlock.FACING) == Direction.UP;
    }

    static ItemStack growthProduct(@Nullable Level level, Block block, int stage) {
        if (stage < 0 || stage > 3) {
            return ItemStack.EMPTY;
        }
        MotherRockGrowthRecipe recipe = motherRecipeStatic(level, block);
        if (recipe != null) {
            return MotherRockGrowthRules.itemStack(recipe.stages().get(stage));
        }
        return legacyGrowthProduct(block, stage);
    }

    private static ItemStack legacyGrowthProduct(Block block, int stage) {
        Block result;
        if (block instanceof io.github.lounode.ae2cs.common.block.CrystalMotherRockBlock rock) {
            var stages = rock.growthSequence().stageIds();
            result = BuiltInRegistries.BLOCK.getOptional(stages.get(Math.min(stage, stages.size() - 1))).orElse(null);
        } else if (block instanceof BuddingCertusQuartzBlock) {
            result = switch (stage) {
                case 0 -> AEBlocks.SMALL_QUARTZ_BUD.block();
                case 1 -> AEBlocks.MEDIUM_QUARTZ_BUD.block();
                case 2 -> AEBlocks.LARGE_QUARTZ_BUD.block();
                default -> AEBlocks.QUARTZ_CLUSTER.block();
            };
        } else if (block == Blocks.BUDDING_AMETHYST) {
            result = switch (stage) {
                case 0 -> Blocks.SMALL_AMETHYST_BUD;
                case 1 -> Blocks.MEDIUM_AMETHYST_BUD;
                case 2 -> Blocks.LARGE_AMETHYST_BUD;
                default -> Blocks.AMETHYST_CLUSTER;
            };
        } else {
            return ItemStack.EMPTY;
        }
        return result == null ? ItemStack.EMPTY : new ItemStack(result);
    }

    private static @Nullable MotherRockGrowthRecipe motherRecipeStatic(@Nullable Level level, Block block) {
        var holder = MotherRockGrowthRules.findRecipe(level, block);
        return holder == null ? null : holder.value();
    }

    record MotherRockDecay(Block result, double chance) {

        boolean roll(net.minecraft.util.RandomSource random) {
            return random.nextDouble() < chance;
        }
    }

    @Nullable
    static MotherRockDecay motherRockDecay(@Nullable Level level, Block block) {
        Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
        MotherRockGrowthRecipe recipe = motherRecipeStatic(level, block);
        if (recipe != null) {
            MotherRockGrowthRecipe.Decay decay = recipe.decayFor(blockId);
            if (decay == null || decay.chance() <= 0.0D) {
                return null;
            }
            Block result = MotherRockGrowthRules.block(decay.result());
            return result == null ? null : new MotherRockDecay(result, decay.chance());
        }

        // Keep vanilla/AE2 behavior available while recipes are not yet loaded.
        Block degraded = null;
        double chance = 0.0D;
        if (block == AEBlocks.FLAWED_BUDDING_QUARTZ.block()) {
            degraded = AEBlocks.CHIPPED_BUDDING_QUARTZ.block();
            chance = 1.0D / BuddingCertusQuartzBlock.DECAY_CHANCE;
        } else if (block == AEBlocks.CHIPPED_BUDDING_QUARTZ.block()) {
            degraded = AEBlocks.DAMAGED_BUDDING_QUARTZ.block();
            chance = 1.0D / BuddingCertusQuartzBlock.DECAY_CHANCE;
        } else if (block == AEBlocks.DAMAGED_BUDDING_QUARTZ.block()) {
            degraded = AEBlocks.QUARTZ_BLOCK.block();
            chance = 1.0D / BuddingCertusQuartzBlock.DECAY_CHANCE;
        }
        return degraded == null || chance <= 0.0D ? null : new MotherRockDecay(degraded, chance);
    }

    /**
     * 汇总周围晶体催生器提供的生长值
     */
    public void updateGrowthNum() {
        if (level == null || level.isClientSide()) return;

        growthNum = 0;
        boolean boostedCounted = false;
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = getBlockPos().relative(dir);
            BlockState state = level.getBlockState(neighborPos);
            int acceleratorValue = GrowthAcceleratorCompat.growthValue(state);
            if (acceleratorValue > 0) {
                if (GrowthAcceleratorCompat.isSinglePerTarget(state)) {
                    if (boostedCounted) continue;
                    boostedCounted = true;
                }
                growthNum += acceleratorValue;
            } else if (level.getBlockEntity(neighborPos) instanceof IUpgradeableObject upgradeableObject) {
                if (upgradeableObject.isUpgradedWith(AECSItems.crystalGrowthCard))
                    growthNum++;
            } else if (level.getBlockEntity(neighborPos) instanceof CableBusBlockEntity cabe) {
                if (cabe.getCableBus().getPart(dir.getOpposite()) instanceof IUpgradeableObject upgradeableObject &&
                        upgradeableObject.isUpgradedWith(AECSItems.crystalGrowthCard))
                    growthNum++;
            }
        }
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);

        for (ItemStack stack : upgrades) {
            if (stack.isEmpty()) continue;
            drops.add(stack.copy());
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.upgrades.clear();
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getItemFromBlockEntity());
    }
}
