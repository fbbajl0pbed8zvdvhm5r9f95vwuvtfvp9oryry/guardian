package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Tessellator;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FishingBobberEntityRenderer extends EntityRenderer {
    private static final Identifier PARTICLES = new Identifier("textures/particle/particles.png");

    public void render(FishingBobberEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
        GL11.glEnable(32826);
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        this.method_5746(var1);
        Tessellator var10 = Tessellator.INSTANCE;
        byte var11 = 1;
        byte var12 = 2;
        float var13 = (var11 * 8 + 0) / 128.0F;
        float var14 = (var11 * 8 + 8) / 128.0F;
        float var15 = (var12 * 8 + 0) / 128.0F;
        float var16 = (var12 * 8 + 8) / 128.0F;
        float var17 = 1.0F;
        float var18 = 0.5F;
        float var19 = 0.5F;
        GL11.glRotatef(180.0F - this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(-this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
        var10.begin();
        var10.normal(0.0F, 1.0F, 0.0F);
        var10.vertex(0.0F - var18, 0.0F - var19, 0.0, var13, var16);
        var10.vertex(var17 - var18, 0.0F - var19, 0.0, var14, var16);
        var10.vertex(var17 - var18, 1.0F - var19, 0.0, var14, var15);
        var10.vertex(0.0F - var18, 1.0F - var19, 0.0, var13, var15);
        var10.end();
        GL11.glDisable(32826);
        GL11.glPopMatrix();
        if (var1.thrower != null) {
            float var20 = var1.thrower.getHandSwingProgress(var9);
            float var21 = MathHelper.sin(MathHelper.sqrt(var20) * (float) Math.PI);
            Vec3d var22 = var1.world.method_22399().method_22408(-0.5, 0.03, 0.8);
            var22.rotateX(-(var1.thrower.prevPitch + (var1.thrower.pitch - var1.thrower.prevPitch) * var9) * (float) Math.PI / 180.0F);
            var22.rotateY(-(var1.thrower.prevYaw + (var1.thrower.yaw - var1.thrower.prevYaw) * var9) * (float) Math.PI / 180.0F);
            var22.rotateY(var21 * 0.5F);
            var22.rotateX(-var21 * 0.7F);
            double var23 = var1.thrower.prevX + (var1.thrower.x - var1.thrower.prevX) * var9 + var22.x;
            double var25 = var1.thrower.prevY + (var1.thrower.y - var1.thrower.prevY) * var9 + var22.y;
            double var27 = var1.thrower.prevZ + (var1.thrower.z - var1.thrower.prevZ) * var9 + var22.z;
            double var29 = var1.thrower == MinecraftClient.getInstance().field_3805 ? 0.0 : var1.thrower.getEyeHeight();
            if (this.dispatcher.options.perspective > 0 || var1.thrower != MinecraftClient.getInstance().field_3805) {
                float var31 = (var1.thrower.prevBodyYaw + (var1.thrower.bodyYaw - var1.thrower.prevBodyYaw) * var9) * (float) Math.PI / 180.0F;
                double var32 = MathHelper.sin(var31);
                double var34 = MathHelper.cos(var31);
                var23 = var1.thrower.prevX + (var1.thrower.x - var1.thrower.prevX) * var9 - var34 * 0.35 - var32 * 0.85;
                var25 = var1.thrower.prevY + var29 + (var1.thrower.y - var1.thrower.prevY) * var9 - 0.45;
                var27 = var1.thrower.prevZ + (var1.thrower.z - var1.thrower.prevZ) * var9 - var32 * 0.35 + var34 * 0.85;
            }

            double var46 = var1.prevX + (var1.x - var1.prevX) * var9;
            double var33 = var1.prevY + (var1.y - var1.prevY) * var9 + 0.25;
            double var35 = var1.prevZ + (var1.z - var1.prevZ) * var9;
            double var37 = (float)(var23 - var46);
            double var39 = (float)(var25 - var33);
            double var41 = (float)(var27 - var35);
            GL11.glDisable(3553);
            GL11.glDisable(2896);
            var10.begin(3);
            var10.color(0);
            byte var43 = 16;

            for (int var44 = 0; var44 <= var43; var44++) {
                float var45 = (float)var44 / var43;
                var10.vertex(var2 + var37 * var45, var4 + var39 * (var45 * var45 + var45) * 0.5 + 0.25, var6 + var41 * var45);
            }

            var10.end();
            GL11.glEnable(2896);
            GL11.glEnable(3553);
        }
    }

    protected Identifier getTexture(FishingBobberEntity var1) {
        return PARTICLES;
    }
}

