package xyz.przemyk.simpleplanes.blocks;

import net.minecraft.world.Containers;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import xyz.przemyk.simpleplanes.container.InventoryHandler;
import xyz.przemyk.simpleplanes.setup.SimplePlanesBlocks;

public class PlaneWorkbenchBlockEntity extends BlockEntity {

    public final InventoryHandler itemStackHandler = new InventoryHandler(2);
    public final DataSlot selectedRecipe = DataSlot.standalone();

    public PlaneWorkbenchBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(SimplePlanesBlocks.PLANE_WORKBENCH_TILE.get(), blockPos, blockState);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("input", CompoundTag.CODEC, itemStackHandler.serializeNBT(level.registryAccess()));
        output.putInt("selected_recipe", selectedRecipe.get());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        itemStackHandler.deserializeNBT(input.lookup(), input.read("input", CompoundTag.CODEC).orElseGet(CompoundTag::new));
        selectedRecipe.set(input.getIntOr("selected_recipe", 0));
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), itemStackHandler.getStackInSlot(0));
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), itemStackHandler.getStackInSlot(1));
    }
}
