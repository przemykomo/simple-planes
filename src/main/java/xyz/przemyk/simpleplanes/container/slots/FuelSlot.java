package xyz.przemyk.simpleplanes.container.slots;

import xyz.przemyk.simpleplanes.container.InventoryHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

import javax.annotation.Nonnull;

public class FuelSlot extends HandlerSlot {

    public FuelSlot(InventoryHandler itemHandler, int index, int xPosition, int yPosition) {
        super(itemHandler, index, xPosition, yPosition);
    }

    @Override
    public boolean mayPlace(@Nonnull ItemStack stack) {
        return stack.getBurnTime(RecipeType.SMELTING, player.level().fuelValues()) > 0;
    }
}
