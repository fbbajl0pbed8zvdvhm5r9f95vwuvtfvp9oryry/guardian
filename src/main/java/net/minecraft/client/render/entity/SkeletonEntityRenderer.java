package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.SkeletonEntityModel;
import net.minecraft.entity.mob.SkeletonEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SkeletonEntityRenderer extends BipedEntityRenderer {
    public SkeletonEntityRenderer() {
        super(new SkeletonEntityModel(), 0.5F);
    }

    protected void method_4341(SkeletonEntity var1, float var2) {
        if (var1.getType() == 1) {
            GL11.glScalef(1.2F, 1.2F, 1.2F);
        }
    }

    @Override
    protected void method_4331() {
        GL11.glTranslatef(0.09375F, 0.1875F, 0.0F);
    }
}

