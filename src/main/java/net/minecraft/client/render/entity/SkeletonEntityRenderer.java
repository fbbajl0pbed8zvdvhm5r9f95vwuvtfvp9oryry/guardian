package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.SkeletonEntityModel;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SkeletonEntityRenderer extends BipedEntityRenderer {
    private static final Identifier SKELETON_TEXTURE = new Identifier("textures/entity/skeleton/skeleton.png");
    private static final Identifier WITHER_SKELETON_TEX = new Identifier("textures/entity/skeleton/wither_skeleton.png");

    public SkeletonEntityRenderer() {
        super(new SkeletonEntityModel(), 0.5F);
    }

    protected void scale(SkeletonEntity var1, float var2) {
        if (var1.getType() == 1) {
            GL11.glScalef(1.2F, 1.2F, 1.2F);
        }
    }

    @Override
    protected void method_4331() {
        GL11.glTranslatef(0.09375F, 0.1875F, 0.0F);
    }

    protected Identifier getTexture(SkeletonEntity var1) {
        return var1.getType() == 1 ? WITHER_SKELETON_TEX : SKELETON_TEXTURE;
    }
}

