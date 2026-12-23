package xyz.przemyk.simpleplanes.client.render;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import xyz.przemyk.simpleplanes.client.render.models.ParachuteModel;
import xyz.przemyk.simpleplanes.entities.ParachuteEntity;

public class ParachuteRenderer extends EntityRenderer<ParachuteEntity, ParachuteRenderer.State> {

    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("minecraft", "textures/block/white_wool.png");

    public static class State extends PlaneRenderState {
        boolean hasStorageCrate;
    }

    private final ParachuteModel parachuteModel;

    public ParachuteRenderer(EntityRendererProvider.Context context, ParachuteModel parachuteModel) {
        super(context);
        this.parachuteModel = parachuteModel;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(ParachuteEntity entity, State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.hasStorageCrate = entity.hasStorageCrate();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();

        if (state.hasStorageCrate) {
            poseStack.pushPose();
            poseStack.translate(-0.5, 0, -0.5);
            state.drawBlock(Blocks.BARREL.defaultBlockState(), poseStack, collector);
            poseStack.popPose();
            poseStack.scale(-1.0f, -1.0f, 1.0f);
            poseStack.translate(0, -2.0, 0);
        } else {
            poseStack.scale(-1.0f, -1.0f, 1.0f);
            poseStack.translate(0, -3.0, 0);
        }

        state.draw(parachuteModel, poseStack, collector, RenderTypes.entityCutout(TEXTURE));
        poseStack.popPose();
        super.submit(state, poseStack, collector, camera);
    }
}
