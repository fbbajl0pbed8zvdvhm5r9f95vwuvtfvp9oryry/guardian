package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class FishingBobberEntityRenderer extends EntityRenderer {
    private static final Identifier PARTICLES = new Identifier("textures/particle/particles.png");

    public FishingBobberEntityRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    public void render(FishingBobberEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)var2, (float)var4, (float)var6);
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(0.5F, 0.5F, 0.5F);
        this.bindTexture(var1);
        Tessellator var10 = Tessellator.getInstance();
        BufferBuilder var11 = var10.getBuffer();
        byte var12 = 1;
        byte var13 = 2;
        float var14 = (var12 * 8 + 0) / 128.0F;
        float var15 = (var12 * 8 + 8) / 128.0F;
        float var16 = (var13 * 8 + 0) / 128.0F;
        float var17 = (var13 * 8 + 8) / 128.0F;
        float var18 = 1.0F;
        float var19 = 0.5F;
        float var20 = 0.5F;
        GlStateManager.rotate(180.0F - this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
        var11.method_21806();
        var11.method_21808(0.0F, 1.0F, 0.0F);
        var11.method_9728(0.0F - var19, 0.0F - var20, 0.0, var14, var17);
        var11.method_9728(var18 - var19, 0.0F - var20, 0.0, var15, var17);
        var11.method_9728(var18 - var19, 1.0F - var20, 0.0, var15, var16);
        var11.method_9728(0.0F - var19, 1.0F - var20, 0.0, var14, var16);
        var10.method_9927();
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
        if (var1.thrower != null) {
            float var21 = var1.thrower.getHandSwingProgress(var9);
            float var22 = MathHelper.sin(MathHelper.sqrt(var21) * (float) Math.PI);
            Vec3d var23 = new Vec3d(-0.36, 0.03, 0.35);
            var23 = var23.rotateX(-(var1.thrower.prevPitch + (var1.thrower.pitch - var1.thrower.prevPitch) * var9) * (float) Math.PI / 180.0F);
            var23 = var23.rotateY(-(var1.thrower.prevYaw + (var1.thrower.yaw - var1.thrower.prevYaw) * var9) * (float) Math.PI / 180.0F);
            var23 = var23.rotateY(var22 * 0.5F);
            var23 = var23.rotateX(-var22 * 0.7F);
            double var24 = var1.thrower.prevX + (var1.thrower.x - var1.thrower.prevX) * var9 + var23.x;
            double var26 = var1.thrower.prevY + (var1.thrower.y - var1.thrower.prevY) * var9 + var23.y;
            double var28 = var1.thrower.prevZ + (var1.thrower.z - var1.thrower.prevZ) * var9 + var23.z;
            double var30 = var1.thrower.getEyeHeight();
            if (this.dispatcher.options != null && this.dispatcher.options.perspective > 0 || var1.thrower != MinecraftClient.getInstance().player) {
                float var32 = (var1.thrower.prevBodyYaw + (var1.thrower.bodyYaw - var1.thrower.prevBodyYaw) * var9) * (float) Math.PI / 180.0F;
                double var33 = MathHelper.sin(var32);
                double var35 = MathHelper.cos(var32);
                double var37 = 0.35;
                double var39 = 0.8;
                var24 = var1.thrower.prevX + (var1.thrower.x - var1.thrower.prevX) * var9 - var35 * 0.35 - var33 * 0.8;
                var26 = var1.thrower.prevY + var30 + (var1.thrower.y - var1.thrower.prevY) * var9 - 0.45;
                var28 = var1.thrower.prevZ + (var1.thrower.z - var1.thrower.prevZ) * var9 - var33 * 0.35 + var35 * 0.8;
                var30 = var1.thrower.isSneaking() ? -0.1875 : 0.0;
            }

            double var51 = var1.prevX + (var1.x - var1.prevX) * var9;
            double var34 = var1.prevY + (var1.y - var1.prevY) * var9 + 0.25;
            double var36 = var1.prevZ + (var1.z - var1.prevZ) * var9;
            double var38 = (float)(var24 - var51);
            double var40 = (float)(var26 - var34) + var30;
            double var42 = (float)(var28 - var36);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            var11.method_9737(3);
            var11.method_21807(0);
            byte var44 = 16;

            for (int var45 = 0; var45 <= var44; var45++) {
                float var46 = (float)var45 / var44;
                var11.method_9742(var2 + var38 * var46, var4 + var40 * (var46 * var46 + var46) * 0.5 + 0.25, var6 + var42 * var46);
            }

            var10.method_9927();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            super.render(var1, var2, var4, var6, var8, var9);
        }
    }

    protected Identifier getTexture(FishingBobberEntity var1) {
        return PARTICLES;
    }
}

