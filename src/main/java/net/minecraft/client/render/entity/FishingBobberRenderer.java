package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.player.PlayerEntity;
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
        PlayerEntity playerEntity = fishingBobberEntity.getOwner();
        if (playerEntity != null && !this.solidRender) {
            GlStateManager.m_55305366();
            GlStateManager.m_36201038((float)d, (float)e, (float)f);
            GlStateManager.enableRescaleNormal();
            GlStateManager.m_77345436(0.5F, 0.5F, 0.5F);
            this.bindTexture(fishingBobberEntity);
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            int i = 1;
            int j = 2;
            float k = 0.03125F;
            float l = 0.0625F;
            float m = 0.0625F;
            float n = 0.09375F;
            float o = 1.0F;
            float p = 0.5F;
            float q = 0.5F;
            GlStateManager.m_51248307(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.m_51248307((this.dispatcher.options.perspective == 2 ? -1 : 1) * -this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            if (this.solidRender) {
                GlStateManager.enableColorMaterial();
                GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(fishingBobberEntity));
            }

            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_NORMAL);
            bufferBuilder.vertex(-0.5, -0.5, 0.0).texture(0.03125, 0.09375).normal(0.0F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(0.5, -0.5, 0.0).texture(0.0625, 0.09375).normal(0.0F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(0.5, 0.5, 0.0).texture(0.0625, 0.0625).normal(0.0F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(-0.5, 0.5, 0.0).texture(0.03125, 0.0625).normal(0.0F, 1.0F, 0.0F).nextVertex();
            tesselator.end();
            if (this.solidRender) {
                GlStateManager.tearDownSolidRenderingTextureCombine();
                GlStateManager.disableColorMaterial();
            }

            GlStateManager.disableRescaleNormal();
            GlStateManager.m_23590488();
            int r = playerEntity.getMainArm() == Arm.RIGHT ? 1 : -1;
            ItemStack itemStack = playerEntity.getItemInMainHand();
            if (itemStack.getItem() != Items.FISHING_ROD) {
                r = -r;
            }

            float s = playerEntity.getAttackAnimationProgress(h);
            float t = MathHelper.sin(MathHelper.sqrt(s) * (float) Math.PI);
            float u = (playerEntity.lastBodyYaw + (playerEntity.bodyYaw - playerEntity.lastBodyYaw) * h) * (float) (Math.PI / 180.0);
            double v = MathHelper.sin(u);
            double w = MathHelper.cos(u);
            double x = r * 0.35;
            double y = 0.8;
            double eb;
            double fb;
            double gb;
            double hb;
            if ((this.dispatcher.options == null || this.dispatcher.options.perspective <= 0) && playerEntity == Minecraft.getInstance().player) {
                double db = this.dispatcher.options.fov;
                db /= 100.0;
                Vec3d vec3d = new Vec3d(r * -0.36 * db, -0.045 * db, 0.4);
                vec3d = vec3d.rotateX(-(playerEntity.lastPitch + (playerEntity.pitch - playerEntity.lastPitch) * h) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(-(playerEntity.lastYaw + (playerEntity.yaw - playerEntity.lastYaw) * h) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(t * 0.5F);
                vec3d = vec3d.rotateX(-t * 0.7F);
                eb = playerEntity.lastX + (playerEntity.x - playerEntity.lastX) * h + vec3d.x;
                fb = playerEntity.lastY + (playerEntity.y - playerEntity.lastY) * h + vec3d.y;
                gb = playerEntity.lastZ + (playerEntity.z - playerEntity.lastZ) * h + vec3d.z;
                hb = playerEntity.getEyeHeight();
            } else {
                eb = playerEntity.lastX + (playerEntity.x - playerEntity.lastX) * h - w * x - v * 0.8;
                fb = playerEntity.lastY + playerEntity.getEyeHeight() + (playerEntity.y - playerEntity.lastY) * h - 0.45;
                gb = playerEntity.lastZ + (playerEntity.z - playerEntity.lastZ) * h - v * x + w * 0.8;
                hb = playerEntity.isSneaking() ? -0.1875 : 0.0;
            }

            double ib = fishingBobberEntity.lastX + (fishingBobberEntity.x - fishingBobberEntity.lastX) * h;
            double jb = fishingBobberEntity.lastY + (fishingBobberEntity.y - fishingBobberEntity.lastY) * h + 0.25;
            double kb = fishingBobberEntity.lastZ + (fishingBobberEntity.z - fishingBobberEntity.lastZ) * h;
            double lb = (float)(eb - ib);
            double mb = (float)(fb - jb) + hb;
            double nb = (float)(gb - kb);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
            int ob = 16;

            for (int pb = 0; pb <= 16; pb++) {
                float qb = pb / 16.0F;
                bufferBuilder.vertex(d + lb * qb, e + mb * (qb * qb + qb) * 0.5 + 0.25, f + nb * qb).color(0, 0, 0, 255).nextVertex();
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

