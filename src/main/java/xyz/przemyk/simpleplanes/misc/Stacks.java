package xyz.przemyk.simpleplanes.misc;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;

/** One item stack as NBT, in the layout upgrades have always saved. */
public final class Stacks {
    private Stacks() {
    }

    public static Tag save(HolderLookup.Provider registries, ItemStack stack) {
        return stack.isEmpty() ? new CompoundTag()
                : ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
    }

    public static ItemStack load(HolderLookup.Provider registries, CompoundTag tag) {
        return tag.isEmpty() ? ItemStack.EMPTY
                : ItemStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).result().orElse(ItemStack.EMPTY);
    }
}
