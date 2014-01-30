package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.model.Box;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class LivingEntityRenderer extends EntityRenderer {
    private static final Logger LOGGER = LogManager.getLogger();
    protected Model model;
    protected ArmorLayer armorLayer = new ArmorLayer(this);
    private final ItemInHandLayer heldItemLayer = new ItemInHandLayer(this);

    public LivingEntityRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1);
        this.model = var2;
        this.shadowSize = var3;
    }

    public Model getModel() {
        return this.model;
    }

    protected float getRotatedAngle(float var1, float var2, float var3) {
        float var4 = var2 - var1;

        while (var4 < -180.0F) {
            var4 += 360.0F;
        }

        while (var4 >= 180.0F) {
            var4 -= 360.0F;
        }

        return var1 + var3 * var4;
    }

    public void glTranslate() {
    }

    public void render(LivingEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GL11.glPushMatrix();
        GL11.glDisable(2884);
        this.model.attackAnimationProgress = this.getAttackAnimationProgress(var1, var9);
        this.model.riding = var1.isRiding();
        this.model.isBaby = var1.isBaby();

        try {
            float var10 = this.getRotatedAngle(var1.lastBodyYaw, var1.bodyYaw, var9);
            float var11 = this.getRotatedAngle(var1.lastHeadYaw, var1.headYaw, var9);
            float var12 = var11 - var10;
            if (var1.isRiding() && var1.vehicle instanceof LivingEntity) {
                LivingEntity var13 = (LivingEntity)var1.vehicle;
                var10 = this.getRotatedAngle(var13.lastBodyYaw, var13.bodyYaw, var9);
                var12 = var11 - var10;
                float var14 = MathHelper.wrapDegrees(var12);
                if (var14 < -85.0F) {
                    var14 = -85.0F;
                }

                if (var14 >= 85.0F) {
                    var14 = 85.0F;
                }

                var10 = var11 - var14;
                if (var14 * var14 > 2500.0F) {
                    var10 += var14 * 0.2F;
                }
            }

            float var20 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var9;
            this.applyTranslation(var1, var2, var4, var6);
            float var21 = this.getBob(var1, var9);
            this.applyRotation(var1, var21, var10, var9);
            GL11.glEnable(32826);
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            this.applyScale(var1, var9);
            float var15 = 0.0625F;
            GL11.glTranslatef(0.0F, -1.5078125F, 0.0F);
            float var16 = var1.lastWalkAnimationSpeed + (var1.walkAnimationSpeed - var1.lastWalkAnimationSpeed) * var9;
            float var17 = var1.walkAnimationProgress - var1.walkAnimationSpeed * (1.0F - var9);
            if (var1.isBaby()) {
                var17 *= 3.0F;
            }

            if (var16 > 1.0F) {
                var16 = 1.0F;
            }

            GL11.glEnable(3008);
            this.model.prepare(var1, var17, var16, var9);
            this.model.setupAnimation(var17, var16, var21, var12, var20, 0.0625F, var1);
            this.renderModel(var1, var17, var16, var21, var12, var20, 0.0625F);
            this.armorLayer.clearColor();
            this.armorLayer.render(var1, var17, var16, var9, var21, var12, var20, 0.0625F);
            GL11.glDepthMask(true);
            this.renderLayers(var1, var17, var16, var9, var21, var12, var20, 0.0625F);
            this.m_72924535(var1, var17, var16, var9, var21, var20, var12, 0.0625F);
            GL11.glDisable(32826);
        } catch (Exception var18) {
            LOGGER.error("Couldn't render entity", var18);
        }

        GLX.activeTexture(GLX.GL_TEXTURE1);
        GL11.glEnable(3553);
        GLX.activeTexture(GLX.GL_TEXTURE0);
        GL11.glEnable(2884);
        GL11.glPopMatrix();
        this.renderNameTag(var1, var2, var4, var6);
    }

    protected void renderModel(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (var1 instanceof PlayerEntity && ((PlayerEntity)var1).isSpectator()) {
            boolean var11 = true;
        } else {
            boolean var10000 = false;
        }

        boolean var9 = !var1.isInvisible();
        boolean var10 = !var9 && !var1.isInvisibleTo(Minecraft.getInstance().player);
        if (var9 || var10) {
            this.bindTexture(var1);
            if (var10) {
                GL11.glPushMatrix();
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.15F);
                GL11.glDepthMask(false);
                GL11.glEnable(3042);
                GL11.glBlendFunc(770, 771);
                GL11.glAlphaFunc(516, 0.003921569F);
            }

            this.model.render(var1, var2, var3, var4, var5, var6, var7);
            if (var10) {
                GL11.glDisable(3042);
                GL11.glAlphaFunc(516, 0.1F);
                GL11.glPopMatrix();
                GL11.glDepthMask(true);
            }
        }
    }

    protected void m_72924535(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        float var9 = var1.getBrightness(var4);
        int var10 = this.getOverlayColor(var1, var9, var4);
        boolean var11 = (var10 >> 24 & 0xFF) > 0;
        boolean var12 = var1.damagedTimer > 0 || var1.deathTicks > 0;
        if (var11 || var12) {
            if (var12) {
                this.m_00571903(var1, var2, var3, var4, var5, var7, var6, 0.4F, var8, var9, 0.0F, 0.0F);
            }

            if (var11) {
                float var13 = (var10 >> 24 & 0xFF) / 255.0F;
                float var14 = (var10 >> 16 & 0xFF) / 255.0F;
                float var15 = (var10 >> 8 & 0xFF) / 255.0F;
                float var16 = (var10 & 0xFF) / 255.0F;
                this.m_00571903(var1, var2, var3, var4, var5, var7, var6, var13, var8, var14, var15, var16);
            }
        }
    }

    protected void m_00571903(
        LivingEntity var1,
        float var2,
        float var3,
        float var4,
        float var5,
        float var6,
        float var7,
        float var8,
        float var9,
        float var10,
        float var11,
        float var12
    ) {
        GL11.glColor4f(var10, var11, var12, var8);
        this.bindTexture(var1);
        m_57727841();
        this.model.render(var1, var2, var3, var5, var6, var7, var9);
        m_62732139();
        this.armorLayer.setColor(var10, var11, var12, var8);
        this.armorLayer.render(var1, var2, var3, var4, var5, var6, var7, var9);
    }

    public static void m_57727841() {
        GLX.activeTexture(GLX.GL_TEXTURE1);
        GL11.glDisable(3553);
        GLX.activeTexture(GLX.GL_TEXTURE0);
        GL11.glEnable(3042);
        GL11.glDisable(3553);
        GL11.glDisable(3008);
        GL11.glBlendFunc(770, 771);
        GL11.glDepthFunc(514);
    }

    public static void m_62732139() {
        GL11.glDisable(3042);
        GL11.glDepthFunc(515);
        GL11.glEnable(3008);
        GL11.glEnable(3553);
        GL11.glDisable(32826);
        GLX.activeTexture(GLX.GL_TEXTURE1);
        GL11.glEnable(3553);
        GLX.activeTexture(GLX.GL_TEXTURE0);
    }

    protected void applyTranslation(LivingEntity var1, double var2, double var4, double var6) {
        GL11.glTranslatef((float)var2, (float)var4, (float)var6);
    }

    protected void applyRotation(LivingEntity var1, float var2, float var3, float var4) {
        GL11.glRotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
        if (var1.deathTicks > 0) {
            float var5 = (var1.deathTicks + var4 - 1.0F) / 20.0F * 1.6F;
            var5 = MathHelper.sqrt(var5);
            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            GL11.glRotatef(var5 * this.getDeathYaw(var1), 0.0F, 0.0F, 1.0F);
        } else {
            String var7 = Formatting.strip(var1.getName());
            if (var7 != null
                && (var7.equals("Dinnerbone") || var7.equals("Grumm"))
                && (!(var1 instanceof PlayerEntity) || ((PlayerEntity)var1).isModelPartVisible(PlayerModelPart.CAPE))) {
                GL11.glTranslatef(0.0F, var1.height + 0.1F, 0.0F);
                GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
            }
        }
    }

    protected float getAttackAnimationProgress(LivingEntity var1, float var2) {
        return var1.getAttackAnimationProgress(var2);
    }

    protected float getBob(LivingEntity var1, float var2) {
        return var1.ticks + var2;
    }

    protected void renderLayers(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        this.heldItemLayer.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    protected void renderStuckArrows(LivingEntity var1, float var2) {
        int var3 = var1.getStuckArrows();
        if (var3 > 0) {
            ArrowEntity var4 = new ArrowEntity(var1.world, var1.x, var1.y, var1.z);
            Random var5 = new Random(var1.getNetworkId());
            Lighting.turnOff();

            for (int var6 = 0; var6 < var3; var6++) {
                GL11.glPushMatrix();
                ModelPart var7 = this.model.pickPart(var5);
                Box var8 = (Box)var7.boxes.get(var5.nextInt(var7.boxes.size()));
                var7.transform(0.0625F);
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
                var4.lastYaw = var4.yaw = (float)(Math.atan2(var9, var11) * 180.0 / (float) Math.PI);
                var4.lastPitch = var4.pitch = (float)(Math.atan2(var10, var15) * 180.0 / (float) Math.PI);
                double var16 = 0.0;
                double var18 = 0.0;
                double var20 = 0.0;
                float var22 = 0.0F;
                this.dispatcher.render(var4, var16, var18, var20, var22, var2);
                GL11.glPopMatrix();
            }

            Lighting.turnOn();
        }
    }

    protected float getDeathYaw(LivingEntity var1) {
        return 90.0F;
    }

    protected int getOverlayColor(LivingEntity var1, float var2, float var3) {
        return 0;
    }

    protected void applyScale(LivingEntity var1, float var2) {
    }

    protected void renderNameTag(LivingEntity var1, double var2, double var4, double var6) {
        if (this.shouldRenderNameTag(var1)) {
            double var8 = var1.squaredDistanceTo(this.dispatcher.camera);
            float var10 = var1.isSneaking() ? 32.0F : 64.0F;
            if (!(var8 >= var10 * var10)) {
                String var11 = var1.getDisplayName().getFormattedString();
                float var12 = 0.02666667F;
                GL11.glAlphaFunc(516, 0.1F);
                if (var1.isSneaking()) {
                    TextRenderer var13 = this.getTextRenderer();
                    GL11.glPushMatrix();
                    GL11.glTranslatef((float)var2, (float)var4 + var1.height + 0.5F, (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
                    GL11.glRotatef(this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
                    GL11.glScalef(-0.02666667F, -0.02666667F, 0.02666667F);
                    GL11.glTranslatef(0.0F, 9.374999F, 0.0F);
                    GL11.glDisable(2896);
                    GL11.glDepthMask(false);
                    GL11.glEnable(3042);
                    GL11.glDisable(3553);
                    GLX.blendFuncSeparate(770, 771, 1, 0);
                    Tesselator var14 = Tesselator.INSTANCE;
                    var14.begin();
                    int var15 = var13.getWidth(var11) / 2;
                    var14.color(0.0F, 0.0F, 0.0F, 0.25F);
                    var14.vertex(-var15 - 1, -1.0, 0.0);
                    var14.vertex(-var15 - 1, 8.0, 0.0);
                    var14.vertex(var15 + 1, 8.0, 0.0);
                    var14.vertex(var15 + 1, -1.0, 0.0);
                    var14.end();
                    GL11.glEnable(3553);
                    GL11.glDepthMask(true);
                    var13.draw(var11, -var13.getWidth(var11) / 2, 0, 553648127);
                    GL11.glEnable(2896);
                    GL11.glDisable(3042);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GL11.glPopMatrix();
                } else {
                    this.renderNameTag(var1, var2, var4, var6, var11, 0.02666667F, var8);
                }
            }
        }
    }

    protected boolean shouldRenderNameTag(LivingEntity var1) {
        return Minecraft.isDisplayGui() && var1 != this.dispatcher.camera && !var1.isInvisibleTo(Minecraft.getInstance().player) && var1.rider == null;
    }

    protected void renderNameTag(LivingEntity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
        if (var1.isSleeping()) {
            this.renderNameTag(var1, var8, var2, var4 - 1.5, var6, 64);
        } else {
            this.renderNameTag(var1, var8, var2, var4, var6, 64);
        }
    }
}

