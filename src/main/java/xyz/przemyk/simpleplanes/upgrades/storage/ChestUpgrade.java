package xyz.przemyk.simpleplanes.upgrades.storage;

import net.minecraft.server.level.ServerLevel;
import xyz.przemyk.simpleplanes.client.render.PlaneRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BaseCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.model.data.ModelData;
import xyz.przemyk.simpleplanes.container.InventoryHandler;
import xyz.przemyk.simpleplanes.SimplePlanesMod;
import xyz.przemyk.simpleplanes.compat.ironchest.IronChestsCompat;
import xyz.przemyk.simpleplanes.container.StorageContainer;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.setup.SimplePlanesEntities;
import xyz.przemyk.simpleplanes.setup.SimplePlanesUpgrades;
import xyz.przemyk.simpleplanes.upgrades.LargeUpgrade;

public class ChestUpgrade extends LargeUpgrade {

    private static final StreamCodec<RegistryFriendlyByteBuf, Holder<Item>> ITEM_STREAM_CODEC = ByteBufCodecs.holderRegistry(Registries.ITEM);

    public final InventoryHandler itemStackHandler = new InventoryHandler(27);
    public Item chestType = Items.CHEST;

    public ChestUpgrade(PlaneEntity planeEntity) {
        super(SimplePlanesUpgrades.CHEST.get(), planeEntity);
    }

    @Override
    public Tag serializeNBT() {
        CompoundTag nbt = itemStackHandler.serializeNBT(planeEntity.registryAccess());
        nbt.putString("ChestType", BuiltInRegistries.ITEM.getKey(chestType).toString());
        return nbt;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        itemStackHandler.deserializeNBT(planeEntity.registryAccess(), nbt);
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(nbt.getStringOr("ChestType", "")));
        chestType = item == null ? Items.CHEST : item;
    }

    @Override
    public void writePacket(RegistryFriendlyByteBuf buffer) {
        ITEM_STREAM_CODEC.encode(buffer, Holder.direct(chestType));
    }

    @Override
    public void readPacket(RegistryFriendlyByteBuf buffer) {
        chestType = ITEM_STREAM_CODEC.decode(buffer).value();
    }

    @Override
    public void onRemoved() {
        for (int i = 0; i < itemStackHandler.getSlots(); i++) {
            ItemStack itemStack = itemStackHandler.getStackInSlot(i);
            if (!itemStack.isEmpty()) {
                planeEntity.spawnAtLocation((ServerLevel) planeEntity.level(), itemStack);
            }
        }
    }

    @Override
    public ItemStack getItemStack() {
        return chestType.getDefaultInstance();
    }

    @Override
    public void render(PlaneRenderState renderState, PoseStack matrixStack, SubmitNodeCollector collector) {
        matrixStack.pushPose();
        EntityType<?> entityType = planeEntity.getType();

        if (entityType == SimplePlanesEntities.HELICOPTER.get()) {
            matrixStack.translate(0, -0.1, -1.4);
        }

        matrixStack.rotate(Axis.YP.rotationDegrees(180));

        matrixStack.rotate(Axis.ZP.rotationDegrees(180));
        matrixStack.translate(-0.4, -1, -1.24);
        matrixStack.scale(0.82f, 0.82f, 0.82f);

        BlockState state = chestType instanceof BlockItem ? ((BlockItem) chestType).getBlock().defaultBlockState() : Blocks.CHEST.defaultBlockState();
        renderState.drawBlock(state, matrixStack, collector);
        matrixStack.popPose();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T getCap(BaseCapability<T, ?> cap) {
        if (cap == Capabilities.Item.ENTITY) {
            return (T) itemStackHandler;
        }
        return super.getCap(cap);
    }

    @Override
    public void onApply(ItemStack itemStack) {
        chestType = itemStack.getItem();
        itemStackHandler.resize(IronChestsCompat.getSize(BuiltInRegistries.ITEM.getKey(chestType).toString()));
    }

    @Override
    public boolean hasStorage() {
        return true;
    }

    @Override
    public void openStorageGui(Player player, int cycleableContainerID) {
        player.openMenu(new SimpleMenuProvider(
                (id, playerInventory, playerIn) -> new StorageContainer(id, playerInventory, itemStackHandler, BuiltInRegistries.ITEM.getKey(chestType).toString(), cycleableContainerID),
                Component.translatable(SimplePlanesMod.MODID + ":chest")
        ), buffer -> {
            buffer.writeUtf(BuiltInRegistries.ITEM.getKey(chestType).toString());
            buffer.writeByte(cycleableContainerID);
        });
    }
}