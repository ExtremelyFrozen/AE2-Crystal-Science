package io.github.lounode.ae2cs.common.machine;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * 将旧版 IFluidHandler 包装为 26.1 的 ResourceHandler&lt;FluidResource&gt;。
 * 仅做兼容桥接，不提供事务回滚。
 */
public final class LegacyFluidHandlerAdapter implements ResourceHandler<FluidResource> {

    private final IFluidHandler delegate;

    public LegacyFluidHandlerAdapter(IFluidHandler delegate) {
        this.delegate = delegate;
    }

    @Override
    public int size() {
        return delegate.getTanks();
    }

    @Override
    public FluidResource getResource(int index) {
        return FluidResource.of(delegate.getFluidInTank(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return delegate.getFluidInTank(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return delegate.getTankCapacity(index);
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return resource != null && !resource.isEmpty() && delegate.isFluidValid(index, resource.toStack(1));
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (resource == null || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        return delegate.fill(resource.toStack(amount), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (resource == null || resource.isEmpty() || amount <= 0) {
            return 0;
        }
        FluidStack drained = delegate.drain(resource.toStack(amount), IFluidHandler.FluidAction.EXECUTE);
        return drained.getAmount();
    }
}