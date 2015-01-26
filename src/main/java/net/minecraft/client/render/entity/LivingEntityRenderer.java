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
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public abstract class LivingEntityRenderer<T extends LivingEntity> extends EntityRenderer<T> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DynamicTexture WHITE_TEXTURE = new DynamicTexture(16, 16);
    protected Model model;
    protected FloatBuffer tintBuffer = MemoryTracker.createFloatBuffer(4);
    protected List<EntityRenderLayer<T>> layers = Lists.newArrayList();
    protected boolean solidRender = false;

    public LivingEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, Model model, float f) {
        super(entityRenderDispatcher);
        this.model = model;
        this.shadowSize = f;
    }

    protected <V extends LivingEntity, U extends EntityRenderLayer<V>> boolean addLayer(U entityRenderLayer) {
        return this.layers.add(entityRenderLayer);
    }

    protected <V extends LivingEntity, U extends EntityRenderLayer<V>> boolean removeLayer(U entityRenderLayer) {
        return this.layers.remove(entityRenderLayer);
    }

    public Model getModel() {
        return this.model;
    }

    protected float getRotatedAngle(float f, float g, float h) {
        float i = g - f;

        while (i < -180.0F) {
            i += 360.0F;
        }

        while (i >= 180.0F) {
            i -= 360.0F;
        }

        return f + h * i;
    }

    public void glTranslate() {
    }

    public void render(T livingEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        this.model.attackAnimationProgress = this.getAttackAnimationProgress(livingEntity, h);
        this.model.riding = livingEntity.isRiding();
        this.model.isBaby = livingEntity.isBaby();

        try {
            float i = this.getRotatedAngle(livingEntity.lastBodyYaw, livingEntity.bodyYaw, h);
            float j = this.getRotatedAngle(livingEntity.lastHeadYaw, livingEntity.headYaw, h);
            float k = j - i;
            if (livingEntity.isRiding() && livingEntity.vehicle instanceof LivingEntity) {
                LivingEntity livingEntity2 = (LivingEntity)livingEntity.vehicle;
                i = this.getRotatedAngle(livingEntity2.lastBodyYaw, livingEntity2.bodyYaw, h);
                k = j - i;
                float l = MathHelper.wrapDegrees(k);
                if (l < -85.0F) {
                    l = -85.0F;
                }

                if (l >= 85.0F) {
                    l = 85.0F;
                }

                i = j - l;
                if (l * l > 2500.0F) {
                    i += l * 0.2F;
                }
            }

            float m = livingEntity.lastPitch + (livingEntity.pitch - livingEntity.lastPitch) * h;
            this.applyTranslation(livingEntity, d, e, f);
            float n = this.getBob(livingEntity, h);
            this.applyRotation(livingEntity, n, i, h);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
            this.applyScale(livingEntity, h);
            float o = 0.0625F;
            GlStateManager.translatef(0.0F, -1.5078125F, 0.0F);
            float p = livingEntity.lastWalkAnimationSpeed + (livingEntity.walkAnimationSpeed - livingEntity.lastWalkAnimationSpeed) * h;
            float q = livingEntity.walkAnimationProgress - livingEntity.walkAnimationSpeed * (1.0F - h);
            if (livingEntity.isBaby()) {
                q *= 3.0F;
            }

            if (p > 1.0F) {
                p = 1.0F;
            }

            GlStateManager.enableAlphaTest();
            this.model.prepare(livingEntity, q, p, h);
            this.model.setupAnimation(q, p, n, k, m, 0.0625F, livingEntity);
            if (this.solidRender) {
                boolean bl = this.setupSolidState(livingEntity);
                this.renderModel(livingEntity, q, p, n, k, m, 0.0625F);
                if (bl) {
                    this.tearDownSolidState();
                }
            } else {
                boolean bl2 = this.setupOverlayColor(livingEntity, h);
                this.renderModel(livingEntity, q, p, n, k, m, 0.0625F);
                if (bl2) {
                    this.tearDownOverlayColor();
                }

                GlStateManager.depthMask(true);
                if (!(livingEntity instanceof PlayerEntity) || !((PlayerEntity)livingEntity).isSpectator()) {
                    this.renderLayers(livingEntity, q, p, h, n, k, m, 0.0625F);
                }
            }

            GlStateManager.disableRescaleNormal();
        } catch (Exception exception) {
            LOGGER.error("Couldn't render entity", exception);
        }

        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
        if (!this.solidRender) {
            super.render(livingEntity, d, e, f, g, h);
        }
    }

    protected boolean setupSolidState(T livingEntity) {
        int i = 16777215;
        if (livingEntity instanceof PlayerEntity) {
            Team team = (Team)livingEntity.getScoreboardTeam();
            if (team != null) {
                String string = TextRenderer.isolateFormatting(team.getPrefix());
                if (string.length() >= 2) {
                    i = this.getTextRenderer().getColor(string.charAt(1));
                }
            }
        }

        float f = (i >> 16 & 0xFF) / 255.0F;
        float g = (i >> 8 & 0xFF) / 255.0F;
        float h = (i & 0xFF) / 255.0F;
        GlStateManager.disableLighting();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.color4f(f, g, h, 1.0F);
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

    protected void renderModel(T livingEntity, float f, float g, float h, float i, float j, float k) {
        boolean bl = !livingEntity.isInvisible();
        boolean bl2 = !bl && !livingEntity.isInvisibleTo(Minecraft.getInstance().player);
        if (bl || bl2) {
            if (!this.bindTexture(livingEntity)) {
                return;
            }

            if (bl2) {
                GlStateManager.pushMatrix();
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 0.15F);
                GlStateManager.depthMask(false);
                GlStateManager.enableBlend();
                GlStateManager.blendFunc(770, 771);
                GlStateManager.alphaFunc(516, 0.003921569F);
            }

            this.model.render(livingEntity, f, g, h, i, j, k);
            if (bl2) {
                GlStateManager.disableBlend();
                GlStateManager.alphaFunc(516, 0.1F);
                GlStateManager.popMatrix();
                GlStateManager.depthMask(true);
            }
        }
    }

    protected boolean setupOverlayColor(T livingEntity, float f) {
        return this.setupOverlayColor(livingEntity, f, true);
    }

    protected boolean setupOverlayColor(T livingEntity, float f, boolean bl) {
        float g = livingEntity.getBrightness(f);
        int i = this.getOverlayColor(livingEntity, g, f);
        boolean bl2 = (i >> 24 & 0xFF) > 0;
        boolean bl3 = livingEntity.damagedTimer > 0 || livingEntity.deathTicks > 0;
        if (!bl2 && !bl3) {
            return false;
        }

        if (!bl2 && !bl) {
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
        if (bl3) {
            this.tintBuffer.put(1.0F);
            this.tintBuffer.put(0.0F);
            this.tintBuffer.put(0.0F);
            this.tintBuffer.put(0.3F);
        } else {
            float h = (i >> 24 & 0xFF) / 255.0F;
            float j = (i >> 16 & 0xFF) / 255.0F;
            float k = (i >> 8 & 0xFF) / 255.0F;
            float l = (i & 0xFF) / 255.0F;
            this.tintBuffer.put(j);
            this.tintBuffer.put(k);
            this.tintBuffer.put(l);
            this.tintBuffer.put(1.0F - h);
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

    protected void applyTranslation(T livingEntity, double d, double e, double f) {
        GlStateManager.translatef((float)d, (float)e, (float)f);
    }

    protected void applyRotation(T livingEntity, float f, float g, float h) {
        GlStateManager.rotatef(180.0F - g, 0.0F, 1.0F, 0.0F);
        if (livingEntity.deathTicks > 0) {
            float i = (livingEntity.deathTicks + h - 1.0F) / 20.0F * 1.6F;
            i = MathHelper.sqrt(i);
            if (i > 1.0F) {
                i = 1.0F;
            }

            GlStateManager.rotatef(i * this.getDeathYaw(livingEntity), 0.0F, 0.0F, 1.0F);
        } else {
            String string = Formatting.strip(livingEntity.getName());
            if (string != null
                && (string.equals("Dinnerbone") || string.equals("Grumm"))
                && (!(livingEntity instanceof PlayerEntity) || ((PlayerEntity)livingEntity).isModelPartVisible(PlayerModelPart.CAPE))) {
                GlStateManager.translatef(0.0F, livingEntity.height + 0.1F, 0.0F);
                GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
            }
        }
    }

    protected float getAttackAnimationProgress(T livingEntity, float f) {
        return livingEntity.getAttackAnimationProgress(f);
    }

    protected float getBob(T livingEntity, float f) {
        return livingEntity.ticks + f;
    }

    protected void renderLayers(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        for (EntityRenderLayer<T> entityRenderLayer : this.layers) {
            boolean bl = this.setupOverlayColor(livingEntity, h, entityRenderLayer.colorsWhenDamaged());
            entityRenderLayer.render(livingEntity, f, g, h, i, j, k, l);
            if (bl) {
                this.tearDownOverlayColor();
            }
        }
    }

    protected float getDeathYaw(T livingEntity) {
        return 90.0F;
    }

    protected int getOverlayColor(T livingEntity, float f, float g) {
        return 0;
    }

    protected void applyScale(T livingEntity, float f) {
    }

    public void renderNameTag(T livingEntity, double d, double e, double f) {
        if (this.shouldRenderNameTag(livingEntity)) {
            double g = livingEntity.squaredDistanceTo(this.dispatcher.camera);
            float h = livingEntity.isSneaking() ? 32.0F : 64.0F;
            if (!(g >= h * h)) {
                String string = livingEntity.getDisplayName().getFormattedString();
                float i = 0.02666667F;
                GlStateManager.alphaFunc(516, 0.1F);
                if (livingEntity.isSneaking()) {
                    TextRenderer textRenderer = this.getTextRenderer();
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef(
                        (float)d, (float)e + livingEntity.height + 0.5F - (livingEntity.isBaby() ? livingEntity.height / 2.0F : 0.0F), (float)f
                    );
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
                    int j = textRenderer.getWidth(string) / 2;
                    Tesselator tesselator = Tesselator.getInstance();
                    BufferBuilder bufferBuilder = tesselator.getBuffer();
                    bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
                    bufferBuilder.vertex(-j - 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
                    bufferBuilder.vertex(-j - 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
                    bufferBuilder.vertex(j + 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
                    bufferBuilder.vertex(j + 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).nextVertex();
                    tesselator.end();
                    GlStateManager.enableTexture();
                    GlStateManager.depthMask(true);
                    textRenderer.draw(string, -textRenderer.getWidth(string) / 2, 0, 553648127);
                    GlStateManager.enableLighting();
                    GlStateManager.disableBlend();
                    GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                    GlStateManager.popMatrix();
                } else {
                    this.renderNameTag(livingEntity, d, e - (livingEntity.isBaby() ? livingEntity.height / 2.0F : 0.0), f, string, 0.02666667F, g);
                }
            }
        }
    }

    protected boolean shouldRenderNameTag(T livingEntity) {
        LocalClientPlayerEntity localClientPlayerEntity = Minecraft.getInstance().player;
        if (livingEntity instanceof PlayerEntity && livingEntity != localClientPlayerEntity) {
            AbstractTeam abstractTeam = livingEntity.getScoreboardTeam();
            AbstractTeam abstractTeam2 = localClientPlayerEntity.getScoreboardTeam();
            if (abstractTeam != null) {
                AbstractTeam.Visibility visibility = abstractTeam.getNameTagVisibility();
                switch (visibility) {
                    case ALWAYS:
                        return true;
                    case NEVER:
                        return false;
                    case HIDE_FOR_OTHER_TEAMS:
                        return abstractTeam2 == null || abstractTeam.isAlliedTo(abstractTeam2);
                    case HIDE_FOR_OWN_TEAM:
                        return abstractTeam2 == null || !abstractTeam.isAlliedTo(abstractTeam2);
                    default:
                        return true;
                }
            }
        }

        return Minecraft.isDisplayGui()
            && livingEntity != this.dispatcher.camera
            && !livingEntity.isInvisibleTo(localClientPlayerEntity)
            && livingEntity.rider == null;
    }

    public void setSolidRender(boolean bl) {
        this.solidRender = bl;
    }

    static {
        int[] is = WHITE_TEXTURE.getPixels();

        for (int i = 0; i < 256; i++) {
            is[i] = -1;
        }

        WHITE_TEXTURE.upload();
    }
}

