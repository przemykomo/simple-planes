package xyz.przemyk.simpleplanes.client.render;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.Sheets;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.BlockState;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;

/** What a frame needs to draw a plane: the plane itself and the values that move with time. */
public class PlaneRenderState extends EntityRenderState {
    private static final BlockDisplayContext BLOCK_CONTEXT = BlockDisplayContext.create();

    public PlaneEntity plane;
    public float partialTicks;
    public float propellerRotation;

    // typed with our own base: a dedicated server must verify upgrade classes without loading client ones
    public void draw(PlanePart model, PoseStack poseStack, SubmitNodeCollector collector, RenderType renderType) {
        collector.submitModel(model, this, poseStack, renderType, lightCoords, OverlayTexture.NO_OVERLAY, outlineColor);
    }

    public void drawBlock(BlockState block, PoseStack poseStack, SubmitNodeCollector collector) {
        BlockModelRenderState model = new BlockModelRenderState();
        Minecraft.getInstance().getBlockModelResolver().update(model, block, BLOCK_CONTEXT);
        model.submit(poseStack, collector, lightCoords, OverlayTexture.NO_OVERLAY, outlineColor);
    }

    public void drawShulkerLid(PoseStack poseStack, SubmitNodeCollector collector) {
        collector.submitModelPart(UpgradesModels.SHULKER_FOLDING.root().getChild("lid"), poseStack, Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION.renderType(RenderTypes::entityCutout), lightCoords, OverlayTexture.NO_OVERLAY,
                Minecraft.getInstance().getAtlasManager().get(Sheets.DEFAULT_SHULKER_TEXTURE_LOCATION));
    }
}
