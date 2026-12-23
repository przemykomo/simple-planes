package xyz.przemyk.simpleplanes.compat.ironchest;

import xyz.przemyk.simpleplanes.container.slots.HandlerSlot;
import xyz.przemyk.simpleplanes.container.InventoryHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import javax.annotation.Nonnull;

public class DirtChestSlot extends HandlerSlot {

    public DirtChestSlot(InventoryHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition);
    }

    @Override
    public boolean mayPlace(@Nonnull ItemStack stack) {
        return stack.isEmpty() || stack.getItem() == Items.DIRT;
    }
}
