package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.options.HandOption;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class FishingBobberEntityRenderer extends EntityRenderer<FishingBobberEntity> {
    private static final Identifier PARTICLES = new Identifier("textures/particle/particles.png");

    public FishingBobberEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(FishingBobberEntity fishingBobberEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)d, (float)e, (float)f);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        this.bindTexture(fishingBobberEntity);
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        int i = 1;
        int j = 2;
        float k = 0.0625F;
        float l = 0.125F;
        float m = 0.125F;
        float n = 0.1875F;
        float o = 1.0F;
        float p = 0.5F;
        float q = 0.5F;
        GlStateManager.rotate(180.0F - this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate((this.dispatcher.options.perspective == 2 ? -1 : 1) * -this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
        if (this.field_13631) {
            GlStateManager.enableColorMaterial();
            GlStateManager.method_12309(this.method_12454(fishingBobberEntity));
        }

        bufferBuilder.begin(7, VertexFormats.POSITION_TEXTURE_NORMAL);
        bufferBuilder.vertex(-0.5, -0.5, 0.0).texture(0.0625, 0.1875).normal(0.0F, 1.0F, 0.0F).next();
        bufferBuilder.vertex(0.5, -0.5, 0.0).texture(0.125, 0.1875).normal(0.0F, 1.0F, 0.0F).next();
        bufferBuilder.vertex(0.5, 0.5, 0.0).texture(0.125, 0.125).normal(0.0F, 1.0F, 0.0F).next();
        bufferBuilder.vertex(-0.5, 0.5, 0.0).texture(0.0625, 0.125).normal(0.0F, 1.0F, 0.0F).next();
        tessellator.draw();
        if (this.field_13631) {
            GlStateManager.method_12315();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        if (fishingBobberEntity.thrower != null && !this.field_13631) {
            int r = fishingBobberEntity.thrower.getDurability() == HandOption.RIGHT ? 1 : -1;
            float s = fishingBobberEntity.thrower.getHandSwingProgress(h);
            float t = MathHelper.sin(MathHelper.sqrt(s) * (float) Math.PI);
            float u = (fishingBobberEntity.thrower.prevBodyYaw + (fishingBobberEntity.thrower.bodyYaw - fishingBobberEntity.thrower.prevBodyYaw) * h)
                * (float) (Math.PI / 180.0);
            double v = MathHelper.sin(u);
            double w = MathHelper.cos(u);
            double x = r * 0.35;
            double y = 0.8;
            double db;
            double eb;
            double fb;
            double gb;
            if ((this.dispatcher.options == null || this.dispatcher.options.perspective <= 0)
                && fishingBobberEntity.thrower == MinecraftClient.getInstance().player) {
                Vec3d vec3d = new Vec3d(r * -0.36, -0.05, 0.4);
                vec3d = vec3d.rotateX(
                    -(fishingBobberEntity.thrower.prevPitch + (fishingBobberEntity.thrower.pitch - fishingBobberEntity.thrower.prevPitch) * h)
                        * (float) (Math.PI / 180.0)
                );
                vec3d = vec3d.rotateY(
                    -(fishingBobberEntity.thrower.prevYaw + (fishingBobberEntity.thrower.yaw - fishingBobberEntity.thrower.prevYaw) * h)
                        * (float) (Math.PI / 180.0)
                );
                vec3d = vec3d.rotateY(t * 0.5F);
                vec3d = vec3d.rotateX(-t * 0.7F);
                db = fishingBobberEntity.thrower.prevX + (fishingBobberEntity.thrower.x - fishingBobberEntity.thrower.prevX) * h + vec3d.x;
                eb = fishingBobberEntity.thrower.prevY + (fishingBobberEntity.thrower.y - fishingBobberEntity.thrower.prevY) * h + vec3d.y;
                fb = fishingBobberEntity.thrower.prevZ + (fishingBobberEntity.thrower.z - fishingBobberEntity.thrower.prevZ) * h + vec3d.z;
                gb = fishingBobberEntity.thrower.getEyeHeight();
            } else {
                db = fishingBobberEntity.thrower.prevX + (fishingBobberEntity.thrower.x - fishingBobberEntity.thrower.prevX) * h - w * x - v * 0.8;
                eb = fishingBobberEntity.thrower.prevY
                    + fishingBobberEntity.thrower.getEyeHeight()
                    + (fishingBobberEntity.thrower.y - fishingBobberEntity.thrower.prevY) * h
                    - 0.45;
                fb = fishingBobberEntity.thrower.prevZ + (fishingBobberEntity.thrower.z - fishingBobberEntity.thrower.prevZ) * h - v * x + w * 0.8;
                gb = fishingBobberEntity.thrower.isSneaking() ? -0.1875 : 0.0;
            }

            double hb = fishingBobberEntity.prevX + (fishingBobberEntity.x - fishingBobberEntity.prevX) * h;
            double ib = fishingBobberEntity.prevY + (fishingBobberEntity.y - fishingBobberEntity.prevY) * h + 0.25;
            double jb = fishingBobberEntity.prevZ + (fishingBobberEntity.z - fishingBobberEntity.prevZ) * h;
            double kb = (float)(db - hb);
            double lb = (float)(eb - ib) + gb;
            double mb = (float)(fb - jb);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            bufferBuilder.begin(3, VertexFormats.POSITION_COLOR);
            int nb = 16;

            for (int ob = 0; ob <= 16; ob++) {
                float pb = ob / 16.0F;
                bufferBuilder.vertex(d + kb * pb, e + lb * (pb * pb + pb) * 0.5 + 0.25, f + mb * pb).color(0, 0, 0, 255).next();
            }

            tessellator.draw();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            super.render(fishingBobberEntity, d, e, f, g, h);
        }
    }

    protected Identifier getTexture(FishingBobberEntity fishingBobberEntity) {
        return PARTICLES;
    }
}

