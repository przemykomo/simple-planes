package xyz.przemyk.simpleplanes.upgrades.folding;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import xyz.przemyk.simpleplanes.client.render.PlaneRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import xyz.przemyk.simpleplanes.client.render.UpgradesModels;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.setup.SimplePlanesEntities;
import xyz.przemyk.simpleplanes.setup.SimplePlanesItems;
import xyz.przemyk.simpleplanes.setup.SimplePlanesUpgrades;
import xyz.przemyk.simpleplanes.upgrades.Upgrade;

public class FoldingUpgrade extends Upgrade {

    public FoldingUpgrade(PlaneEntity planeEntity) {
        super(SimplePlanesUpgrades.FOLDING.get(), planeEntity);
    }

    @Override
    public void render(PlaneRenderState renderState, PoseStack matrixStack, SubmitNodeCollector collector) {
        matrixStack.pushPose();
        EntityType<?> entityType = planeEntity.getType();

        if (entityType == SimplePlanesEntities.PLANE.get()) {
            matrixStack.translate(0, 0.64375, 5.3125);
            matrixStack.scale(0.875f, 0.875f, 0.875f);
        } else if (entityType == SimplePlanesEntities.LARGE_PLANE.get()) {
            matrixStack.translate(0, 0.44375, 7.6125);
            matrixStack.scale(0.9375f, 0.9375f, 0.9375f);
        } else if (entityType == SimplePlanesEntities.CARGO_PLANE.get()) {
            matrixStack.translate(0, -1.61875f, 13.625f);
            matrixStack.scale(0.9375f, 0.9375f, 0.9375f);
        } else {
            matrixStack.translate(0, -0.234375, 4.853125);
            matrixStack.scale(0.75f, 0.75f, 0.75f);
        }

        matrixStack.rotate(Axis.XP.rotationDegrees(-90));
        collector.submitModelPart(UpgradesModels.SHULKER_FOLDING.root().getChild("lid"), matrixStack, Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION.renderType(RenderTypes::entityCutout), renderState.lightCoords, OverlayTexture.NO_OVERLAY,
                Minecraft.getInstance().getAtlasManager().get(Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION));
        matrixStack.popPose();
    }

    @Override
    public void writePacket(RegistryFriendlyByteBuf buffer) {}

    @Override
    public void readPacket(RegistryFriendlyByteBuf buffer) {}

    @Override
    public ItemStack getItemStack() {
        return SimplePlanesItems.FOLDING.get().getDefaultInstance();
    }
}
