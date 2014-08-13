package net.minecraft.client.render.entity;

import com.google.common.collect.Lists;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.AbstractTeam__Visibility;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class LivingEntityRenderer extends EntityRenderer {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DynamicTexture WHITE_TEXTURE = new DynamicTexture(16, 16);
    protected Model model;
    protected FloatBuffer tintBuffer = MemoryTracker.createFloatBuffer(4);
    protected List layers = Lists.newArrayList();
    protected boolean solidRender = false;

    public LivingEntityRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1);
        this.model = var2;
        this.shadowSize = var3;
    }

    protected boolean addLayer(EntityRenderLayer var1) {
        return this.layers.add(var1);
    }

    protected boolean removeLayer(EntityRenderLayer var1) {
        return this.layers.remove(var1);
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
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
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

            float var21 = var1.lastPitch + (var1.pitch - var1.lastPitch) * var9;
            this.applyTranslation(var1, var2, var4, var6);
            float var22 = this.getBob(var1, var9);
            this.applyRotation(var1, var22, var10, var9);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
            this.applyScale(var1, var9);
            float var15 = 0.0625F;
            GlStateManager.translatef(0.0F, -1.5078125F, 0.0F);
            float var16 = var1.lastWalkAnimationSpeed + (var1.walkAnimationSpeed - var1.lastWalkAnimationSpeed) * var9;
            float var17 = var1.walkAnimationProgress - var1.walkAnimationSpeed * (1.0F - var9);
            if (var1.isBaby()) {
                var17 *= 3.0F;
            }

            if (var16 > 1.0F) {
                var16 = 1.0F;
            }

            GlStateManager.enableAlphaTest();
            this.model.prepare(var1, var17, var16, var9);
            this.model.setupAnimation(var17, var16, var22, var12, var21, 0.0625F, var1);
            if (this.solidRender) {
                boolean var23 = this.setupSolidState(var1);
                this.renderModel(var1, var17, var16, var22, var12, var21, 0.0625F);
                if (var23) {
                    this.tearDownSolidState();
                }
            } else {
                boolean var18 = this.setupOverlayColor(var1, var9);
                this.renderModel(var1, var17, var16, var22, var12, var21, 0.0625F);
                if (var18) {
                    this.tearDownOverlayColor();
                }

                GlStateManager.depthMask(true);
                if (!(var1 instanceof PlayerEntity) || !((PlayerEntity)var1).isSpectator()) {
                    this.renderLayers(var1, var17, var16, var9, var22, var12, var21, 0.0625F);
                }
            }

            GlStateManager.disableRescaleNormal();
        } catch (Exception var19) {
            LOGGER.error("Couldn't render entity", var19);
        }

        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
        if (!this.solidRender) {
            super.render(var1, var2, var4, var6, var8, var9);
        }
    }

    protected boolean setupSolidState(LivingEntity var1) {
        int var2 = 16777215;
        if (var1 instanceof PlayerEntity) {
            Team var3 = (Team)var1.getScoreboardTeam();
            if (var3 != null) {
                String var4 = TextRenderer.isolateFormatting(var3.getPrefix());
                if (var4.length() >= 2) {
                    var2 = this.getTextRenderer().getColor(var4.charAt(1));
                }
            }
        }

        float var6 = (var2 >> 16 & 0xFF) / 255.0F;
        float var7 = (var2 >> 8 & 0xFF) / 255.0F;
        float var5 = (var2 & 0xFF) / 255.0F;
        GlStateManager.disableLighting();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.color4f(var6, var7, var5, 1.0F);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        return true;
    }

    protected void tearDownSolidState() {
        GlStateManager.enableLighting();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    protected void renderModel(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        boolean var8 = !var1.isInvisible();
        boolean var9 = !var8 && !var1.isInvisibleTo(Minecraft.getInstance().player);
        if (var8 || var9) {
            if (!this.bindTexture(var1)) {
                return;
            }

            if (var9) {
                GlStateManager.pushMatrix();
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.15F);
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

    protected boolean setupOverlayColor(LivingEntity var1, float var2) {
        return this.setupOverlayColor(var1, var2, true);
    }

    protected boolean setupOverlayColor(LivingEntity var1, float var2, boolean var3) {
        float var4 = var1.getBrightness(var2);
        int var5 = this.getOverlayColor(var1, var4, var2);
        boolean var6 = (var5 >> 24 & 0xFF) > 0;
        boolean var7 = var1.damagedTimer > 0 || var1.deathTicks > 0;
        if (!var6 && !var7) {
            return false;
        }

        if (!var6 && !var3) {
            return false;
        }

        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.enableTexture();
        GL11.glTexEnvi(8960, 8704, GLX.GL_COMBINE);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_RGB, 8448);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_RGB, GLX.GL_TEXTURE0);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PRIMARY_COLOR);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND1_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_ALPHA, 7681);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_ALPHA, GLX.GL_TEXTURE0);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.enableTexture();
        GL11.glTexEnvi(8960, 8704, GLX.GL_COMBINE);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_RGB, GLX.GL_INTERPOLATE);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_RGB, GLX.GL_CONSTANT);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PREVIOUS);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE2_RGB, GLX.GL_CONSTANT);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND1_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND2_RGB, 770);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_ALPHA, 7681);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_ALPHA, GLX.GL_PREVIOUS);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_ALPHA, 770);
        ((Buffer)this.tintBuffer).position(0);
        if (var7) {
            this.tintBuffer.put(1.0F);
            this.tintBuffer.put(0.0F);
            this.tintBuffer.put(0.0F);
            this.tintBuffer.put(0.3F);
        } else {
            float var8 = (var5 >> 24 & 0xFF) / 255.0F;
            float var9 = (var5 >> 16 & 0xFF) / 255.0F;
            float var10 = (var5 >> 8 & 0xFF) / 255.0F;
            float var11 = (var5 & 0xFF) / 255.0F;
            this.tintBuffer.put(var9);
            this.tintBuffer.put(var10);
            this.tintBuffer.put(var11);
            this.tintBuffer.put(1.0F - var8);
        }

        ((Buffer)this.tintBuffer).flip();
        GL11.glTexEnv(8960, 8705, this.tintBuffer);
        GlStateManager.activeTexture(GLX.GL_TEXTURE2);
        GlStateManager.enableTexture();
        GlStateManager.bindTexture(WHITE_TEXTURE.getGlId());
        GL11.glTexEnvi(8960, 8704, GLX.GL_COMBINE);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_RGB, 8448);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_RGB, GLX.GL_PREVIOUS);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE1_RGB, GLX.GL_TEXTURE1);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND1_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_ALPHA, 7681);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_ALPHA, GLX.GL_PREVIOUS);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        return true;
    }

    protected void tearDownOverlayColor() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.enableTexture();
        GL11.glTexEnvi(8960, 8704, GLX.GL_COMBINE);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_RGB, 8448);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_RGB, GLX.GL_TEXTURE0);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PRIMARY_COLOR);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND1_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_ALPHA, 8448);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_ALPHA, GLX.GL_TEXTURE0);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE1_ALPHA, GLX.GL_PRIMARY_COLOR);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND1_ALPHA, 770);
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GL11.glTexEnvi(8960, 8704, GLX.GL_COMBINE);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_RGB, 8448);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND1_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_RGB, 5890);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PREVIOUS);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_ALPHA, 8448);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_ALPHA, 5890);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.activeTexture(GLX.GL_TEXTURE2);
        GlStateManager.disableTexture();
        GlStateManager.bindTexture(0);
        GL11.glTexEnvi(8960, 8704, GLX.GL_COMBINE);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_RGB, 8448);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND1_RGB, 768);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_RGB, 5890);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PREVIOUS);
        GL11.glTexEnvi(8960, GLX.GL_COMBINE_ALPHA, 8448);
        GL11.glTexEnvi(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GL11.glTexEnvi(8960, GLX.GL_SOURCE0_ALPHA, 5890);
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    protected void applyTranslation(LivingEntity var1, double var2, double var4, double var6) {
        GlStateManager.translatef((float)var2, (float)var4, (float)var6);
    }

    protected void applyRotation(LivingEntity var1, float var2, float var3, float var4) {
        GlStateManager.rotatef(180.0F - var3, 0.0F, 1.0F, 0.0F);
        if (var1.deathTicks > 0) {
            float var5 = (var1.deathTicks + var4 - 1.0F) / 20.0F * 1.6F;
            var5 = MathHelper.sqrt(var5);
            if (var5 > 1.0F) {
                var5 = 1.0F;
            }

            GlStateManager.rotatef(var5 * this.getDeathYaw(var1), 0.0F, 0.0F, 1.0F);
        } else {
            String var7 = Formatting.strip(var1.getName());
            if (var7 != null
                && (var7.equals("Dinnerbone") || var7.equals("Grumm"))
                && (!(var1 instanceof PlayerEntity) || ((PlayerEntity)var1).isModelPartVisible(PlayerModelPart.CAPE))) {
                GlStateManager.translatef(0.0F, var1.height + 0.1F, 0.0F);
                GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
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
        for (EntityRenderLayer var10 : this.layers) {
            boolean var11 = this.setupOverlayColor(var1, var4, var10.colorsWhenDamaged());
            var10.render(var1, var2, var3, var4, var5, var6, var7, var8);
            if (var11) {
                this.tearDownOverlayColor();
            }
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

    public void renderNameTag(LivingEntity var1, double var2, double var4, double var6) {
        if (this.shouldRenderNameTag(var1)) {
            double var8 = var1.squaredDistanceTo(this.dispatcher.camera);
            float var10 = var1.isSneaking() ? 32.0F : 64.0F;
            if (!(var8 >= var10 * var10)) {
                String var11 = var1.getDisplayName().getFormattedString();
                float var12 = 0.02666667F;
                GlStateManager.alphaFunc(516, 0.1F);
                if (var1.isSneaking()) {
                    TextRenderer var13 = this.getTextRenderer();
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)var2, (float)var4 + var1.height + 0.5F - (var1.isBaby() ? var1.height / 2.0F : 0.0F), (float)var6);
                    GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                    GlStateManager.rotatef(-this.dispatcher.cameraYaw, 0.0F, 1.0F, 0.0F);
                    GlStateManager.rotatef(this.dispatcher.cameraPitch, 1.0F, 0.0F, 0.0F);
                    GlStateManager.scalef(-0.02666667F, -0.02666667F, 0.02666667F);
                    GlStateManager.translatef(0.0F, 9.374999F, 0.0F);
                    GlStateManager.disableLighting();
                    GlStateManager.depthMask(false);
                    GlStateManager.enableBlend();
                    GlStateManager.disableTexture();
                    GlStateManager.blendFuncSeparate(770, 771, 1, 0);
                    Tesselator var14 = Tesselator.getInstance();
                    BufferBuilder var15 = var14.getBuffer();
                    var15.begin();
                    int var16 = var13.getWidth(var11) / 2;
                    var15.color(0.0F, 0.0F, 0.0F, 0.25F);
                    var15.vertex(-var16 - 1, -1.0, 0.0);
                    var15.vertex(-var16 - 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, 8.0, 0.0);
                    var15.vertex(var16 + 1, -1.0, 0.0);
                    var14.end();
                    GlStateManager.enableTexture();
                    GlStateManager.depthMask(true);
                    var13.draw(var11, -var13.getWidth(var11) / 2, 0, 553648127);
                    GlStateManager.enableLighting();
                    GlStateManager.disableBlend();
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.popMatrix();
                } else {
                    this.renderNameTag(var1, var2, var4 - (var1.isBaby() ? var1.height / 2.0F : 0.0), var6, var11, 0.02666667F, var8);
                }
            }
        }
    }

    protected boolean shouldRenderNameTag(LivingEntity var1) {
        LocalClientPlayerEntity var2 = Minecraft.getInstance().player;
        if (var1 instanceof PlayerEntity && var1 != var2) {
            AbstractTeam var3 = var1.getScoreboardTeam();
            AbstractTeam var4 = var2.getScoreboardTeam();
            if (var3 != null) {
                AbstractTeam__Visibility var5 = var3.getNameTagVisibility();
                switch (var5) {
                    case ALWAYS:
                        return true;
                    case NEVER:
                        return false;
                    case HIDE_FOR_OTHER_TEAMS:
                        return var4 == null || var3.isAlliedTo(var4);
                    case HIDE_FOR_OWN_TEAM:
                        return var4 == null || !var3.isAlliedTo(var4);
                    default:
                        return true;
                }
            }
        }

        return Minecraft.isDisplayGui() && var1 != this.dispatcher.camera && !var1.isInvisibleTo(var2) && var1.rider == null;
    }

    public void setSolidRender(boolean var1) {
        this.solidRender = var1;
    }

    static {
        int[] var0 = WHITE_TEXTURE.getPixels();

        for (int var1 = 0; var1 < 256; var1++) {
            var0[var1] = -1;
        }

        WHITE_TEXTURE.upload();
    }
}

