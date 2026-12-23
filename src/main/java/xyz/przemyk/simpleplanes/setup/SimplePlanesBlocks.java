package xyz.przemyk.simpleplanes.setup;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import xyz.przemyk.simpleplanes.SimplePlanesMod;
import xyz.przemyk.simpleplanes.blocks.ChargingStationBlock;
import xyz.przemyk.simpleplanes.blocks.ChargingStationBlockEntity;
import xyz.przemyk.simpleplanes.blocks.PlaneWorkbenchBlock;
import xyz.przemyk.simpleplanes.blocks.PlaneWorkbenchBlockEntity;

import java.util.function.Supplier;

@SuppressWarnings("unused")
public class SimplePlanesBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SimplePlanesMod.MODID);
    public static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, SimplePlanesMod.MODID);

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        TILES.register(bus);
    }

    public static final Supplier<PlaneWorkbenchBlock> PLANE_WORKBENCH_BLOCK = BLOCKS.registerBlock("plane_workbench", PlaneWorkbenchBlock::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE));
    public static final Supplier<ChargingStationBlock> CHARGING_STATION_BLOCK = BLOCKS.registerBlock("charging_station", ChargingStationBlock::new, () -> BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE));

    public static final Supplier<BlockEntityType<PlaneWorkbenchBlockEntity>> PLANE_WORKBENCH_TILE = TILES.register("plane_workbench", () -> new BlockEntityType<>(PlaneWorkbenchBlockEntity::new, PLANE_WORKBENCH_BLOCK.get()));
    public static final Supplier<BlockEntityType<ChargingStationBlockEntity>> CHARGING_STATION_TILE = TILES.register("charging_station", () -> new BlockEntityType<>(ChargingStationBlockEntity::new, CHARGING_STATION_BLOCK.get()));
}
