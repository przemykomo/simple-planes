package xyz.przemyk.simpleplanes.upgrades.engines.liquid;

import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import xyz.przemyk.simpleplanes.misc.FluidTank;
import xyz.przemyk.simpleplanes.container.slots.HandlerSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.BaseCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import xyz.przemyk.simpleplanes.container.InventoryHandler;
import xyz.przemyk.simpleplanes.SimplePlanesMod;
import xyz.przemyk.simpleplanes.client.ClientUtil;
import xyz.przemyk.simpleplanes.client.gui.PlaneInventoryScreen;
import xyz.przemyk.simpleplanes.datapack.PlaneLiquidFuelReloadListener;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.setup.SimplePlanesConfig;
import xyz.przemyk.simpleplanes.setup.SimplePlanesItems;
import xyz.przemyk.simpleplanes.setup.SimplePlanesUpgrades;
import xyz.przemyk.simpleplanes.upgrades.engines.EngineUpgrade;

import java.util.function.Function;

public class LiquidEngineUpgrade extends EngineUpgrade {

    public final InventoryHandler itemStackHandler = new InventoryHandler(2);
    public final FluidTank fluidTank = new FluidTank(SimplePlanesConfig.LIQUID_ENGINE_CAPACITY.get(), fluidStack ->
            PlaneLiquidFuelReloadListener.fuelMap.containsKey(fluidStack.getFluid()));

    public int burnTime;

    public LiquidEngineUpgrade(PlaneEntity planeEntity) {
        super(SimplePlanesUpgrades.LIQUID_ENGINE.get(), planeEntity);
    }

    @Override
    public void tick() {
        if (!planeEntity.level().isClientSide()) {
            if (burnTime > 0) {
                burnTime -= planeEntity.getFuelCost();
                updateClient();
            } else if (planeEntity.getThrottle() > 0 && !fluidTank.isEmpty()) {
                burnTime = PlaneLiquidFuelReloadListener.fuelMap.getOrDefault(fluidTank.getFluid().getFluid(), 0);
                if (burnTime > 0) {
                    fluidTank.use(1);
                    updateClient();
                }
            }

            if (itemStackHandler.getStackInSlot(1).isEmpty()) {
                ItemStack itemStack = itemStackHandler.getStackInSlot(0);
                // an empty slot has no item to ask
                ItemAccess access = itemStack.isEmpty() ? null : ItemAccess.forStack(itemStack.copy());
                ResourceHandler<FluidResource> container = access == null ? null : access.getCapability(Capabilities.Fluid.ITEM);
                if (container != null) {
                    // an empty container is filled from the tank, a full one is poured into it
                    if (FluidUtil.getStack(container, 0).isEmpty()) {
                        ResourceHandlerUtil.move(fluidTank, container, resource -> true, Integer.MAX_VALUE, null);
                    } else {
                        ResourceHandlerUtil.move(container, fluidTank, resource -> true, Integer.MAX_VALUE, null);
                    }
                    itemStackHandler.setStackInSlot(0, ItemStack.EMPTY);
                    itemStackHandler.setStackInSlot(1, access.getResource().toStack(access.getAmount()));
                    updateClient();
                }
            }
        }
    }

    @Override
    public void onRemoved() {
        planeEntity.spawnAtLocation((ServerLevel) planeEntity.level(), itemStackHandler.getStackInSlot(0));
        planeEntity.spawnAtLocation((ServerLevel) planeEntity.level(), itemStackHandler.getStackInSlot(1));
    }

    @Override
    public ItemStack getItemStack() {
        return SimplePlanesItems.LIQUID_ENGINE.get().getDefaultInstance();
    }

    @Override
    public boolean isPowered() {
        return !fluidTank.isEmpty();
    }

    @Override
    public Tag serializeNBT() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.put("items", itemStackHandler.serializeNBT(planeEntity.registryAccess()));
        compoundTag.put("fluid", fluidTank.writeToNBT(planeEntity.registryAccess()));
        compoundTag.putInt("burnTime", burnTime);
        return compoundTag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        itemStackHandler.deserializeNBT(planeEntity.registryAccess(), nbt.getCompoundOrEmpty("items"));
        fluidTank.readFromNBT(planeEntity.registryAccess(), nbt.getCompoundOrEmpty("fluid"));
        burnTime = nbt.getIntOr("burnTime", 0);
    }

    @Override
    public void writePacket(RegistryFriendlyByteBuf buffer) {
        FluidStack.OPTIONAL_STREAM_CODEC.encode(buffer, fluidTank.getFluid());
        buffer.writeVarInt(burnTime);
    }

    @Override
    public void readPacket(RegistryFriendlyByteBuf buffer) {
        fluidTank.setFluid(FluidStack.OPTIONAL_STREAM_CODEC.decode(buffer));
        burnTime = buffer.readVarInt();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getCap(BaseCapability<T, ?> cap) {
        if (cap == Capabilities.Fluid.ENTITY) {
            return (T) fluidTank;
        }

        return super.getCap(cap);
    }

    @Override
    public void renderPowerHUD(GuiGraphicsExtractor guiGraphics, HumanoidArm side, int scaledWidth, int scaledHeight, float partialTicks) {
        //TODO
    }

    @Override
    public void addContainerData(Function<Slot, Slot> addSlot, Function<DataSlot, DataSlot> addDataSlot) {
        addSlot.apply(new HandlerSlot(itemStackHandler, 0, 152, 8));
        addSlot.apply(new HandlerSlot(itemStackHandler, 1, 152, 62));
    }

    @Override
    public void renderScreen(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks, PlaneInventoryScreen planeInventoryScreen) {
        if (planeInventoryScreen.isHovering(153, 7 + 18 + 2, 16, 32, mouseX, mouseY)) {
            FluidStack fluidStack = fluidTank.getFluid();
            guiGraphics.setTooltipForNextFrame(planeInventoryScreen.getMinecraft().font, Component.translatable(SimplePlanesMod.MODID + ".gui.fluid", fluidStack.getHoverName(), fluidStack.getAmount()), mouseX, mouseY);
        }
    }

    @Override
    public void renderScreenBg(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks, PlaneInventoryScreen screen) {
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, PlaneInventoryScreen.GUI, screen.getLeftPos() + 151, screen.getTopPos() + 7, 176, 72, 18, 72, 256, 256);
        FluidStack fluidStack = fluidTank.getFluid();
        int height = 36;
        int width = 18;
        int amount = fluidStack.getAmount();
        int fluidHeight = amount * (height - 4) / fluidTank.getCapacity();

        if (!fluidStack.isEmpty()) {
            ClientUtil.renderLiquidEngineFluid(guiGraphics, screen, fluidStack, height, width, fluidHeight);
        }
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, PlaneInventoryScreen.GUI, screen.getLeftPos() + 154, screen.getTopPos() + 28, 194, 72, 12, 30, 256, 256);
    }

}
