package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class class_11783 extends Model<Direction> {
    public class_11783(ModelPart modelPart) {
        super(modelPart, RenderLayer::getEntityCutoutNoCull);
    }

    public void setAngles(Direction direction) {
        this.root.originY = 0.0F;
        this.root.yaw = direction.getOpposite().getPositiveHorizontalDegrees() * (float) (Math.PI / 180.0);
        this.root.roll = (float) Math.PI;
    }
}

