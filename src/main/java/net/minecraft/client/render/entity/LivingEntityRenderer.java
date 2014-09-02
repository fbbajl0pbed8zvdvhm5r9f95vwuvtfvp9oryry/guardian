package net.minecraft.client.render.entity;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2290;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class LivingEntityRenderer extends EntityRenderer {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final NativeImageBackedTexture TEX = new NativeImageBackedTexture(16, 16);
    protected EntityModel model;
    protected FloatBuffer buffer = GlAllocationUtils.allocateFloatBuffer(4);
    protected List features = Lists.newArrayList();
    protected boolean field_11124 = false;

    public LivingEntityRenderer(EntityRenderDispatcher var1, EntityModel var2, float var3) {
        super(var1);
        this.model = var2;
        this.shadowSize = var3;
    }

    protected boolean addFeature(FeatureRenderer var1) {
        return this.features.add(var1);
    }

    protected boolean removeFeature(FeatureRenderer var1) {
        return this.features.remove(var1);
    }

    public EntityModel getModel() {
        return this.model;
    }

    protected float method_5769(float var1, float var2, float var3) {
        float var4 = var2 - var1;

        while (var4 < -180.0F) {
            var4 += 360.0F;
        }

        while (var4 >= 180.0F) {
            var4 -= 360.0F;
        }

        return var1 + var3 * var4;
    }

    public void translate() {
    }

    public void render(LivingEntity var1, double var2, double var4, double var6, float var8, float var9) {
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        this.model.handSwingProgress = this.method_5787(var1, var9);
        this.model.riding = var1.hasVehicle();
        this.model.child = var1.isBaby();

        try {
            float var10 = this.method_5769(var1.prevBodyYaw, var1.bodyYaw, var9);
            float var11 = this.method_5769(var1.prevHeadYaw, var1.headYaw, var9);
            float var12 = var11 - var10;
            if (var1.hasVehicle() && var1.vehicle instanceof LivingEntity) {
                LivingEntity var13 = (LivingEntity)var1.vehicle;
                var10 = this.method_5769(var13.prevBodyYaw, var13.bodyYaw, var9);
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

            float var21 = var1.prevPitch + (var1.pitch - var1.prevPitch) * var9;
            this.method_5772(var1, var2, var4, var6);
            float var22 = this.method_5783(var1, var9);
            this.method_5777(var1, var22, var10, var9);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scale(-1.0F, -1.0F, 1.0F);
            this.scale(var1, var9);
            float var15 = 0.0625F;
            GlStateManager.translate(0.0F, -1.5078125F, 0.0F);
            float var16 = var1.field_6748 + (var1.field_6749 - var1.field_6748) * var9;
            float var17 = var1.field_6750 - var1.field_6749 * (1.0F - var9);
            if (var1.isBaby()) {
                var17 *= 3.0F;
            }

            if (var16 > 1.0F) {
                var16 = 1.0F;
            }

            GlStateManager.enableAlphaTest();
            this.model.animateModel(var1, var17, var16, var9);
            this.model.setAngles(var17, var16, var22, var12, var21, 0.0625F, var1);
            if (this.field_11124) {
                boolean var23 = this.method_10257(var1);
                this.renderModel(var1, var17, var16, var22, var12, var21, 0.0625F);
                if (var23) {
                    this.method_10259();
                }
            } else {
                boolean var18 = this.method_10258(var1, var9);
                this.renderModel(var1, var17, var16, var22, var12, var21, 0.0625F);
                if (var18) {
                    this.method_10260();
                }

                GlStateManager.depthMask(true);
                if (!(var1 instanceof PlayerEntity) || !((PlayerEntity)var1).isSpectator()) {
                    this.renderFeatures(var1, var17, var16, var9, var22, var12, var21, 0.0625F);
                }
            }

            GlStateManager.disableRescaleNormal();
        } catch (Exception var19) {
            LOGGER.error("Couldn't render entity", var19);
        }

        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
        if (!this.field_11124) {
            super.render(var1, var2, var4, var6, var8, var9);
        }
    }

    protected boolean method_10257(LivingEntity var1) {
        int var2 = 16777215;
        if (var1 instanceof PlayerEntity) {
            Team var3 = (Team)var1.getScoreboardTeam();
            if (var3 != null) {
                String var4 = TextRenderer.getFormattingOnly(var3.getPrefix());
                if (var4.length() >= 2) {
                    var2 = this.getFontRenderer().getColor(var4.charAt(1));
                }
            }
        }

        float var6 = (var2 >> 16 & 0xFF) / 255.0F;
        float var7 = (var2 >> 8 & 0xFF) / 255.0F;
        float var5 = (var2 & 0xFF) / 255.0F;
        GlStateManager.disableLighting();
        GlStateManager.activeTexture(GLX.textureUnit);
        GlStateManager.color(var6, var7, var5, 1.0F);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);
        return true;
    }

    protected void method_10259() {
        GlStateManager.enableLighting();
        GlStateManager.activeTexture(GLX.textureUnit);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.textureUnit);
    }

    protected void renderModel(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        boolean var8 = !var1.isInvisible();
        boolean var9 = !var8 && !var1.isInvisibleTo(MinecraftClient.getInstance().player);
        if (var8 || var9) {
            if (!this.bindTexture(var1)) {
                return;
            }

            if (var9) {
                GlStateManager.pushMatrix();
                GlStateManager.color(1.0F, 1.0F, 1.0F, 0.15F);
                GlStateManager.depthMask(false);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.alphaFunc(516, 0.003921569F);
            }

            this.model.render(var1, var2, var3, var4, var5, var6, var7);
            if (var9) {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.popMatrix();
                GlStateManager.depthMask(true);
            }
        }
    }

    protected boolean method_10258(LivingEntity var1, float var2) {
        return this.method_10252(var1, var2, true);
    }

    protected boolean method_10252(LivingEntity var1, float var2, boolean var3) {
        float var4 = var1.getBrightnessAtEyes(var2);
        int var5 = this.method_5776(var1, var4, var2);
        boolean var6 = (var5 >> 24 & 0xFF) > 0;
        boolean var7 = var1.hurtTime > 0 || var1.deathTime > 0;
        if (!var6 && !var7) {
            return false;
        }

        if (!var6 && !var3) {
            return false;
        }

        GlStateManager.activeTexture(GLX.textureUnit);
        GlStateManager.enableTexture();
        GL11.glTexEnvi(8960, 8704, GLX.combine);
        GL11.glTexEnvi(8960, GLX.combineRgb, 8448);
        GL11.glTexEnvi(8960, GLX.source0Rgb, GLX.textureUnit);
        GL11.glTexEnvi(8960, GLX.source1Rgb, GLX.primary);
        GL11.glTexEnvi(8960, GLX.operand0Rgb, 768);
        GL11.glTexEnvi(8960, GLX.operand1Rgb, 768);
        GL11.glTexEnvi(8960, GLX.combineAlpha, 7681);
        GL11.glTexEnvi(8960, GLX.source0Alpha, GLX.textureUnit);
        GL11.glTexEnvi(8960, GLX.operand0Alpha, 770);
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GlStateManager.enableTexture();
        GL11.glTexEnvi(8960, 8704, GLX.combine);
        GL11.glTexEnvi(8960, GLX.combineRgb, GLX.interpolate);
        GL11.glTexEnvi(8960, GLX.source0Rgb, GLX.constant);
        GL11.glTexEnvi(8960, GLX.source1Rgb, GLX.previous);
        GL11.glTexEnvi(8960, GLX.source2Rgb, GLX.constant);
        GL11.glTexEnvi(8960, GLX.operand0Rgb, 768);
        GL11.glTexEnvi(8960, GLX.operand1Rgb, 768);
        GL11.glTexEnvi(8960, GLX.operand2Rgb, 770);
        GL11.glTexEnvi(8960, GLX.combineAlpha, 7681);
        GL11.glTexEnvi(8960, GLX.source0Alpha, GLX.previous);
        GL11.glTexEnvi(8960, GLX.operand0Alpha, 770);
        ((Buffer)this.buffer).position(0);
        if (var7) {
            this.buffer.put(1.0F);
            this.buffer.put(0.0F);
            this.buffer.put(0.0F);
            this.buffer.put(0.3F);
        } else {
            float var8 = (var5 >> 24 & 0xFF) / 255.0F;
            float var9 = (var5 >> 16 & 0xFF) / 255.0F;
            float var10 = (var5 >> 8 & 0xFF) / 255.0F;
            float var11 = (var5 & 0xFF) / 255.0F;
            this.buffer.put(var9);
            this.buffer.put(var10);
            this.buffer.put(var11);
            this.buffer.put(1.0F - var8);
        }

        ((Buffer)this.buffer).flip();
        GL11.glTexEnv(8960, 8705, this.buffer);
        GlStateManager.activeTexture(GLX.texture);
        GlStateManager.enableTexture();
        GlStateManager.bindTexture(TEX.getGlId());
        GL11.glTexEnvi(8960, 8704, GLX.combine);
        GL11.glTexEnvi(8960, GLX.combineRgb, 8448);
        GL11.glTexEnvi(8960, GLX.source0Rgb, GLX.previous);
        GL11.glTexEnvi(8960, GLX.source1Rgb, GLX.lightmapTextureUnit);
        GL11.glTexEnvi(8960, GLX.operand0Rgb, 768);
        GL11.glTexEnvi(8960, GLX.operand1Rgb, 768);
        GL11.glTexEnvi(8960, GLX.combineAlpha, 7681);
        GL11.glTexEnvi(8960, GLX.source0Alpha, GLX.previous);
        GL11.glTexEnvi(8960, GLX.operand0Alpha, 770);
        GlStateManager.activeTexture(GLX.textureUnit);
        return true;
    }

    protected void method_10260() {
        GlStateManager.activeTexture(GLX.textureUnit);
        GlStateManager.enableTexture();
        GL11.glTexEnvi(8960, 8704, GLX.combine);
        GL11.glTexEnvi(8960, GLX.combineRgb, 8448);
        GL11.glTexEnvi(8960, GLX.source0Rgb, GLX.textureUnit);
        GL11.glTexEnvi(8960, GLX.source1Rgb, GLX.primary);
        GL11.glTexEnvi(8960, GLX.operand0Rgb, 768);
        GL11.glTexEnvi(8960, GLX.operand1Rgb, 768);
        GL11.glTexEnvi(8960, GLX.combineAlpha, 8448);
        GL11.glTexEnvi(8960, GLX.source0Alpha, GLX.textureUnit);
        GL11.glTexEnvi(8960, GLX.source1Alpha, GLX.primary);
        GL11.glTexEnvi(8960, GLX.operand0Alpha, 770);
        GL11.glTexEnvi(8960, GLX.operand1Alpha, 770);
        GlStateManager.activeTexture(GLX.lightmapTextureUnit);
        GL11.glTexEnvi(8960, 8704, GLX.combine);
        GL11.glTexEnvi(8960, GLX.combineRgb, 8448);
        GL11.glTexEnvi(8960, GLX.operand0Rgb, 768);
        GL11.glTexEnvi(8960, GLX.operand1Rgb, 768);
        GL11.glTexEnvi(8960, GLX.source0Rgb, 5890);
        GL11.glTexEnvi(8960, GLX.source1Rgb, GLX.previous);
        GL11.glTexEnvi(8960, GLX.combineAlpha, 8448);
        GL11.glTexEnvi(8960, GLX.operand0Alpha, 770);
        GL11.glTexEnvi(8960, GLX.source0Alpha, 5890);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.activeTexture(GLX.texture);
        GlStateManager.disableTexture();
        GlStateManager.bindTexture(0);
        GL11.glTexEnvi(8960, 8704, GLX.combine);
        GL11.glTexEnvi(8960, GLX.combineRgb, 8448);
        GL11.glTexEnvi(8960, GLX.operand0Rgb, 768);
        GL11.glTexEnvi(8960, GLX.operand1Rgb, 768);
        GL11.glTexEnvi(8960, GLX.source0Rgb, 5890);
        GL11.glTexEnvi(8960, GLX.source1Rgb, GLX.previous);
        GL11.glTexEnvi(8960, GLX.combineAlpha, 8448);
        GL11.glTexEnvi(8960, GLX.operand0Alpha, 770);
        GL11.glTexEnvi(8960, GLX.source0Alpha, 5890);
        GlStateManager.activeTexture(GLX.textureUnit);
    }

    protected void method_5772(LivingEntity var1, double var2, double var4, double var6) {
        GlStateManager.translate((float)var2, (float)var4, (float)var6);
    }

    protected void method_5777(LivingEntity var1, float var2, float var3, float var4) {
        GlStateManager.rotate(180.0F - var3, 0.0F, 1.0F, 0.0F);
        if (var1.deathTime > 0) {
            float var5 = (var1.deathTime + var4 - 1.0F) / 20.0F * 1.6F;
            var5 = MathHelper.sqrt(var5);
            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            GlStateManager.rotate(var5 * this.method_5771(var1), 0.0F, 0.0F, 1.0F);
        } else {
            String var7 = Formatting.strip(var1.getTranslationKey());
            if (var7 != null
                && (var7.equals("Dinnerbone") || var7.equals("Grumm"))
                && (!(var1 instanceof PlayerEntity) || ((PlayerEntity)var1).isPartVisible(PlayerModelPart.CAPE))) {
                GlStateManager.translate(0.0F, var1.height + 0.1F, 0.0F);
                GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
            }
        }
    }

    protected float method_5787(LivingEntity var1, float var2) {
        return var1.getHandSwingProgress(var2);
    }

    protected float method_5783(LivingEntity var1, float var2) {
        return var1.ticksAlive + var2;
    }

    protected void renderFeatures(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        for (FeatureRenderer var10 : this.features) {
            boolean var11 = this.method_10252(var1, var4, var10.combineTextures());
            var10.render(var1, var2, var3, var4, var5, var6, var7, var8);
            if (var11) {
                this.method_10260();
            }
        }
    }

    protected float method_5771(LivingEntity var1) {
        return 90.0F;
    }

    protected int method_5776(LivingEntity var1, float var2, float var3) {
        return 0;
    }

    protected void scale(LivingEntity var1, float var2) {
    }

    public void method_10256(LivingEntity var1, double var2, double var4, double var6) {
        if (this.hasLabel(var1)) {
            double var8 = var1.squaredDistanceTo(this.dispatcher.field_11098);
            float var10 = var1.isSneaking() ? 32.0F : 64.0F;
            if (!(var8 >= var10 * var10)) {
                String var11 = var1.getName().asFormattedString();
                float var12 = 0.02666667F;
                GlStateManager.alphaFunc(516, 0.1F);
                if (var1.isSneaking()) {
                    TextRenderer var13 = this.getFontRenderer();
                    GlStateManager.pushMatrix();
                    GlStateManager.translate((float)var2, (float)var4 + var1.height + 0.5F - (var1.isBaby() ? var1.height / 2.0F : 0.0F), (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GlStateManager.rotate(-this.dispatcher.yaw, 0.0F, 1.0F, 0.0F);
                    GlStateManager.rotate(this.dispatcher.pitch, 1.0F, 0.0F, 0.0F);
                    GlStateManager.scale(-0.02666667F, -0.02666667F, 0.02666667F);
                    GlStateManager.translate(0.0F, 9.374999F, 0.0F);
                    GlStateManager.disableLighting();
                    GlStateManager.depthMask(false);
                    GlStateManager.enableBlend();
                    GlStateManager.disableTexture();
                    GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                    Tessellator var14 = Tessellator.getInstance();
                    BufferBuilder var15 = var14.getBuffer();
                    var15.method_21806();
                    int var16 = var13.getStringWidth(var11) / 2;
                    var15.method_9731(0.0F, 0.0F, 0.0F, 0.25F);
                    var15.method_9742(-var16 - 1, -1.0, 0.0);
                    var15.method_9742(-var16 - 1, 8.0, 0.0);
                    var15.method_9742(var16 + 1, 8.0, 0.0);
                    var15.method_9742(var16 + 1, -1.0, 0.0);
                    var14.method_9927();
                    GlStateManager.enableTexture();
                    GlStateManager.depthMask(true);
                    var13.draw(var11, -var13.getStringWidth(var11) / 2, 0, 553648127);
                    GlStateManager.enableLighting();
                    GlStateManager.disableBlend();
                    GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.popMatrix();
                } else {
                    this.method_10209(var1, var2, var4 - (var1.isBaby() ? var1.height / 2.0F : 0.0), var6, var11, 0.02666667F, var8);
                }
            }
        }
    }

    protected boolean hasLabel(LivingEntity var1) {
        ClientPlayerEntity var2 = MinecraftClient.getInstance().player;
        if (var1 instanceof PlayerEntity && var1 != var2) {
            AbstractTeam var3 = var1.getScoreboardTeam();
            AbstractTeam var4 = var2.getScoreboardTeam();
            if (var3 != null) {
                class_2290 var5 = var3.method_9363();
                switch (var5) {
                    case ALWAYS:
                        return true;
                    case NEVER:
                        return false;
                    case HIDE_FOR_OTHER_TEAMS:
                        return var4 == null || var3.isEqual(var4);
                    case HIDE_FOR_OWN_TEAM:
                        return var4 == null || !var3.isEqual(var4);
                    default:
                        return true;
                }
            }
        }

        return MinecraftClient.isHudEnabled() && var1 != this.dispatcher.field_11098 && !var1.isInvisibleTo(var2) && var1.rider == null;
    }

    public void method_10253(boolean var1) {
        this.field_11124 = var1;
    }

    static {
        int[] var0 = TEX.getPixels();

        for (int var1 = 0; var1 < 256; var1++) {
            var0[var1] = -1;
        }

        TEX.upload();
    }
}

