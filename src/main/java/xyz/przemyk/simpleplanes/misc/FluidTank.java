package xyz.przemyk.simpleplanes.misc;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

import java.util.function.Predicate;

/** One tank over NeoForge's resource handler, saved in the layout planes have always used. */
public class FluidTank extends FluidStacksResourceHandler {
    private final Predicate<FluidStack> accepts;

    public FluidTank(int capacity, Predicate<FluidStack> accepts) {
        super(1, capacity);
        this.accepts = accepts;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return accepts.test(resource.toStack(1));
    }

    public FluidStack getFluid() {
        return stacks.get(0);
    }

    public void setFluid(FluidStack stack) {
        set(0, FluidResource.of(stack), stack.getAmount());
    }

    public boolean isEmpty() {
        return getFluid().isEmpty();
    }

    public int getCapacity() {
        return capacity;
    }

    /** Burns fuel from the tank. */
    public void use(int amount) {
        FluidStack held = getFluid();
        setFluid(held.copyWithAmount(Math.max(0, held.getAmount() - amount)));
    }

    public CompoundTag writeToNBT(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (!isEmpty()) {
            tag.put("Fluid", FluidStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), getFluid()).getOrThrow());
        }
        return tag;
    }

    public void readFromNBT(HolderLookup.Provider registries, CompoundTag tag) {
        stacks.set(0, FluidStack.OPTIONAL_CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.getCompoundOrEmpty("Fluid"))
                .result().orElse(FluidStack.EMPTY));
    }
}
