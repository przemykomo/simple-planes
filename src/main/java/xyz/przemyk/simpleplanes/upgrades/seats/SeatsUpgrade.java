package xyz.przemyk.simpleplanes.upgrades.seats;

import xyz.przemyk.simpleplanes.client.render.PlaneRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import xyz.przemyk.simpleplanes.SimplePlanesMod;
import xyz.przemyk.simpleplanes.client.render.PlaneRenderer;
import xyz.przemyk.simpleplanes.client.render.UpgradesModels;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.setup.SimplePlanesEntities;
import xyz.przemyk.simpleplanes.setup.SimplePlanesItems;
import xyz.przemyk.simpleplanes.setup.SimplePlanesUpgrades;
import xyz.przemyk.simpleplanes.upgrades.Upgrade;

public class SeatsUpgrade extends Upgrade {

    public static final Identifier TEXTURE = SimplePlanesMod.texture("seats.png");
    public static final Identifier LARGE_TEXTURE = SimplePlanesMod.texture("seats_large.png");
    public static final Identifier CARGO_TEXTURE = SimplePlanesMod.texture("cargo_plane_metal.png");
    public static final Identifier HELI_TEXTURE = SimplePlanesMod.texture("seats_heli.png");

    public SeatsUpgrade(PlaneEntity planeEntity) {
        super(SimplePlanesUpgrades.SEATS.get(), planeEntity);
    }

    @Override
    public void render(PlaneRenderState renderState, PoseStack matrixStack, SubmitNodeCollector collector) {
        EntityType<?> entityType = planeEntity.getType();
        if (entityType == SimplePlanesEntities.PLANE.get()) {
            renderState.draw(UpgradesModels.SEATS, matrixStack, collector, RenderTypes.armorCutoutNoCull(TEXTURE));
            renderState.draw(UpgradesModels.WOODEN_SEATS, matrixStack, collector, UpgradesModels.SEATS.renderType(PlaneRenderer.getMaterialTexture(planeEntity)));
        } else if (entityType == SimplePlanesEntities.LARGE_PLANE.get()) {
            renderState.draw(UpgradesModels.LARGE_SEATS, matrixStack, collector, RenderTypes.armorCutoutNoCull(LARGE_TEXTURE));
        } else if (entityType == SimplePlanesEntities.CARGO_PLANE.get()) {
            renderState.draw(UpgradesModels.CARGO_SEATS, matrixStack, collector, RenderTypes.armorCutoutNoCull(CARGO_TEXTURE));
        } else {
            renderState.draw(UpgradesModels.HELI_SEATS, matrixStack, collector, RenderTypes.armorCutoutNoCull(HELI_TEXTURE));
            renderState.draw(UpgradesModels.WOODEN_HELI_SEATS, matrixStack, collector, UpgradesModels.SEATS.renderType(PlaneRenderer.getMaterialTexture(planeEntity)));
        }
    }

    @Override
    public void writePacket(RegistryFriendlyByteBuf buffer) {}

    @Override
    public void readPacket(RegistryFriendlyByteBuf buffer) {}

    @Override
    public void onRemoved() {
        planeEntity.ejectPassengers();
    }

    @Override
    public ItemStack getItemStack() {
        return SimplePlanesItems.SEATS.get().getDefaultInstance();
    }
}
