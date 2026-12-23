package xyz.przemyk.simpleplanes.client;

import com.google.common.reflect.TypeToken;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.joml.Quaternionf;
import xyz.przemyk.simpleplanes.SimplePlanesMod;
import xyz.przemyk.simpleplanes.entities.PlaneEntity;
import xyz.przemyk.simpleplanes.misc.MathUtil;

/** How a plane leans and turns whoever rides it, noted while their render state is filled. */
public record PassengerTilt(Quaternionf lean, float planeYaw) {
    public static final ContextKey<PassengerTilt> KEY = new ContextKey<>(Identifier.fromNamespaceAndPath(SimplePlanesMod.MODID, "passenger_tilt"));

    public static void register(RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {
        }, PassengerTilt::extract);
        event.registerAvatarEntityModifier(new net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier() {
            @Override
            public <T extends net.minecraft.world.entity.Avatar & net.minecraft.client.entity.ClientAvatarEntity> void accept(T avatar, net.minecraft.client.renderer.entity.state.AvatarRenderState state) {
                extract(avatar, state);
            }
        });
    }

    private static void extract(Entity entity, LivingEntityRenderState state) {
        if (!(entity.getRootVehicle() instanceof PlaneEntity plane)) {
            state.setRenderData(KEY, null);
            return;
        }
        float partialTicks = state.partialTick;
        Quaternionf lean = MathUtil.lerpQ(partialTicks, plane.getQ_Prev(), plane.getQ_Client());
        lean.set(lean.x(), -lean.y(), -lean.z(), lean.w());
        Entity root = entity.getRootVehicle();
        state.setRenderData(KEY, new PassengerTilt(lean, MathUtil.lerpAngle(partialTicks, root.yRotO, root.getYRot())));
        // upside down, the head turns the other way
        if (MathUtil.degreesDifferenceAbs(plane.rotationRoll, 0) > 90) {
            float head = state.bodyRot + state.yRot;
            state.yRot = plane.getYRot() * 2 - head - state.bodyRot;
        }
    }
}
