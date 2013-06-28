package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GLX;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.ModelBox;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class LivingEntityRenderer extends EntityRenderer {
    private static final Identifier field_6502 = new Identifier("textures/misc/enchanted_item_glint.png");
    protected EntityModel model;
    protected EntityModel field_6504;

    public LivingEntityRenderer(EntityModel var1, float var2) {
        this.model = var1;
        this.shadowSize = var2;
    }

    public void method_5770(EntityModel var1) {
        this.field_6504 = var1;
    }

    private float method_5769(float var1, float var2, float var3) {
        float var4 = var2 - var1;

        while (var4 < -180.0F) {
            var4 += 360.0F;
        }

        while (var4 >= 180.0F) {
            var4 -= 360.0F;
        }

        return var1 + var3 * var4;
    }

    public void render(LivingEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glDisable(2884);
        this.model.handSwingProgress = this.method_5787(var1, var9);
        if (this.field_6504 != null) {
            this.field_6504.handSwingProgress = this.model.handSwingProgress;
        }

        this.model.riding = var1.hasVehicle();
        if (this.field_6504 != null) {
            this.field_6504.riding = this.model.riding;
        }

        this.model.child = var1.isBaby();
        if (this.field_6504 != null) {
            this.field_6504.child = this.model.child;
        }

        try {
            float var10 = this.method_5769(var1.prevBodyYaw, var1.bodyYaw, var9);
            float var11 = this.method_5769(var1.prevHeadYaw, var1.headYaw, var9);
            if (var1.hasVehicle() && var1.vehicle instanceof LivingEntity) {
                LivingEntity var12 = (LivingEntity)var1.vehicle;
                var10 = this.method_5769(var12.prevBodyYaw, var12.bodyYaw, var9);
                float var13 = MathHelper.wrapDegrees(var11 - var10);
                if (var13 < -85.0F) {
                    var13 = -85.0F;
                }

                if (var13 >= 85.0F) {
                    var13 = 85.0F;
                }

                var10 = var11 - var13;
                if (var13 * var13 > 2500.0F) {
                    var10 += var13 * 0.2F;
                }
            }

            float var27 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var9;
            this.method_5772(var1, var2, var4, var6);
            float var28 = this.method_5783(var1, var9);
            this.method_5777(var1, var28, var10, var9);
            float var14 = 0.0625F;
            GL11.glEnable(32826);
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            this.scale(var1, var9);
            GL11.glTranslatef(0.0F, -24.0F * var14 - 0.0078125F, 0.0F);
            float var15 = var1.field_6748 + (var1.field_6749 - var1.field_6748) * var9;
            float var16 = var1.field_6750 - var1.field_6749 * (1.0F - var9);
            if (var1.isBaby()) {
                var16 *= 3.0F;
            }

            if (var15 > 1.0F) {
                var15 = 1.0F;
            }

            GL11.glEnable(3008);
            this.model.animateModel(var1, var16, var15, var9);
            this.renderModel(var1, var16, var15, var28, var11 - var10, var27, var14);

            for (int var17 = 0; var17 < 4; var17++) {
                int var18 = this.method_5779(var1, var17, var9);
                if (var18 > 0) {
                    this.field_6504.animateModel(var1, var16, var15, var9);
                    this.field_6504.render(var1, var16, var15, var28, var11 - var10, var27, var14);
                    if ((var18 & 240) == 16) {
                        this.method_5786(var1, var17, var9);
                        this.field_6504.render(var1, var16, var15, var28, var11 - var10, var27, var14);
                    }

                    if ((var18 & 15) == 15) {
                        float var19 = var1.ticksAlive + var9;
                        this.bindTexture(field_6502);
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
                            this.field_6504.render(var1, var16, var15, var28, var11 - var10, var27, var14);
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
            this.method_5785(var1, var9);
            float var29 = var1.getBrightnessAtEyes(var9);
            int var30 = this.method_5776(var1, var29, var9);
            GLX.gl13ActiveTexture(GLX.lightmapTextureUnit);
            GL11.glDisable(3553);
            GLX.gl13ActiveTexture(GLX.textureUnit);
            if ((var30 >> 24 & 0xFF) > 0 || var1.hurtTime > 0 || var1.deathTime > 0) {
                GL11.glDisable(3553);
                GL11.glDisable(3008);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glDepthFunc(514);
                if (var1.hurtTime > 0 || var1.deathTime > 0) {
                    GL11.glColor4f(var29, 0.0F, 0.0F, 0.4F);
                    this.model.render(var1, var16, var15, var28, var11 - var10, var27, var14);

                    for (int var31 = 0; var31 < 4; var31++) {
                        if (this.method_5784(var1, var31, var9) >= 0) {
                            GL11.glColor4f(var29, 0.0F, 0.0F, 0.4F);
                            this.field_6504.render(var1, var16, var15, var28, var11 - var10, var27, var14);
                        }
                    }
                }

                if ((var30 >> 24 & 0xFF) > 0) {
                    float var32 = (var30 >> 16 & 0xFF) / 255.0F;
                    float var33 = (var30 >> 8 & 0xFF) / 255.0F;
                    float var34 = (var30 & 0xFF) / 255.0F;
                    float var35 = (var30 >> 24 & 0xFF) / 255.0F;
                    GL11.glColor4f(var32, var33, var34, var35);
                    this.model.render(var1, var16, var15, var28, var11 - var10, var27, var14);

                    for (int var36 = 0; var36 < 4; var36++) {
                        if (this.method_5784(var1, var36, var9) >= 0) {
                            GL11.glColor4f(var32, var33, var34, var35);
                            this.field_6504.render(var1, var16, var15, var28, var11 - var10, var27, var14);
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
        this.method_5782(var1, var2, var4, var6);
    }

    protected void renderModel(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.method_5746(var1);
        if (!var1.isInvisible()) {
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
        } else if (!var1.isInvisibleTo(MinecraftClient.getInstance().field_3805)) {
            GL11.glPushMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.15F);
            GL11.glDepthMask(false);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 771);
            GL11.glAlphaFunc(516, 0.003921569F);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
            GL11.glDisable(3042);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glPopMatrix();
            GL11.glDepthMask(true);
        } else {
            this.model.setAngles(var2, var3, var4, var5, var6, var7, var1);
        }
    }

    protected void method_5772(LivingEntity var1, double var2, double var4, double var6) {
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
    }

    protected void method_5777(LivingEntity var1, float var2, float var3, float var4) {
        GL11.glRotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
        if (var1.deathTime > 0) {
            float var5 = (var1.deathTime + var4 - 1.0F) / 20.0F * 1.6F;
            var5 = MathHelper.sqrt(var5);
            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            GL11.glRotatef(var5 * this.method_5771(var1), 0.0F, 0.0F, 1.0F);
        } else if ((var1.getTranslationKey().equals("Dinnerbone") || var1.getTranslationKey().equals("Grumm"))
            && (!(var1 instanceof PlayerEntity) || !((PlayerEntity)var1).method_4577())) {
            GL11.glTranslatef(0.0F, var1.height + 0.1F, 0.0F);
            GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
        }
    }

    protected float method_5787(LivingEntity var1, float var2) {
        return var1.getHandSwingProgress(var2);
    }

    protected float method_5783(LivingEntity var1, float var2) {
        return var1.ticksAlive + var2;
    }

    protected void method_5785(LivingEntity var1, float var2) {
    }

    protected void method_5788(LivingEntity var1, float var2) {
        int var3 = var1.getStuckArrows();
        if (var3 > 0) {
            AbstractArrowEntity var4 = new AbstractArrowEntity(var1.world, var1.x, var1.y, var1.z);
            Random var5 = new Random(var1.id);
            DiffuseLighting.disable();

            for (int var6 = 0; var6 < var3; var6++) {
                GL11.glPushMatrix();
                ModelPart var7 = this.model.method_4273(var5);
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

    protected int method_5784(LivingEntity var1, int var2, float var3) {
        return this.method_5779(var1, var2, var3);
    }

    protected int method_5779(LivingEntity var1, int var2, float var3) {
        return -1;
    }

    protected void method_5786(LivingEntity var1, int var2, float var3) {
    }

    protected float method_5771(LivingEntity var1) {
        return 90.0F;
    }

    protected int method_5776(LivingEntity var1, float var2, float var3) {
        return 0;
    }

    protected void scale(LivingEntity var1, float var2) {
    }

    protected void method_5782(LivingEntity var1, double var2, double var4, double var6) {
        if (this.method_5781(var1)) {
            float var8 = 1.6F;
            float var9 = 0.016666668F * var8;
            double var10 = var1.squaredDistanceTo(this.dispatcher.field_6482);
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
                    this.method_5774(var1, var2, var4, var6, var13, var9, var10);
                }
            }
        }
    }

    protected boolean method_5781(LivingEntity var1) {
        return MinecraftClient.isHudEnabled()
            && var1 != this.dispatcher.field_6482
            && !var1.isInvisibleTo(MinecraftClient.getInstance().field_3805)
            && var1.rider == null;
    }

    protected void method_5774(LivingEntity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        if (var1.isSleeping()) {
            this.method_5780(var1, var8, var2, var4 - 1.5, var6, 64);
        } else {
            this.method_5780(var1, var8, var2, var4, var6, 64);
        }
    }

    protected void method_5780(LivingEntity var1, String var2, double var3, double var5, double var7, int var9) {
        double var10 = var1.squaredDistanceTo(this.dispatcher.field_6482);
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

