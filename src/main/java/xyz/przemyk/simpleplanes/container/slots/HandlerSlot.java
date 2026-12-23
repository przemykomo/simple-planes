package xyz.przemyk.simpleplanes.container.slots;

import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import xyz.przemyk.simpleplanes.container.InventoryHandler;

/** A menu slot over one of this mod's inventories. */
public class HandlerSlot extends ResourceHandlerSlot {

    public HandlerSlot(InventoryHandler inventory, int index, int x, int y) {
        super(inventory, inventory::set, index, x, y);
    }
}
