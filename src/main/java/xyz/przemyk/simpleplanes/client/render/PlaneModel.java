package xyz.przemyk.simpleplanes.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/** A part of a plane: draws everything under its root. */
public abstract class PlaneModel extends EntityModel<PlaneRenderState> {
    protected PlaneModel(ModelPart root) {
        super(root);
    }
}
