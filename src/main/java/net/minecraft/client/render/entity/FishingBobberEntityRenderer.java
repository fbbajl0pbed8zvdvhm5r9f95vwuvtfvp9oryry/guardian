package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.AbsoluteHand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class FishingBobberEntityRenderer extends EntityRenderer<FishingBobberEntity> {
    private static final Identifier SKIN = new Identifier("textures/entity/fishing_hook.png");

    public FishingBobberEntityRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher);
    }

    public void method_3974(FishingBobberEntity fishingBobberEntity, double d, double e, double f, float g, float h) {
        PlayerEntity playerEntity = fishingBobberEntity.getOwner();
        if (playerEntity != null && !this.renderOutlines) {
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d, (float)e, (float)f);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            this.bindEntityTexture(fishingBobberEntity);
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBufferBuilder();
            float i = 1.0F;
            float j = 0.5F;
            float k = 0.5F;
            GlStateManager.rotatef(180.0F - this.renderManager.cameraYaw, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef((this.renderManager.gameOptions.perspective == 2 ? -1 : 1) * -this.renderManager.cameraPitch, 1.0F, 0.0F, 0.0F);
            if (this.renderOutlines) {
                GlStateManager.enableColorMaterial();
                GlStateManager.setupSolidRenderingTextureCombine(this.getOutlineColor(fishingBobberEntity));
            }

            bufferBuilder.method_1328(7, VertexFormats.field_1589);
            bufferBuilder.vertex(-0.5, -0.5, 0.0).texture(0.0, 1.0).normal(0.0F, 1.0F, 0.0F).next();
            bufferBuilder.vertex(0.5, -0.5, 0.0).texture(1.0, 1.0).normal(0.0F, 1.0F, 0.0F).next();
            bufferBuilder.vertex(0.5, 0.5, 0.0).texture(1.0, 0.0).normal(0.0F, 1.0F, 0.0F).next();
            bufferBuilder.vertex(-0.5, 0.5, 0.0).texture(0.0, 0.0).normal(0.0F, 1.0F, 0.0F).next();
            tessellator.draw();
            if (this.renderOutlines) {
                GlStateManager.tearDownSolidRenderingTextureCombine();
                GlStateManager.disableColorMaterial();
            }

            GlStateManager.disableRescaleNormal();
            GlStateManager.popMatrix();
            int l = playerEntity.getMainHand() == AbsoluteHand.field_6183 ? 1 : -1;
            ItemStack itemStack = playerEntity.getMainHandStack();
            if (itemStack.getItem() != Items.field_8378) {
                l = -l;
            }

            float m = playerEntity.getHandSwingProgress(h);
            float n = MathHelper.sin(MathHelper.sqrt(m) * (float) Math.PI);
            float o = MathHelper.lerp(h, playerEntity.field_6220, playerEntity.field_6283) * (float) (Math.PI / 180.0);
            double p = MathHelper.sin(o);
            double q = MathHelper.cos(o);
            double r = l * 0.35;
            double s = 0.8;
            double y;
            double z;
            double ab;
            double bb;
            if ((this.renderManager.gameOptions == null || this.renderManager.gameOptions.perspective <= 0)
                && playerEntity == MinecraftClient.getInstance().field_1724) {
                double x = this.renderManager.gameOptions.fov;
                x /= 100.0;
                Vec3d vec3d = new Vec3d(l * -0.36 * x, -0.045 * x, 0.4);
                vec3d = vec3d.rotateX(-MathHelper.lerp(h, playerEntity.prevPitch, playerEntity.pitch) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(-MathHelper.lerp(h, playerEntity.prevYaw, playerEntity.yaw) * (float) (Math.PI / 180.0));
                vec3d = vec3d.rotateY(n * 0.5F);
                vec3d = vec3d.rotateX(-n * 0.7F);
                y = MathHelper.lerp(h, playerEntity.prevX, playerEntity.x) + vec3d.x;
                z = MathHelper.lerp(h, playerEntity.prevY, playerEntity.y) + vec3d.y;
                ab = MathHelper.lerp(h, playerEntity.prevZ, playerEntity.z) + vec3d.z;
                bb = playerEntity.getStandingEyeHeight();
            } else {
                y = MathHelper.lerp(h, playerEntity.prevX, playerEntity.x) - q * r - p * 0.8;
                z = playerEntity.prevY + playerEntity.getStandingEyeHeight() + (playerEntity.y - playerEntity.prevY) * h - 0.45;
                ab = MathHelper.lerp(h, playerEntity.prevZ, playerEntity.z) - p * r + q * 0.8;
                bb = playerEntity.isInSneakingPose() ? -0.1875 : 0.0;
            }

            double cb = MathHelper.lerp(h, fishingBobberEntity.prevX, fishingBobberEntity.x);
            double db = MathHelper.lerp(h, fishingBobberEntity.prevY, fishingBobberEntity.y) + 0.25;
            double eb = MathHelper.lerp(h, fishingBobberEntity.prevZ, fishingBobberEntity.z);
            double fb = (float)(y - cb);
            double gb = (float)(z - db) + bb;
            double hb = (float)(ab - eb);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            bufferBuilder.method_1328(3, VertexFormats.field_1576);
            int ib = 16;

            for (int jb = 0; jb <= 16; jb++) {
                float kb = jb / 16.0F;
                bufferBuilder.vertex(d + fb * kb, e + gb * (kb * kb + kb) * 0.5 + 0.25, f + hb * kb).color(0, 0, 0, 255).next();
            }

            tessellator.draw();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            super.render(fishingBobberEntity, d, e, f, g, h);
        }
    }

    protected Identifier method_3975(FishingBobberEntity fishingBobberEntity) {
        return SKIN;
    }
}

