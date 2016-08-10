package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.living.Arm;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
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
        GlStateManager.rotatef((this.dispatcher.options.perspective == 2 ? -1 : 1) * -this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        if (this.solidRender) {
            GlStateManager.enableColorMaterial();
            GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(fishingBobberEntity));
        }

        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_NORMAL);
        bufferBuilder.vertex(-0.5, -0.5, 0.0).texture(0.0625, 0.1875).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(0.5, -0.5, 0.0).texture(0.125, 0.1875).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(0.5, 0.5, 0.0).texture(0.125, 0.125).normal(0.0F, 1.0F, 0.0F).nextVertex();
        bufferBuilder.vertex(-0.5, 0.5, 0.0).texture(0.0625, 0.125).normal(0.0F, 1.0F, 0.0F).nextVertex();
        tesselator.end();
        if (this.solidRender) {
            GlStateManager.tearDownSolidRenderingTextureCombine();
            GlStateManager.disableColorMaterial();
        }

        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        if (fishingBobberEntity.thrower != null && !this.solidRender) {
            int r = fishingBobberEntity.thrower.getMainArm() == Arm.RIGHT ? 1 : -1;
            ItemStack itemStack = fishingBobberEntity.thrower.getItemInMainHand();
            if (itemStack.getItem() != Items.FISHING_ROD) {
                r = -r;
            }

            float s = fishingBobberEntity.thrower.getAttackAnimationProgress(h);
            float t = MathHelper.sin(MathHelper.sqrt(s) * (float) Math.PI);
            float u = (fishingBobberEntity.thrower.lastBodyYaw + (fishingBobberEntity.thrower.bodyYaw - fishingBobberEntity.thrower.lastBodyYaw) * h)
                * (float) (Math.PI / 180.0);
            double v = MathHelper.sin(u);
            double w = MathHelper.cos(u);
            double x = r * 0.35;
            double y = 0.8;
            double db;
            double eb;
            double fb;
            double gb;
            if ((this.dispatcher.options == null || this.dispatcher.options.perspective <= 0) && fishingBobberEntity.thrower == Minecraft.getInstance().player) {
                Vec3d vec3d = new Vec3d(r * -0.36, -0.05, 0.4);
                vec3d = vec3d.rotateX(
                    -(fishingBobberEntity.thrower.lastPitch + (fishingBobberEntity.thrower.pitch - fishingBobberEntity.thrower.lastPitch) * h)
                        * (float) (Math.PI / 180.0)
                );
                vec3d = vec3d.rotateY(
                    -(fishingBobberEntity.thrower.lastYaw + (fishingBobberEntity.thrower.yaw - fishingBobberEntity.thrower.lastYaw) * h)
                        * (float) (Math.PI / 180.0)
                );
                vec3d = vec3d.rotateY(t * 0.5F);
                vec3d = vec3d.rotateX(-t * 0.7F);
                db = fishingBobberEntity.thrower.lastX + (fishingBobberEntity.thrower.x - fishingBobberEntity.thrower.lastX) * h + vec3d.x;
                eb = fishingBobberEntity.thrower.lastY + (fishingBobberEntity.thrower.y - fishingBobberEntity.thrower.lastY) * h + vec3d.y;
                fb = fishingBobberEntity.thrower.lastZ + (fishingBobberEntity.thrower.z - fishingBobberEntity.thrower.lastZ) * h + vec3d.z;
                gb = fishingBobberEntity.thrower.getEyeHeight();
            } else {
                db = fishingBobberEntity.thrower.lastX + (fishingBobberEntity.thrower.x - fishingBobberEntity.thrower.lastX) * h - w * x - v * 0.8;
                eb = fishingBobberEntity.thrower.lastY
                    + fishingBobberEntity.thrower.getEyeHeight()
                    + (fishingBobberEntity.thrower.y - fishingBobberEntity.thrower.lastY) * h
                    - 0.45;
                fb = fishingBobberEntity.thrower.lastZ + (fishingBobberEntity.thrower.z - fishingBobberEntity.thrower.lastZ) * h - v * x + w * 0.8;
                gb = fishingBobberEntity.thrower.isSneaking() ? -0.1875 : 0.0;
            }

            double hb = fishingBobberEntity.lastX + (fishingBobberEntity.x - fishingBobberEntity.lastX) * h;
            double ib = fishingBobberEntity.lastY + (fishingBobberEntity.y - fishingBobberEntity.lastY) * h + 0.25;
            double jb = fishingBobberEntity.lastZ + (fishingBobberEntity.z - fishingBobberEntity.lastZ) * h;
            double kb = (float)(db - hb);
            double lb = (float)(eb - ib) + gb;
            double mb = (float)(fb - jb);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
            int nb = 16;

            for (int ob = 0; ob <= 16; ob++) {
                float pb = ob / 16.0F;
                bufferBuilder.vertex(d + kb * pb, e + lb * (pb * pb + pb) * 0.5 + 0.25, f + mb * pb).color(0, 0, 0, 255).nextVertex();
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

