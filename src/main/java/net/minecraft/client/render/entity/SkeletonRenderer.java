package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.SkeletonModel;
import net.minecraft.entity.mob.monster.SkeletonEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SkeletonRenderer extends UndeadMobRenderer<SkeletonEntity> {
    public SkeletonRenderer() {
        super(new SkeletonModel(), 0.5F);
    }

    protected void applyScale(SkeletonEntity var1, float var2) {
        if (var1.getType() == 1) {
            GL11.glScalef(1.2F, 1.2F, 1.2F);
        }
    }

    @Override
    protected void glTranslate() {
        GL11.glTranslatef(0.09375F, 0.1875F, 0.0F);
    }
}

