package xyz.przemyk.simpleplanes.upgrades.payload;

import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import xyz.przemyk.simpleplanes.client.render.PlaneRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelData;
import xyz.przemyk.simpleplanes.datapack.PayloadEntry;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.setup.SimplePlanesEntities;
import xyz.przemyk.simpleplanes.setup.SimplePlanesUpgrades;
import xyz.przemyk.simpleplanes.upgrades.LargeUpgrade;

public class PayloadUpgrade extends LargeUpgrade {

    private PayloadEntry payloadEntry;

    public PayloadUpgrade(PlaneEntity planeEntity, PayloadEntry payloadEntry) {
        super(SimplePlanesUpgrades.PAYLOAD.get(), planeEntity);
        this.payloadEntry = payloadEntry;
    }

    public PayloadUpgrade(PlaneEntity planeEntity) {
        super(SimplePlanesUpgrades.PAYLOAD.get(), planeEntity);
    }

    @Override
    public void render(PlaneRenderState renderState, PoseStack matrixStack, SubmitNodeCollector collector) {
        if (payloadEntry != null) {
            matrixStack.pushPose();
            EntityType<?> entityType = planeEntity.getType();

            if (entityType == SimplePlanesEntities.HELICOPTER.get()) {
                matrixStack.translate(0, -0.1, -1.28);
            } else {
                matrixStack.translate(0, 0, 0.1);
            }

            matrixStack.rotate(Axis.ZP.rotationDegrees(180));
            matrixStack.translate(-0.4, -1, 0.3);
            matrixStack.scale(0.82f, 0.82f, 0.82f);
            BlockState state = payloadEntry.renderBlock().defaultBlockState();
            renderState.drawBlock(state, matrixStack, collector);
            matrixStack.popPose();
        }
    }

    @Override
    public void writePacket(RegistryFriendlyByteBuf buffer) {
        buffer.writeIdentifier(BuiltInRegistries.ITEM.getKey(payloadEntry.item()));
        buffer.writeIdentifier(BuiltInRegistries.BLOCK.getKey(payloadEntry.renderBlock()));
        buffer.writeIdentifier(BuiltInRegistries.ENTITY_TYPE.getKey(payloadEntry.dropSpawnEntity()));
        buffer.writeNbt(payloadEntry.compoundTag());
    }

    @Override
    public void readPacket(RegistryFriendlyByteBuf buffer) {
        Item item = BuiltInRegistries.ITEM.getValue(buffer.readIdentifier());
        Block renderBlock = BuiltInRegistries.BLOCK.getValue(buffer.readIdentifier());
        EntityType<?> dropSpawnEntity = BuiltInRegistries.ENTITY_TYPE.getValue(buffer.readIdentifier());
        CompoundTag compoundTag = buffer.readNbt();
        payloadEntry = new PayloadEntry(item, renderBlock, dropSpawnEntity, compoundTag);
    }

    @Override
    public Tag serializeNBT() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("item", BuiltInRegistries.ITEM.getKey(payloadEntry.item()).toString());
        compoundTag.putString("block", BuiltInRegistries.BLOCK.getKey(payloadEntry.renderBlock()).toString());
        compoundTag.putString("entity", BuiltInRegistries.ENTITY_TYPE.getKey(payloadEntry.dropSpawnEntity()).toString());
        compoundTag.put("entityTag", payloadEntry.compoundTag());
        return compoundTag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(nbt.getStringOr("item", "")));
        Block renderBlock = BuiltInRegistries.BLOCK.getValue(Identifier.parse(nbt.getStringOr("block", "")));
        EntityType<?> dropSpawnEntity = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(nbt.getStringOr("entity", "")));
        payloadEntry = new PayloadEntry(item, renderBlock, dropSpawnEntity, nbt.getCompoundOrEmpty("entityTag"));
    }

    @Override
    public ItemStack getItemStack() {
        return payloadEntry.item().getDefaultInstance();
    }

    @Override
    public boolean canBeDroppedAsPayload() {
        return true;
    }

    @Override
    public void dropAsPayload() {
        if (payloadEntry != null) {
            Entity entity = payloadEntry.dropSpawnEntity().create(planeEntity.level(), net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
            entity.load(TagValueInput.create(ProblemReporter.DISCARDING, planeEntity.registryAccess(), payloadEntry.compoundTag()));
            entity.setPos(planeEntity.position());
            entity.setDeltaMovement(planeEntity.getDeltaMovement());
            planeEntity.level().addFreshEntity(entity);
        }
        remove();
    }
}
