package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.ModelBox;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class MobEntityRenderer extends EntityRenderer {
    protected EntityModel field_2130;
    protected EntityModel field_2131;

    public MobEntityRenderer(EntityModel var1, float var2) {
        this.field_2130 = var1;
        this.shadowSize = var2;
    }

    public void method_1556(EntityModel var1) {
        this.field_2131 = var1;
    }

    private float method_1555(float var1, float var2, float var3) {
        float var4 = var2 - var1;

        while (var4 < -180.0F) {
            var4 += 360.0F;
        }

        while (var4 >= 180.0F) {
            var4 -= 360.0F;
        }

        return var1 + var3 * var4;
    }

    public void render(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glDisable(2884);
        this.field_2130.handSwingProgress = this.method_1570(var1, var9);
        if (this.field_2131 != null) {
            this.field_2131.handSwingProgress = this.field_2130.handSwingProgress;
        }

        this.field_2130.riding = var1.hasVehicle();
        if (this.field_2131 != null) {
            this.field_2131.riding = this.field_2130.riding;
        }

        this.field_2130.child = var1.method_2662();
        if (this.field_2131 != null) {
            this.field_2131.child = this.field_2130.child;
        }

        try {
            float var10 = this.method_1555(var1.field_3314, var1.field_3313, var9);
            float var11 = this.method_1555(var1.field_3316, var1.field_3315, var9);
            float var12 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var9;
            this.method_1558(var1, var2, var4, var6);
            float var13 = this.method_1560(var1, var9);
            this.method_1562(var1, var13, var10, var9);
            float var14 = 0.0625F;
            GL11.glEnable(32826);
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            this.method_1567(var1, var9);
            GL11.glTranslatef(0.0F, -24.0F * var14 - 0.0078125F, 0.0F);
            float var15 = var1.field_3308 + (var1.field_3309 - var1.field_3308) * var9;
            float var16 = var1.field_3330 - var1.field_3309 * (1.0F - var9);
            if (var1.method_2662()) {
                var16 *= 3.0F;
            }

            if (var15 > 1.0F) {
                var15 = 1.0F;
            }

            GL11.glEnable(3008);
            this.field_2130.method_1177(var1, var16, var15, var9);
            this.method_1563(var1, var16, var15, var13, var11 - var10, var12, var14);

            for (int var17 = 0; var17 < 4; var17++) {
                int var18 = this.method_1564(var1, var17, var9);
                if (var18 > 0) {
                    this.field_2131.method_1177(var1, var16, var15, var9);
                    this.field_2131.render(var1, var16, var15, var13, var11 - var10, var12, var14);
                    if ((var18 & 240) == 16) {
                        this.method_4337(var1, var17, var9);
                        this.field_2131.render(var1, var16, var15, var13, var11 - var10, var12, var14);
                    }

                    if ((var18 & 15) == 15) {
                        float var19 = var1.ticksAlive + var9;
                        this.method_1529("%blur%/misc/glint.png");
                        GL11.glEnable(3042);
                        float var20 = 0.5F;
                        GL11.glColor4f(var20, var20, var20, 1.0F);
                        GL11.glDepthFunc(514);
                        GL11.glDepthMask(false);

                        for (int var21 = 0; var21 < 2; var21++) {
                            GL11.glDisable(2896);
                            float var22 = 0.76F;
                            GL11.glColor4f(0.5F * var22, 0.25F * var22, 0.8F * var22, 1.0F);
                            GL11.glBlendFunc(768, 1);
                            GL11.glMatrixMode(5890);
                            GL11.glLoadIdentity();
                            float var23 = var19 * (0.001F + var21 * 0.003F) * 20.0F;
                            float var24 = 0.33333334F;
                            GL11.glScalef(var24, var24, var24);
                            GL11.glRotatef(30.0F - var21 * 60.0F, 0.0F, 0.0F, 1.0F);
                            GL11.glTranslatef(0.0F, var23, 0.0F);
                            GL11.glMatrixMode(5888);
                            this.field_2131.render(var1, var16, var15, var13, var11 - var10, var12, var14);
                        }

                        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                        GL11.glMatrixMode(5890);
                        GL11.glDepthMask(true);
                        GL11.glLoadIdentity();
                        GL11.glMatrixMode(5888);
                        GL11.glEnable(2896);
                        GL11.glDisable(3042);
                        GL11.glDepthFunc(515);
                    }

                    GL11.glDisable(3042);
                    GL11.glEnable(3008);
                }
            }

            GL11.glDepthMask(true);
            this.method_1569(var1, var9);
            float var26 = var1.getBrightnessAtEyes(var9);
            int var27 = this.method_1561(var1, var26, var9);
            GLX.gl13ActiveTexture(GLX.lightmapTextureUnit);
            GL11.glDisable(3553);
            GLX.gl13ActiveTexture(GLX.textureUnit);
            if ((var27 >> 24 & 0xFF) > 0 || var1.hurtTime > 0 || var1.deathTime > 0) {
                GL11.glDisable(3553);
                GL11.glDisable(3008);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glDepthFunc(514);
                if (var1.hurtTime > 0 || var1.deathTime > 0) {
                    GL11.glColor4f(var26, 0.0F, 0.0F, 0.4F);
                    this.field_2130.render(var1, var16, var15, var13, var11 - var10, var12, var14);

                    for (int var28 = 0; var28 < 4; var28++) {
                        if (this.method_1568(var1, var28, var9) >= 0) {
                            GL11.glColor4f(var26, 0.0F, 0.0F, 0.4F);
                            this.field_2131.render(var1, var16, var15, var13, var11 - var10, var12, var14);
                        }
                    }
                }

                if ((var27 >> 24 & 0xFF) > 0) {
                    float var29 = (var27 >> 16 & 0xFF) / 255.0F;
                    float var30 = (var27 >> 8 & 0xFF) / 255.0F;
                    float var31 = (var27 & 0xFF) / 255.0F;
                    float var32 = (var27 >> 24 & 0xFF) / 255.0F;
                    GL11.glColor4f(var29, var30, var31, var32);
                    this.field_2130.render(var1, var16, var15, var13, var11 - var10, var12, var14);

                    for (int var33 = 0; var33 < 4; var33++) {
                        if (this.method_1568(var1, var33, var9) >= 0) {
                            GL11.glColor4f(var29, var30, var31, var32);
                            this.field_2131.render(var1, var16, var15, var13, var11 - var10, var12, var14);
                        }
                    }
                }

                GL11.glDepthFunc(515);
                GL11.glDisable(3042);
                GL11.glEnable(3008);
                GL11.glEnable(3553);
            }

            GL11.glDisable(32826);
        } catch (Exception var25) {
            var25.printStackTrace();
        }

        GLX.gl13ActiveTexture(GLX.lightmapTextureUnit);
        GL11.glEnable(3553);
        GLX.gl13ActiveTexture(GLX.textureUnit);
        GL11.glEnable(2884);
        GL11.glPopMatrix();
        this.method_1566(var1, var2, var4, var6);
    }

    protected void method_1563(MobEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.method_5182(var1);
        if (!var1.isInvisible()) {
            this.field_2130.render(var1, var2, var3, var4, var5, var6, var7);
        } else if (!var1.isInvisibleTo(Minecraft.getMinecraft().playerEntity)) {
            GL11.glPushMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.15F);
            GL11.glDepthMask(false);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glAlphaFunc(516, 0.003921569F);
            this.field_2130.render(var1, var2, var3, var4, var5, var6, var7);
            GL11.glDisable(3042);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glPopMatrix();
            GL11.glDepthMask(true);
        } else {
            this.field_2130.setAngles(var2, var3, var4, var5, var6, var7, var1);
        }
    }

    protected void method_5182(MobEntity var1) {
        this.method_1529(var1.getTexture());
    }

    protected void method_1558(MobEntity var1, double var2, double var4, double var6) {
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
    }

    protected void method_1562(MobEntity var1, float var2, float var3, float var4) {
        GL11.glRotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
        if (var1.deathTime > 0) {
            float var5 = (var1.deathTime + var4 - 1.0F) / 20.0F * 1.6F;
            var5 = MathHelper.sqrt(var5);
            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            GL11.glRotatef(var5 * this.method_1557(var1), 0.0F, 0.0F, 1.0F);
        }
    }

    protected float method_1570(MobEntity var1, float var2) {
        return var1.method_2661(var2);
    }

    protected float method_1560(MobEntity var1, float var2) {
        return var1.ticksAlive + var2;
    }

    protected void method_1569(MobEntity var1, float var2) {
    }

    protected void method_4338(MobEntity var1, float var2) {
        int var3 = var1.method_4477();
        if (var3 > 0) {
            AbstractArrowEntity var4 = new AbstractArrowEntity(var1.world, var1.x, var1.y, var1.z);
            Random var5 = new Random(var1.id);
            DiffuseLighting.disable();

            for (int var6 = 0; var6 < var3; var6++) {
                GL11.glPushMatrix();
                ModelPart var7 = this.field_2130.method_4273(var5);
                ModelBox var8 = (ModelBox)var7.cuboids.get(var5.nextInt(var7.cuboids.size()));
                var7.preRender(0.0625F);
                float var9 = var5.nextFloat();
                float var10 = var5.nextFloat();
                float var11 = var5.nextFloat();
                float var12 = (var8.minX + (var8.maxX - var8.minX) * var9) / 16.0F;
                float var13 = (var8.minY + (var8.maxY - var8.minY) * var10) / 16.0F;
                float var14 = (var8.minZ + (var8.maxZ - var8.minZ) * var11) / 16.0F;
                GL11.glTranslatef(var12, var13, var14);
                var9 = var9 * 2.0F - 1.0F;
                var10 = var10 * 2.0F - 1.0F;
                var11 = var11 * 2.0F - 1.0F;
                var9 *= -1.0F;
                var10 *= -1.0F;
                var11 *= -1.0F;
                float var15 = MathHelper.sqrt(var9 * var9 + var11 * var11);
                var4.prevYaw = var4.yaw = (float)(Math.atan2(var9, var11) * 180.0 / (float) Math.PI);
                var4.prevPitch = var4.pitch = (float)(Math.atan2(var10, var15) * 180.0 / (float) Math.PI);
                double var16 = 0.0;
                double var18 = 0.0;
                double var20 = 0.0;
                float var22 = 0.0F;
                this.dispatcher.render(var4, var16, var18, var20, var22, var2);
                GL11.glPopMatrix();
            }

            DiffuseLighting.enableNormally();
        }
    }

    protected int method_1568(MobEntity var1, int var2, float var3) {
        return this.method_1564(var1, var2, var3);
    }

    protected int method_1564(MobEntity var1, int var2, float var3) {
        return -1;
    }

    protected void method_4337(MobEntity var1, int var2, float var3) {
    }

    protected float method_1557(MobEntity var1) {
        return 90.0F;
    }

    protected int method_1561(MobEntity var1, float var2, float var3) {
        return 0;
    }

    protected void method_1567(MobEntity var1, float var2) {
    }

    protected void method_1566(MobEntity var1, double var2, double var4, double var6) {
        if (Minecraft.isHudEnabled()
            && var1 != this.dispatcher.cameraEntity
            && !var1.isInvisibleTo(Minecraft.getMinecraft().playerEntity)
            && (var1.method_5394() || var1.method_5392() && var1 == this.dispatcher.field_5949)) {
            float var8 = 1.6F;
            float var9 = 0.016666668F * var8;
            double var10 = var1.squaredDistanceTo(this.dispatcher.cameraEntity);
            float var12 = var1.isSneaking() ? 32.0F : 64.0F;
            if (var10 < var12 * var12) {
                String var13 = var1.getLocalizationKey();
                if (var1.isSneaking()) {
                    TextRenderer var14 = this.getFontRenderer();
                    GL11.glPushMatrix();
                    GL11.glTranslatef((float)var2 + 0.0F, (float)var4 + var1.height + 0.5F, (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
                    GL11.glScalef(-var9, -var9, var9);
                    GL11.glDisable(2896);
                    GL11.glTranslatef(0.0F, 0.25F / var9, 0.0F);
                    GL11.glDepthMask(false);
                    GL11.glEnable(3042);
                    GL11.glBlendFunc(770, 771);
                    Tessellator var15 = Tessellator.INSTANCE;
                    GL11.glDisable(3553);
                    var15.begin();
                    int var16 = var14.getStringWidth(var13) / 2;
                    var15.color(0.0F, 0.0F, 0.0F, 0.25F);
                    var15.vertex(-var16 - 1, -1.0, 0.0);
                    var15.vertex(-var16 - 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, -1.0, 0.0);
                    var15.end();
                    GL11.glEnable(3553);
                    GL11.glDepthMask(true);
                    var14.draw(var13, -var14.getStringWidth(var13) / 2, 0, 553648127);
                    GL11.glEnable(2896);
                    GL11.glDisable(3042);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glPopMatrix();
                } else {
                    this.method_5183(var1, var2, var4, var6, var13, var9, var10);
                }
            }
        }
    }

    protected void method_5183(MobEntity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        if (var1.method_2641()) {
            this.method_1565(var1, var8, var2, var4 - 1.5, var6, 64);
        } else {
            this.method_1565(var1, var8, var2, var4, var6, 64);
        }
    }

    protected void method_1565(MobEntity var1, String var2, double var3, double var5, double var7, int var9) {
        double var10 = var1.squaredDistanceTo(this.dispatcher.cameraEntity);
        if (!(var10 > var9 * var9)) {
            TextRenderer var12 = this.getFontRenderer();
            float var13 = 1.6F;
            float var14 = 0.016666668F * var13;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)var3 + 0.0F, (float)var5 + var1.height + 0.5F, (float)var7);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(-var14, -var14, var14);
            GL11.glDisable(2896);
            GL11.glDepthMask(false);
            GL11.glDisable(2929);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            Tessellator var15 = Tessellator.INSTANCE;
            byte var16 = 0;
            if (var2.equals("deadmau5")) {
                var16 = -10;
            }

            GL11.glDisable(3553);
            var15.begin();
            int var17 = var12.getStringWidth(var2) / 2;
            var15.color(0.0F, 0.0F, 0.0F, 0.25F);
            var15.vertex(-var17 - 1, -1 + var16, 0.0);
            var15.vertex(-var17 - 1, 8 + var16, 0.0);
            var15.vertex(var17 + 1, 8 + var16, 0.0);
            var15.vertex(var17 + 1, -1 + var16, 0.0);
            var15.end();
            GL11.glEnable(3553);
            var12.draw(var2, -var12.getStringWidth(var2) / 2, var16, 553648127);
            GL11.glEnable(2929);
            GL11.glDepthMask(true);
            var12.draw(var2, -var12.getStringWidth(var2) / 2, var16, -1);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        }
    }
}

