package io.github.lounode.ae2cs.common.block.entity;

import io.github.lounode.ae2cs.api.cap.ProvideCaps;
import io.github.lounode.ae2cs.api.submenu.CustomReturnableSubMenuHost;
import io.github.lounode.ae2cs.common.init.AECSBlockEntities;
import io.github.lounode.ae2cs.common.init.AECSBlockProperties;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.init.AECSItems;
import io.github.lounode.ae2cs.common.init.AECSRecipeTypes;
import io.github.lounode.ae2cs.common.machine.MachineEnergyModel;
import io.github.lounode.ae2cs.common.machine.MachineFluidHost;
import io.github.lounode.ae2cs.common.machine.MachineFluidTanks;
import io.github.lounode.ae2cs.common.machine.component.AppEngInvComponent;
import io.github.lounode.ae2cs.common.machine.component.InvPort;
import io.github.lounode.ae2cs.common.machine.component.SideConfigComponent;
import io.github.lounode.ae2cs.common.recipe.crystal_infuser.CrystalInfuserRecipe;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.blockentity.misc.ChargerRecipes;
import appeng.core.definitions.AEItems;
import appeng.recipes.handlers.ChargerRecipe;
import appeng.util.inv.AppEngInternalInventory;

import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@ProvideCaps(IItemHandler.class)
@ProvideCaps(IFluidHandler.class)
public class CrystalInfuserBlockEntity extends AENetworkedSelfPoweredBlockEntity implements IUpgradeableObject,
                                       CustomReturnableSubMenuHost,
                                       MachineFluidHost {

    private static final double BASIC_ENERGY_COST_PER_TICK = 200;
    private static final int FLUID_PER_OPERATION = 1000;
    /** AE2 充能器每份配方消耗的能量。 */
    private static final int CHARGER_RECIPE_ENERGY_COST = 1600;

    private final IUpgradeInventory upgrades = UpgradeInventories.forMachine(AECSBlocks.CRYSTAL_INFUSER_BLOCK,
            4, this::onUpgradesChanged);

    private final MachineFluidTanks fluidTanks = new MachineFluidTanks(16_000,
            () -> {
                needRefreshRecipeState = true;
                setChanged();
            }, this::setChanged);

    private int speedCards = 0;
    private int overclockCards;

    @Nullable
    private ActiveRecipe activeRecipe;

    @Nullable
    private Identifier activeRecipeId;

    private int activeRecipeEnergyCost;
    private int recipeProgress;
    private boolean needRefreshRecipeState = true;

    public CrystalInfuserBlockEntity(BlockPos pos, BlockState blockState) {
        super(AECSBlockEntities.CRYSTAL_INFUSER_BLOCK_ENTITY.get(), pos, blockState,
                128000, false, AccessRestriction.WRITE);
        getMainNode().setIdlePowerUsage(0);

        AppEngInternalInventory input = new AppEngInternalInventory(1) {

            @Override
            protected void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                needRefreshRecipeState = true;
                setChanged();
            }
        };
        AppEngInternalInventory output = new AppEngInternalInventory(4) {

            @Override
            protected void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                setChanged();
            }
        };

        AppEngInvComponent invComponent = new AppEngInvComponent();
        invComponent.addPort(InvPort.INPUT, input);
        invComponent.addPort(InvPort.WORK, input);
        invComponent.addPort(InvPort.OUTPUT, output);
        getMachineComponents().add(invComponent);
        getMachineComponents().add(new SideConfigComponent());
    }

    public AppEngInternalInventory getInputInv() {
        return getMachineComponents().getService(AppEngInvComponent.class).port(InvPort.INPUT);
    }

    public AppEngInternalInventory getOutputInv() {
        return getMachineComponents().getService(AppEngInvComponent.class).port(InvPort.OUTPUT);
    }

    public MachineFluidTanks getFluidTanks() {
        return fluidTanks;
    }

    @Override
    public IFluidHandler getFluidHandler() {
        return fluidTanks;
    }

    public int getRecipeProgress() {
        return recipeProgress;
    }

    public int getActiveRecipeEnergyCost() {
        return activeRecipe == null ? 0 : (int) MachineEnergyModel.ordinaryTotalEnergy(activeRecipeEnergyCost, speedCards, overclockCards);
    }

    public void checkActive(boolean active) {
        if (level == null || level.isClientSide()) return;
        BlockState state = getBlockState();
        if (state.hasProperty(AECSBlockProperties.ACTIVE) && state.getValue(AECSBlockProperties.ACTIVE) != active) {
            level.setBlock(worldPosition, state.setValue(AECSBlockProperties.ACTIVE, active), 2);
        }
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    private void onUpgradesChanged() {
        overclockCards = Math.min(2, upgrades.getInstalledUpgrades(AECSItems.OVERLOAD_CARD));
        speedCards = overclockCards > 0 ? 0 : Math.min(4, upgrades.getInstalledUpgrades(AEItems.SPEED_CARD));
        saveChanges();
    }

    @Override
    public void serverTick() {
        super.serverTick();
        if (level == null || level.isClientSide()) return;

        if (needRefreshRecipeState) {
            updateActiveRecipe();
            needRefreshRecipeState = false;
        }
        checkActive(activeRecipe != null && getAECurrentPower() > 0 && fluidTanks.input().getFluid().is(net.minecraft.world.level.material.Fluids.WATER) && fluidTanks.input().getFluidAmount() >= FLUID_PER_OPERATION);

        if (activeRecipe == null) {
            recipeProgress = 0;
            return;
        }

        ActiveRecipe recipe = activeRecipe;
        List<ItemStack> outputPlan = planOutputInsertion(recipe.results());
        if (outputPlan == null) return;
        int requiredEnergy = getActiveRecipeEnergyCost();
        if (recipeProgress < requiredEnergy) {
            if (getAECurrentPower() <= 0 || !fluidTanks.input().getFluid().is(net.minecraft.world.level.material.Fluids.WATER) || fluidTanks.input().getFluidAmount() < FLUID_PER_OPERATION) return;

            double neededEnergy = Math.min(Math.ceil(getEnergyPerTick()), requiredEnergy - recipeProgress);
            double actualCost = extractAEPower(neededEnergy, Actionable.MODULATE);
            recipeProgress = Math.min(recipeProgress + (int) actualCost, requiredEnergy);
            setChanged();
        }

        if (recipeProgress >= requiredEnergy) {
            FluidStack fluidResult = recipe.fluidOutput();
            if (!fluidResult.isEmpty() && fluidTanks.output().fill(fluidResult, IFluidHandler.FluidAction.SIMULATE) < fluidResult.getAmount()) return;
            if (!consumeInput(recipe)) {
                clearRecipeState();
                return;
            }

            if (recipe.consumesWater()) {
                fluidTanks.input().drain(FLUID_PER_OPERATION, IFluidHandler.FluidAction.EXECUTE);
            }
            if (!fluidResult.isEmpty()) fluidTanks.output().fill(fluidResult, IFluidHandler.FluidAction.EXECUTE);
            commitOutputPlan(outputPlan);
            recipeProgress = 0;
            setChanged();
        }
    }

    private double getEnergyPerTick() {
        return MachineEnergyModel.ordinaryEnergyPerTick(activeRecipeEnergyCost, speedCards, overclockCards);
    }

    private void updateActiveRecipe() {
        if (level == null || level.isClientSide()) return;

        ItemStack inputStack = getInputInv().getStackInSlot(0);
        ActiveRecipe match = findNativeRecipe(inputStack);
        if (match == null) {
            match = findChargerRecipe(inputStack);
        }
        if (match == null) {
            clearRecipeState();
            return;
        }

        if (activeRecipe == null || !activeRecipe.id().equals(match.id())) {
            recipeProgress = 0;
        }
        activeRecipe = match;
        activeRecipeEnergyCost = match.energyCost();
    }

    @Nullable
    private ActiveRecipe findNativeRecipe(ItemStack inputStack) {
        return level.getServer().getRecipeManager().getRecipeFor(
                AECSRecipeTypes.CRYSTAL_INFUSER.get(), new SingleRecipeInput(inputStack), level)
                .map(this::toActiveRecipe)
                .orElse(null);
    }

    @Nullable
    private ActiveRecipe findChargerRecipe(ItemStack inputStack) {
        if (inputStack.isEmpty() || !(level instanceof ServerLevel serverLevel)) return null;
        for (RecipeHolder<ChargerRecipe> holder : ChargerRecipes.getRecipes(serverLevel)) {
            if (holder.value().ingredient().test(inputStack)) {
                return toActiveRecipe(holder);
            }
        }
        return null;
    }

    @Nullable
    private ActiveRecipe toActiveRecipe(RecipeHolder<?> holder) {
        if (holder.value() instanceof CrystalInfuserRecipe recipe) {
            return new ActiveRecipe(holder.id().identifier(), recipe.input().ingredient(), recipe.input().count(),
                    recipe.results(), recipe.fluidOutput(), recipe.energyCost(), true);
        }
        if (holder.value() instanceof ChargerRecipe recipe) {
            ItemStack result = recipe.result().create();
            if (result.isEmpty()) return null;
            return new ActiveRecipe(holder.id().identifier(), recipe.ingredient(), 1,
                    List.of(result), FluidStack.EMPTY, CHARGER_RECIPE_ENERGY_COST, false);
        }
        return null;
    }

    private void clearRecipeState() {
        activeRecipe = null;
        activeRecipeEnergyCost = 0;
        recipeProgress = 0;
    }

    private boolean consumeInput(ActiveRecipe recipe) {
        ItemStack extracted = getInputInv().extractItem(0, recipe.inputCount(), true);
        if (extracted.getCount() < recipe.inputCount() || !recipe.input().test(extracted)) return false;
        getInputInv().extractItem(0, recipe.inputCount(), false);
        return true;
    }

    @Nullable
    private List<ItemStack> planOutputInsertion(List<ItemStack> results) {
        AppEngInternalInventory simulated = new AppEngInternalInventory(4);
        for (int slot = 0; slot < simulated.size(); slot++) {
            simulated.setItemDirect(slot, getOutputInv().getStackInSlot(slot).copy());
        }
        for (ItemStack result : results) {
            if (!simulated.addItems(result.copy(), false).isEmpty()) return null;
        }
        List<ItemStack> plan = new ArrayList<>(simulated.size());
        for (int slot = 0; slot < simulated.size(); slot++) {
            plan.add(simulated.getStackInSlot(slot).copy());
        }
        return List.copyOf(plan);
    }

    private void commitOutputPlan(List<ItemStack> plan) {
        for (int slot = 0; slot < plan.size(); slot++) {
            getOutputInv().setItemDirect(slot, plan.get(slot).copy());
        }
    }

    @Override
    public void saveAdditional(ValueOutput data) {
        super.saveAdditional(data);
        upgrades.writeToNBT(data, "upgrades");
        fluidTanks.writeToNbt(data);
        data.putInt("recipe_progress", recipeProgress);
        if (activeRecipe != null) {
            data.putString("active_recipe_id", activeRecipe.id().toString());
        }
    }

    @Override
    public void loadTag(ValueInput data) {
        super.loadTag(data);
        upgrades.readFromNBT(data, "upgrades");
        fluidTanks.readFromNbt(data);
        recipeProgress = data.getIntOr("recipe_progress", 0);
        data.getString("active_recipe_id").ifPresent(id -> activeRecipeId = Identifier.parse(id));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        onUpgradesChanged();
        if (activeRecipeId != null && level != null) {
            level.getServer().getRecipeManager().byKey(ResourceKey.create(Registries.RECIPE, activeRecipeId))
                    .map(this::toActiveRecipe)
                    .ifPresent(recipe -> activeRecipe = recipe);
        }
        updateActiveRecipe();
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (ItemStack stack : upgrades) {
            drops.add(stack);
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        upgrades.clear();
        fluidTanks.clear();
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return new ItemStack(getItemFromBlockEntity());
    }

    private record ActiveRecipe(Identifier id, Ingredient input, int inputCount, List<ItemStack> results,
                                FluidStack fluidOutput, int energyCost, boolean consumesWater) {}
}
