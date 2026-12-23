package xyz.przemyk.simpleplanes.container;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

/** Slot access by ItemStack over NeoForge's resource handler, saved in the layout planes have always used. */
public class InventoryHandler extends ItemStacksResourceHandler {

    public InventoryHandler() {
        this(1);
    }

    public InventoryHandler(int size) {
        super(size);
    }

    /** An empty inventory of another size: a bigger chest was put in. */
    public void resize(int size) {
        setStacks(NonNullList.withSize(size, ItemStack.EMPTY));
    }

    public int getSlots() {
        return size();
    }

    public ItemStack getStackInSlot(int slot) {
        return stacks.get(slot);
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        set(slot, ItemResource.of(stack), stack.getCount());
    }

    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack held = stacks.get(slot);
        int taken = Math.min(amount, Math.min(held.getCount(), held.getMaxStackSize()));
        if (held.isEmpty() || taken <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack out = held.copyWithCount(taken);
        if (!simulate) {
            setStackInSlot(slot, held.copyWithCount(held.getCount() - taken));
        }
        return out;
    }

    public CompoundTag serializeNBT(HolderLookup.Provider registries) {
        ListTag items = new ListTag();
        for (int slot = 0; slot < size(); slot++) {
            ItemStack stack = stacks.get(slot);
            if (!stack.isEmpty()) {
                CompoundTag entry = (CompoundTag) ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
                entry.putInt("Slot", slot);
                items.add(entry);
            }
        }
        CompoundTag tag = new CompoundTag();
        tag.put("Items", items);
        tag.putInt("Size", size());
        return tag;
    }

    public void deserializeNBT(HolderLookup.Provider registries, CompoundTag tag) {
        // the saved size wins, as it always has: a crate holds more than a new handler
        setStacks(NonNullList.withSize(tag.getIntOr("Size", size()), ItemStack.EMPTY));
        for (var element : tag.getListOrEmpty("Items")) {
            CompoundTag entry = (CompoundTag) element;
            int slot = entry.getIntOr("Slot", -1);
            if (slot >= 0 && slot < size()) {
                ItemStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), entry).result()
                        .ifPresent(stack -> stacks.set(slot, stack));
            }
        }
    }
}
