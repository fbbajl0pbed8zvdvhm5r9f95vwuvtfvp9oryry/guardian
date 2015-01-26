package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class FishingBobberRenderer extends EntityRenderer<FishingBobberEntity> {
    private static final Identifier PARTICLES_LOCATION = new Identifier("textures/particle/particles.png");

    public FishingBobberRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(FishingBobberEntity fishingBobberEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)d, (float)e, (float)f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scalef(0.5F, 0.5F, 0.5F);
        this.bindTexture(fishingBobberEntity);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        int i = 1;
        int j = 2;
        float k = 0.0625F;
        float l = 0.125F;
        float m = 0.125F;
        float n = 0.1875F;
        float o = 1.0F;
        float p = 0.5F;
        float q = 0.5F;
        GlStateManager.rotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotatef(-this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_NORMAL);
        bufferBuilder.vertex(-0.5, -0.5, 0.0).texture(0.0625, 0.1875).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(0.5, -0.5, 0.0).texture(0.125, 0.1875).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(0.5, 0.5, 0.0).texture(0.125, 0.125).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(-0.5, 0.5, 0.0).texture(0.0625, 0.125).normal(0.0F, 1.0F, 0.0F).nextVertex();
        tesselator.end();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        if (fishingBobberEntity.thrower != null) {
            float r = fishingBobberEntity.thrower.getAttackAnimationProgress(h);
            float s = MathHelper.sin(MathHelper.sqrt(r) * (float) Math.PI);
            Vec3d vec3d = new Vec3d(-0.36, 0.03, 0.35);
            vec3d = vec3d.rotateX(
                -(fishingBobberEntity.thrower.lastPitch + (fishingBobberEntity.thrower.pitch - fishingBobberEntity.thrower.lastPitch) * h)
                    * (float) Math.PI
                    / 180.0F
            );
            vec3d = vec3d.rotateY(
                -(fishingBobberEntity.thrower.lastYaw + (fishingBobberEntity.thrower.yaw - fishingBobberEntity.thrower.lastYaw) * h) * (float) Math.PI / 180.0F
            );
            vec3d = vec3d.rotateY(s * 0.5F);
            vec3d = vec3d.rotateX(-s * 0.7F);
            double t = fishingBobberEntity.thrower.lastX + (fishingBobberEntity.thrower.x - fishingBobberEntity.thrower.lastX) * h + vec3d.x;
            double u = fishingBobberEntity.thrower.lastY + (fishingBobberEntity.thrower.y - fishingBobberEntity.thrower.lastY) * h + vec3d.y;
            double v = fishingBobberEntity.thrower.lastZ + (fishingBobberEntity.thrower.z - fishingBobberEntity.thrower.lastZ) * h + vec3d.z;
            double w = fishingBobberEntity.thrower.getEyeHeight();
            if (this.dispatcher.options != null && this.dispatcher.options.perspective > 0 || fishingBobberEntity.thrower != Minecraft.getInstance().player) {
                float x = (fishingBobberEntity.thrower.lastBodyYaw + (fishingBobberEntity.thrower.bodyYaw - fishingBobberEntity.thrower.lastBodyYaw) * h)
                    * (float) Math.PI
                    / 180.0F;
                double y = MathHelper.sin(x);
                double z = MathHelper.cos(x);
                double ab = 0.35;
                double bb = 0.8;
                t = fishingBobberEntity.thrower.lastX + (fishingBobberEntity.thrower.x - fishingBobberEntity.thrower.lastX) * h - z * 0.35 - y * 0.8;
                u = fishingBobberEntity.thrower.lastY + w + (fishingBobberEntity.thrower.y - fishingBobberEntity.thrower.lastY) * h - 0.45;
                v = fishingBobberEntity.thrower.lastZ + (fishingBobberEntity.thrower.z - fishingBobberEntity.thrower.lastZ) * h - y * 0.35 + z * 0.8;
                w = fishingBobberEntity.thrower.isSneaking() ? -0.1875 : 0.0;
            }

            double cb = fishingBobberEntity.lastX + (fishingBobberEntity.x - fishingBobberEntity.lastX) * h;
            double db = fishingBobberEntity.lastY + (fishingBobberEntity.y - fishingBobberEntity.lastY) * h + 0.25;
            double eb = fishingBobberEntity.lastZ + (fishingBobberEntity.z - fishingBobberEntity.lastZ) * h;
            double fb = (float)(t - cb);
            double gb = (float)(u - db) + w;
            double hb = (float)(v - eb);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
            int ib = 16;

            for (int jb = 0; jb <= 16; jb++) {
                float kb = jb / 16.0F;
                bufferBuilder.vertex(d + fb * kb, e + gb * (kb * kb + kb) * 0.5 + 0.25, f + hb * kb).color(0, 0, 0, 255).nextVertex();
            }

            tesselator.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            super.render(fishingBobberEntity, d, e, f, g, h);
        }
    }

    protected Identifier getTextureLocation(FishingBobberEntity fishingBobberEntity) {
        return PARTICLES_LOCATION;
    }
}

