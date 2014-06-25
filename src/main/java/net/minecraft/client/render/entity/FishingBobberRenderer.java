package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FishingBobberRenderer extends EntityRenderer {
    private static final Identifier PARTICLES_LOCATION = new Identifier("textures/particle/particles.png");

    public FishingBobberRenderer(EntityRenderDispatcher var1) {
        super(var1);
    }

    public void render(FishingBobberEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GlStateManager.enableRescaleNormal();
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.bindTexture(var1);
        Tesselator var10 = Tesselator.INSTANCE;
        byte var11 = 1;
        byte var12 = 2;
        float var13 = (var11 * 8 + 0) / 128.0F;
        float var14 = (var11 * 8 + 8) / 128.0F;
        float var15 = (var12 * 8 + 0) / 128.0F;
        float var16 = (var12 * 8 + 8) / 128.0F;
        float var17 = 1.0F;
        float var18 = 0.5F;
        float var19 = 0.5F;
        GL11.glRotatef(180.0F - this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
        var10.begin();
        var10.normal(0.0F, 1.0F, 0.0F);
        var10.vertex(0.0F - var18, 0.0F - var19, 0.0, var13, var16);
        var10.vertex(var17 - var18, 0.0F - var19, 0.0, var14, var16);
        var10.vertex(var17 - var18, 1.0F - var19, 0.0, var14, var15);
        var10.vertex(0.0F - var18, 1.0F - var19, 0.0, var13, var15);
        var10.end();
        GlStateManager.disableRescaleNormal();
        GL11.glPopMatrix();
        if (var1.thrower != null) {
            float var20 = var1.thrower.getAttackAnimationProgress(var9);
            float var21 = MathHelper.sin(MathHelper.sqrt(var20) * (float) Math.PI);
            double var22 = -0.5;
            Vec3d var24 = new Vec3d(var22, 0.03, 0.8);
            var24 = var24.rotateX(-(var1.thrower.lastPitch + (var1.thrower.pitch - var1.thrower.lastPitch) * var9) * (float) Math.PI / 180.0F);
            var24 = var24.rotateY(-(var1.thrower.lastYaw + (var1.thrower.yaw - var1.thrower.lastYaw) * var9) * (float) Math.PI / 180.0F);
            var24 = var24.rotateY(var21 * 0.5F);
            var24 = var24.rotateX(-var21 * 0.7F);
            double var25 = var1.thrower.lastX + (var1.thrower.x - var1.thrower.lastX) * var9 + var24.x;
            double var27 = var1.thrower.lastY + (var1.thrower.y - var1.thrower.lastY) * var9 + var24.y;
            double var29 = var1.thrower.lastZ + (var1.thrower.z - var1.thrower.lastZ) * var9 + var24.z;
            double var31 = var1.thrower.getEyeHeight();
            if (this.dispatcher.options.perspective > 0 || var1.thrower != Minecraft.getInstance().player) {
                float var33 = (var1.thrower.lastBodyYaw + (var1.thrower.bodyYaw - var1.thrower.lastBodyYaw) * var9) * (float) Math.PI / 180.0F;
                double var34 = MathHelper.sin(var33);
                double var36 = MathHelper.cos(var33);
                var25 = var1.thrower.lastX + (var1.thrower.x - var1.thrower.lastX) * var9 - var36 * 0.35 - var34 * 0.85;
                var27 = var1.thrower.lastY + var31 + (var1.thrower.y - var1.thrower.lastY) * var9 - 0.45;
                var29 = var1.thrower.lastZ + (var1.thrower.z - var1.thrower.lastZ) * var9 - var34 * 0.35 + var36 * 0.85;
            }

            double var52 = var1.lastX + (var1.x - var1.lastX) * var9;
            double var35 = var1.lastY + (var1.y - var1.lastY) * var9 + 0.25;
            double var37 = var1.lastZ + (var1.z - var1.lastZ) * var9;
            double var39 = (float)(var25 - var52);
            double var41 = (float)(var27 - var35) + var31;
            double var43 = (float)(var29 - var37);
            GlStateManager.disableTexture();
            GlStateManager.disableLighting();
            var10.begin(3);
            var10.color(0);
            byte var45 = 16;

            for (int var46 = 0; var46 <= var45; var46++) {
                float var47 = (float)var46 / var45;
                var10.vertex(var2 + var39 * var47, var4 + var41 * (var47 * var47 + var47) * 0.5 + 0.25, var6 + var43 * var47);
            }

            var10.end();
            GlStateManager.enableLighting();
            GlStateManager.enableTexture();
            super.render(var1, var2, var4, var6, var8, var9);
        }
    }

    protected Identifier getTextureLocation(FishingBobberEntity var1) {
        return PARTICLES_LOCATION;
    }
}

