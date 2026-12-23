package xyz.przemyk.simpleplanes.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/** A part of a plane: draws everything under its root. */
public abstract class PlanePart extends EntityModel<PlaneRenderState> {
    protected PlanePart(ModelPart root) {
        super(root);
    }
}
