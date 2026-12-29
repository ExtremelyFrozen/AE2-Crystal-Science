package io.github.lounode.ae2cs.common.machine;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Separate recipe input and output tanks while exposing one conventional fluid capability. */
public final class MachineFluidTanks implements IFluidHandler {

    private final FluidTank input;
    private final FluidTank output;

    public MachineFluidTanks(int capacity, Runnable onInputChanged, Runnable onOutputChanged) {
        input = new FluidTank(capacity) {

            @Override
            protected void onContentsChanged() {
                onInputChanged.run();
            }
        };
        output = new FluidTank(capacity) {

            @Override
            protected void onContentsChanged() {
                onOutputChanged.run();
            }
        };
    }

    public FluidTank input() {
        return input;
    }

    public FluidTank output() {
        return output;
    }

    public void writeToNbt(ValueOutput data) {
        input.serialize(data.child("fluid_input"));
        output.serialize(data.child("fluid_output"));
    }

    public void readFromNbt(ValueInput data) {
        input.deserialize(data.childOrEmpty("fluid_input"));
        output.deserialize(data.childOrEmpty("fluid_output"));
    }

    public void clear() {
        input.setFluid(FluidStack.EMPTY);
        output.setFluid(FluidStack.EMPTY);
    }

    @Override
    public int getTanks() {
        return 2;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        return tank == 0 ? input.getFluid() : tank == 1 ? output.getFluid() : FluidStack.EMPTY;
    }

    @Override
    public int getTankCapacity(int tank) {
        return tank == 0 ? input.getCapacity() : tank == 1 ? output.getCapacity() : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return tank == 0 && input.isFluidValid(stack);
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        return input.fill(resource, action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        return output.drain(resource, action);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        return output.drain(maxDrain, action);
    }
}
