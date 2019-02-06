package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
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
    private static final Identifier PARTICLES_LOCATION = new Identifier("textures/entity/fishing_hook.png");

    public FishingBobberRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void render(FishingBobberEntity fishingBobberEntity, double d, double e, double f, float g, float h) {
        PlayerEntity playerEntity = fishingBobberEntity.getOwner();
        if (playerEntity != null && !this.solidRender) {
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)d, (float)e, (float)f);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scale(0.5F, 0.5F, 0.5F);
            this.bindTexture(fishingBobberEntity);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            float i = 1.0F;
            float j = 0.5F;
            float k = 0.5F;
            GlStateManager.rotate(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotate((this.dispatcher.options.perspective == 2 ? -1 : 1) * -this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
            if (this.solidRender) {
                GlStateManager.enableColorMaterial();
                GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(fishingBobberEntity));
            }

            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_NORMAL);
            bufferBuilder.vertex(-0.5, -0.5, 0.0).texture(0.0, 1.0).normal(0.0F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(0.5, -0.5, 0.0).texture(1.0, 1.0).normal(0.0F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(0.5, 0.5, 0.0).texture(1.0, 0.0).normal(0.0F, 1.0F, 0.0F).nextVertex();
            bufferBuilder.vertex(-0.5, 0.5, 0.0).texture(0.0, 0.0).normal(0.0F, 1.0F, 0.0F).nextVertex();
            tessellator.end();
            if (this.solidRender) {
                GlStateManager.tearDownSolidRenderingTextureCombine();
                GlStateManager.diableColorMaterial();
            }

            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            int l = playerEntity.getMainArm() == Arm.RIGHT ? 1 : -1;
            ItemStack itemStack = playerEntity.getItemInMainHand();
            if (itemStack.getItem() != Items.FISHING_ROD) {
                l = -l;
            }

            float m = playerEntity.getAttackAnimationProgress(h);
            float n = MathHelper.sin(MathHelper.sqrt(m) * (float) Math.PI);
            float o = MathHelper.m_59757993(h, playerEntity.lastBodyYaw, playerEntity.bodyYaw) * (float) (Math.PI / 180.0);
            double p = MathHelper.sin(o);
            double q = MathHelper.cos(o);
            double r = l * 0.35;
            double s = 0.8;
            double y;
            double z;
            double ab;
            double bb;
            if ((this.dispatcher.options == null || this.dispatcher.options.perspective <= 0) && playerEntity == Minecraft.getInstance().player) {
                double x = this.dispatcher.options.fov;
                x /= 100.0;
                Vec3d vec3d = new Vec3d(l * -0.36 * x, -0.045 * x, 0.4);
                vec3d = vec3d.rotateX(-MathHelper.m_59757993(h, playerEntity.lastPitch, playerEntity.pitch) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(-MathHelper.m_59757993(h, playerEntity.lastYaw, playerEntity.yaw) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(n * 0.5F);
                vec3d = vec3d.rotateX(-n * 0.7F);
                y = MathHelper.m_23874002(h, playerEntity.lastX, playerEntity.x) + vec3d.x;
                z = MathHelper.m_23874002(h, playerEntity.lastY, playerEntity.y) + vec3d.y;
                ab = MathHelper.m_23874002(h, playerEntity.lastZ, playerEntity.z) + vec3d.z;
                bb = playerEntity.getEyeHeight();
            } else {
                y = MathHelper.m_23874002(h, playerEntity.lastX, playerEntity.x) - q * r - p * 0.8;
                z = playerEntity.lastY + playerEntity.getEyeHeight() + (playerEntity.y - playerEntity.lastY) * h - 0.45;
                ab = MathHelper.m_23874002(h, playerEntity.lastZ, playerEntity.z) - p * r + q * 0.8;
                bb = playerEntity.isSneaking() ? -0.1875 : 0.0;
            }

            double cb = MathHelper.m_23874002(h, fishingBobberEntity.lastX, fishingBobberEntity.x);
            double db = MathHelper.m_23874002(h, fishingBobberEntity.lastY, fishingBobberEntity.y) + 0.25;
            double eb = MathHelper.m_23874002(h, fishingBobberEntity.lastZ, fishingBobberEntity.z);
            double fb = (float)(y - cb);
            double gb = (float)(z - db) + bb;
            double hb = (float)(ab - eb);
            GlStateManager.disableBoundTexture();
            GlStateManager.disableLighting();
            bufferBuilder.begin(3, DefaultVertexFormat.POSITION_COLOR);
            int ib = 16;

            for (int jb = 0; jb <= 16; jb++) {
                float kb = jb / 16.0F;
                bufferBuilder.vertex(d + fb * kb, e + gb * (kb * kb + kb) * 0.5 + 0.25, f + hb * kb).color(0, 0, 0, 255).nextVertex();
            }

            tessellator.end();
            GlStateManager.enableLighting();
            GlStateManager.enableBoundTexture();
            super.render(fishingBobberEntity, d, e, f, g, h);
        }
    }

    protected Identifier getTextureLocation(FishingBobberEntity fishingBobberEntity) {
        return PARTICLES_LOCATION;
    }
}

