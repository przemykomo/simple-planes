package xyz.przemyk.simpleplanes.client.render;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import org.joml.Quaternionf;
import xyz.przemyk.simpleplanes.entities.CargoPlaneEntity;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.misc.MathUtil;
import xyz.przemyk.simpleplanes.setup.SimplePlanesEntities;
import xyz.przemyk.simpleplanes.setup.SimplePlanesRegistries;
import xyz.przemyk.simpleplanes.setup.SimplePlanesUpgrades;
import xyz.przemyk.simpleplanes.upgrades.LargeUpgrade;
import xyz.przemyk.simpleplanes.upgrades.Upgrade;
import xyz.przemyk.simpleplanes.upgrades.storage.ChestUpgrade;

import java.util.HashMap;
import java.util.Map;

public class PlaneRenderer<T extends PlaneEntity> extends EntityRenderer<T, PlaneRenderState> {

    protected final PlaneModel propellerModel;
    protected final PlaneModel planeEntityModel;
    protected final PlaneModel planeMetalModel;
    protected final Identifier metalTexture;
    protected final Identifier propellerTexture;

    public PlaneRenderer(EntityRendererProvider.Context context, PlaneModel planeModel, PlaneModel planeMetalModel, PlaneModel propellerModel, float shadowSize, Identifier metalTexture, Identifier propellerTexture) {
        super(context);
        this.propellerModel = propellerModel;
        this.planeEntityModel = planeModel;
        this.planeMetalModel = planeMetalModel;
        this.metalTexture = metalTexture;
        this.propellerTexture = propellerTexture;
        this.shadowRadius = shadowSize;
    }

    public static float getPropellerRotation(PlaneEntity entity, float partialTicks) {
        return Mth.lerp(partialTicks, entity.propellerRotationOld, entity.propellerRotationNew);
    }

    @Override
    public PlaneRenderState createRenderState() {
        return new PlaneRenderState();
    }

    @Override
    public void extractRenderState(T planeEntity, PlaneRenderState state, float partialTicks) {
        super.extractRenderState(planeEntity, state, partialTicks);
        state.plane = planeEntity;
        state.partialTicks = partialTicks;
        state.propellerRotation = getPropellerRotation(planeEntity, partialTicks);
    }

    @Override
    public void submit(PlaneRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        PlaneEntity planeEntity = state.plane;
        float partialTicks = state.partialTicks;
        poseStack.pushPose();
        poseStack.translate(0.0D, 0.375D, 0.0D);
        poseStack.scale(-1.0F, -1.0F, 1.0F);

        poseStack.rotate(Axis.YP.rotationDegrees(180));

        Quaternionf q = MathUtil.lerpQ(partialTicks, planeEntity.getQ_Prev(), planeEntity.getQ_Client());
        poseStack.rotate(q);
        EntityType<?> entityType = planeEntity.getType();
        if (entityType == SimplePlanesEntities.PLANE.get()) {
            poseStack.translate(0, -0.5, -0.5);
        } else if (entityType == SimplePlanesEntities.LARGE_PLANE.get()) {
            poseStack.translate(0, -0.3, -1);
        } else if (entityType == SimplePlanesEntities.CARGO_PLANE.get()) {
            poseStack.translate(0, -0.8, -1);
        } else {
            poseStack.translate(0, 0, 0.9);
        }

        float timeSinceHitWithPartial = (float) planeEntity.getTimeSinceHit() - partialTicks;

        if (timeSinceHitWithPartial > 0.0F) {
            float angle = Mth.clamp(timeSinceHitWithPartial / 10.0F, -30, 30);
            timeSinceHitWithPartial = planeEntity.tickCount + partialTicks;
            poseStack.rotate(Axis.ZP.rotationDegrees(Mth.sin(timeSinceHitWithPartial) * angle));
        }

        poseStack.translate(0, -1.1, 0);

        state.draw(planeEntityModel, poseStack, collector, planeEntityModel.renderType(getMaterialTexture(planeEntity)));
        state.draw(propellerModel, poseStack, collector, propellerModel.renderType(propellerTexture));
        state.draw(planeMetalModel, poseStack, collector, planeMetalModel.renderType(metalTexture));
        for (Upgrade upgrade : planeEntity.upgrades.values()) {
                upgrade.render(state, poseStack, collector);
        }

        if (planeEntity instanceof CargoPlaneEntity cargoPlaneEntity) {
            if (!planeEntity.upgrades.containsKey(SimplePlanesRegistries.UPGRADE_TYPE.getKey(SimplePlanesUpgrades.SEATS.get()))) {
                state.draw(UpgradesModels.WOODEN_CARGO_SEATS, poseStack, collector, UpgradesModels.SEATS.renderType(PlaneRenderer.getMaterialTexture(planeEntity)));
            }

            for (int i = 0; i < cargoPlaneEntity.largeUpgrades.size(); i++) {
                LargeUpgrade upgrade = cargoPlaneEntity.largeUpgrades.get(i);
                poseStack.pushPose();
                if (i < 6) {
                    //noinspection IntegerDivisionInFloatingPointContext
                    poseStack.translate(i % 2 - 0.5, 0.3125, i / 2 + 0.5);
                } else {
                    if (upgrade instanceof ChestUpgrade) {
                        poseStack.translate(0, -0.1, 0);
                    }
                    if (i == 6) {
                        poseStack.translate(2.875, 1.05, 2.1375);
                    } else {
                        poseStack.translate(-2.875, 1.05, 2.1375);
                    }
                }
                upgrade.render(state, poseStack, collector);
                poseStack.popPose();
            }
        }

        poseStack.popPose();

        super.submit(state, poseStack, collector, camera);
    }

    public static Identifier getMaterialTexture(PlaneEntity entity) {
        return getMaterialTexture(entity.getMaterial());
    }

    public static Identifier getMaterialTexture(Block block) {
        if (cachedTextures.containsKey(block)) {
            return cachedTextures.get(block);
        }

        Identifier texture;
        try {
            Identifier sprite = Minecraft.getInstance().getModelManager().getBlockStateModelSet()
                    .getParticleMaterial(block.defaultBlockState()).sprite().contents().name();
            texture = Identifier.fromNamespaceAndPath(sprite.getNamespace(), "textures/" + sprite.getPath() + ".png");
        } catch (IndexOutOfBoundsException | NullPointerException exception) {
            texture = FALLBACK_TEXTURE;
        }

        cachedTextures.put(block, texture);
        return texture;
    }

    public static final Map<Block, Identifier> cachedTextures = new HashMap<>();
    public static final Identifier FALLBACK_TEXTURE = Identifier.fromNamespaceAndPath("minecraft", "textures/block/oak_planks.png");
}
