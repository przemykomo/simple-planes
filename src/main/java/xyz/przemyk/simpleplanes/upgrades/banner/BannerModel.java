package xyz.przemyk.simpleplanes.upgrades.banner;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.banner.BannerFlagModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import xyz.przemyk.simpleplanes.client.render.PlaneRenderState;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.misc.MathUtil;
import xyz.przemyk.simpleplanes.setup.SimplePlanesEntities;

public class BannerModel {
    private static PlaneFlagModel flag;

    /** The vanilla flag, swung by how the plane turns instead of by the clock. */
    private static class PlaneFlagModel extends BannerFlagModel {
        private PlaneFlagModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(Float swing) {
            root().getChild("flag").xRot = (float) (Math.PI + swing / 100.0f);
        }
    }

    public static void renderBanner(BannerUpgrade bannerUpgrade, PlaneRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector, ItemStack banner) {
        PlaneEntity planeEntity = bannerUpgrade.getPlaneEntity();
        if (!banner.isEmpty()) {
            poseStack.pushPose();

            EntityType<?> entityType = planeEntity.getType();
            if (entityType == SimplePlanesEntities.HELICOPTER.get()) {
                poseStack.rotate(Axis.YP.rotationDegrees(90));
                poseStack.translate(-4, -1.25, 0.025);
            } else {
                poseStack.rotate(Axis.XP.rotationDegrees(98));
                poseStack.rotate(Axis.YP.rotationDegrees(90));
                poseStack.translate(1, 3.62, 0.05);
                if (entityType == SimplePlanesEntities.LARGE_PLANE.get()) {
                    poseStack.translate(0.395, 1.92, 0);
                } else if (entityType == SimplePlanesEntities.CARGO_PLANE.get()) {
                    poseStack.translate(-1, 8.0625, 0);
                }
            }

            poseStack.scale(0.6f, -0.6f, -0.6f);
            final BannerItem item = (BannerItem) banner.getItem();
            final float tickCountWithPartial = renderState.partialTicks + planeEntity.tickCount;
            float r = (0.05F * Mth.cos(tickCountWithPartial / 5)) * (float) 180;
//            r += bannerUpgrade.prevRotation - MathUtil.lerpAngle(renderState.partialTicks, planeEntity.yRotO, planeEntity.getYRot());
            r += (float) MathUtil.lerpAngle(renderState.partialTicks, MathUtil.wrapSubtractDegrees(bannerUpgrade.rotation, bannerUpgrade.prevRotation), 0);
            if (flag == null) {
                flag = new PlaneFlagModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.STANDING_BANNER_FLAG));
            }
            BannerRenderer.submitPatterns(Minecraft.getInstance().getAtlasManager(), poseStack, collector, renderState.lightCoords, OverlayTexture.NO_OVERLAY,
                    flag, r, true, item.getColor(), banner.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY));
            poseStack.popPose();
        }
    }
}