package net.minecraft.client.render.entity;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.MemoryTracker;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayerParent;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.text.Formatting;
import net.minecraft.unmapped.C_7147563;
import net.minecraft.util.Utils;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public abstract class LivingEntityRenderer<T extends LivingEntity, M extends Model<T>> extends EntityRenderer<T> implements EntityRenderLayerParent<T, M> {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DynamicTexture WHITE_TEXTURE = Utils.make(new DynamicTexture(16, 16, false), dynamicTexture -> {
        dynamicTexture.getPixels().untrack();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                dynamicTexture.getPixels().setPixelRGBA(j, i, -1);
            }
        }

        dynamicTexture.upload();
    });
    protected M model;
    protected final FloatBuffer tintBuffer = MemoryTracker.createFloatBuffer(4);
    protected final List<EntityRenderLayer<T, M>> layers = Lists.newArrayList();
    protected boolean solidRender;

    public LivingEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, M model, float f) {
        super(entityRenderDispatcher);
        this.model = model;
        this.shadowSize = f;
    }

    protected final boolean addLayer(EntityRenderLayer<T, M> entityRenderLayer) {
        return this.layers.add(entityRenderLayer);
    }

    @Override
    public M getModel() {
        return this.model;
    }

    public void render(T livingEntity, double d, double e, double f, float g, float h) {
        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        this.model.attackAnimationProgress = this.getAttackAnimationProgress(livingEntity, h);
        this.model.riding = livingEntity.isRiding();
        this.model.isBaby = livingEntity.isBaby();

        try {
            float i = MathHelper.m_4818739(h, livingEntity.lastBodyYaw, livingEntity.bodyYaw);
            float j = MathHelper.m_4818739(h, livingEntity.lastHeadYaw, livingEntity.headYaw);
            float k = j - i;
            if (livingEntity.isRiding() && livingEntity.getMount() instanceof LivingEntity) {
                LivingEntity livingEntity2 = (LivingEntity)livingEntity.getMount();
                i = MathHelper.m_4818739(h, livingEntity2.lastBodyYaw, livingEntity2.bodyYaw);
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

                k = j - i;
            }

            float m = MathHelper.m_0266501(h, livingEntity.lastPitch, livingEntity.pitch);
            this.applyTranslation(livingEntity, d, e, f);
            float n = this.getBob(livingEntity, h);
            this.applyRotation(livingEntity, n, i, h);
            float o = this.scale(livingEntity, h);
            float p = 0.0F;
            float q = 0.0F;
            if (!livingEntity.isRiding() && livingEntity.isAlive()) {
                p = MathHelper.m_0266501(h, livingEntity.lastWalkAnimationSpeed, livingEntity.walkAnimationSpeed);
                q = livingEntity.walkAnimationProgress - livingEntity.walkAnimationSpeed * (1.0F - h);
                if (livingEntity.isBaby()) {
                    q *= 3.0F;
                }

                if (p > 1.0F) {
                    p = 1.0F;
                }
            }

            GlStateManager.enableAlphaTest();
            this.model.prepare(livingEntity, q, p, h);
            this.model.setup(livingEntity, q, p, n, k, m, o);
            if (this.solidRender) {
                boolean bl = this.setupSolidState(livingEntity);
                GlStateManager.enableColorMaterial();
                GlStateManager.setupSolidRenderingTextureCombine(this.getTeamColor(livingEntity));
                if (!this.solidRender) {
                    this.renderModel(livingEntity, q, p, n, k, m, o);
                }

                if (!livingEntity.isSpectator()) {
                    this.renderLayers(livingEntity, q, p, h, n, k, m, o);
                }

                GlStateManager.tearDownSolidRenderingTextureCombine();
                GlStateManager.disableColorMaterial();
                if (bl) {
                    this.tearDownSolidState();
                }
            } else {
                boolean bl2 = this.setupOverlayColor(livingEntity, h);
                this.renderModel(livingEntity, q, p, n, k, m, o);
                if (bl2) {
                    this.tearDownOverlayColor();
                }

                GlStateManager.depthMask(true);
                if (!livingEntity.isSpectator()) {
                    this.renderLayers(livingEntity, q, p, h, n, k, m, o);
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
        super.render(livingEntity, d, e, f, g, h);
    }

    public float scale(T livingEntity, float f) {
        GlStateManager.enableRescaleNormal();
        GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
        this.applyScale(livingEntity, f);
        float g = 0.0625F;
        GlStateManager.translatef(0.0F, -1.501F, 0.0F);
        return 0.0625F;
    }

    protected boolean setupSolidState(T livingEntity) {
        GlStateManager.disableLighting();
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        return true;
    }

    protected void tearDownSolidState() {
        GlStateManager.enableLighting();
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    protected void renderModel(T livingEntity, float f, float g, float h, float i, float j, float k) {
        boolean bl = this.shouldRender(livingEntity);
        boolean bl2 = !bl && !livingEntity.isInvisibleTo(Minecraft.getInstance().player);
        if (bl || bl2) {
            if (!this.bindTexture(livingEntity)) {
                return;
            }

            if (bl2) {
                GlStateManager.setProfile(GlStateManager.p.TRANSPARENT_MODEL);
            }

            this.model.render(livingEntity, f, g, h, i, j, k);
            if (bl2) {
                GlStateManager.unsetProfile(GlStateManager.p.TRANSPARENT_MODEL);
            }
        }
    }

    protected boolean shouldRender(T livingEntity) {
        return !livingEntity.isInvisible() || this.solidRender;
    }

    protected boolean setupOverlayColor(T livingEntity, float f) {
        return this.setupOverlayColor(livingEntity, f, true);
    }

    protected boolean setupOverlayColor(T livingEntity, float f, boolean bl) {
        float g = livingEntity.getBrightness();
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
        GlStateManager.texEnv(8960, 8704, GLX.GL_COMBINE);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_RGB, 8448);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_RGB, GLX.GL_TEXTURE0);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PRIMARY_COLOR);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND1_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_ALPHA, 7681);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_ALPHA, GLX.GL_TEXTURE0);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.enableTexture();
        GlStateManager.texEnv(8960, 8704, GLX.GL_COMBINE);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_RGB, GLX.GL_INTERPOLATE);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_RGB, GLX.GL_CONSTANT);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PREVIOUS);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE2_RGB, GLX.GL_CONSTANT);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND1_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND2_RGB, 770);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_ALPHA, 7681);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_ALPHA, GLX.GL_PREVIOUS);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_ALPHA, 770);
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
        GlStateManager.texEnv(8960, 8705, this.tintBuffer);
        GlStateManager.activeTexture(GLX.GL_TEXTURE2);
        GlStateManager.enableTexture();
        GlStateManager.bindTexture(WHITE_TEXTURE.getGlId());
        GlStateManager.texEnv(8960, 8704, GLX.GL_COMBINE);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_RGB, 8448);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_RGB, GLX.GL_PREVIOUS);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE1_RGB, GLX.GL_TEXTURE1);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND1_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_ALPHA, 7681);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_ALPHA, GLX.GL_PREVIOUS);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        return true;
    }

    protected void tearDownOverlayColor() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
        GlStateManager.enableTexture();
        GlStateManager.texEnv(8960, 8704, GLX.GL_COMBINE);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_RGB, 8448);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_RGB, GLX.GL_TEXTURE0);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PRIMARY_COLOR);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND1_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_ALPHA, 8448);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_ALPHA, GLX.GL_TEXTURE0);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE1_ALPHA, GLX.GL_PRIMARY_COLOR);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND1_ALPHA, 770);
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.texEnv(8960, 8704, GLX.GL_COMBINE);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_RGB, 8448);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND1_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_RGB, 5890);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PREVIOUS);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_ALPHA, 8448);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_ALPHA, 5890);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.activeTexture(GLX.GL_TEXTURE2);
        GlStateManager.disableTexture();
        GlStateManager.bindTexture(0);
        GlStateManager.texEnv(8960, 8704, GLX.GL_COMBINE);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_RGB, 8448);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND1_RGB, 768);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_RGB, 5890);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE1_RGB, GLX.GL_PREVIOUS);
        GlStateManager.texEnv(8960, GLX.GL_COMBINE_ALPHA, 8448);
        GlStateManager.texEnv(8960, GLX.GL_OPERAND0_ALPHA, 770);
        GlStateManager.texEnv(8960, GLX.GL_SOURCE0_ALPHA, 5890);
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    protected void applyTranslation(T livingEntity, double d, double e, double f) {
        if (livingEntity.m_8104683() == C_7147563.f_3386155) {
            Direction direction = livingEntity.m_2490600();
            if (direction != null) {
                float g = livingEntity.m_9614935(C_7147563.f_1911355) - 0.1F;
                GlStateManager.translatef((float)d - direction.getOffsetX() * g, (float)e, (float)f - direction.getOffsetZ() * g);
                return;
            }
        }

        GlStateManager.translatef((float)d, (float)e, (float)f);
    }

    private static float m_9032750(Direction direction) {
        switch (direction) {
            case SOUTH:
                return 90.0F;
            case WEST:
                return 0.0F;
            case NORTH:
                return 270.0F;
            case EAST:
                return 180.0F;
            default:
                return 0.0F;
        }
    }

    protected void applyRotation(T livingEntity, float f, float g, float h) {
        C_7147563 c_7147563 = livingEntity.m_8104683();
        if (c_7147563 != C_7147563.f_3386155) {
            GlStateManager.rotatef(180.0F - g, 0.0F, 1.0F, 0.0F);
        }

        if (livingEntity.deathTicks > 0) {
            float i = (livingEntity.deathTicks + h - 1.0F) / 20.0F * 1.6F;
            i = MathHelper.sqrt(i);
            if (i > 1.0F) {
                i = 1.0F;
            }

            GlStateManager.rotatef(i * this.getDeathYaw(livingEntity), 0.0F, 0.0F, 1.0F);
        } else if (livingEntity.isDoingSpinAttack()) {
            GlStateManager.rotatef(-90.0F - livingEntity.pitch, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef((livingEntity.ticks + h) * -75.0F, 0.0F, 1.0F, 0.0F);
        } else if (c_7147563 == C_7147563.f_3386155) {
            Direction direction = livingEntity.m_2490600();
            GlStateManager.rotatef(direction != null ? m_9032750(direction) : g, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(this.getDeathYaw(livingEntity), 0.0F, 0.0F, 1.0F);
            GlStateManager.rotatef(270.0F, 0.0F, 1.0F, 0.0F);
        } else if (livingEntity.m_4298313() || livingEntity instanceof PlayerEntity) {
            String string = Formatting.strip(livingEntity.getName().getString());
            if (string != null
                && ("Dinnerbone".equals(string) || "Grumm".equals(string))
                && (!(livingEntity instanceof PlayerEntity) || ((PlayerEntity)livingEntity).isModelPartVisible(PlayerModelPart.CAPE))) {
                GlStateManager.translatef(0.0F, livingEntity.m_1368493() + 0.1F, 0.0F);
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
        for (EntityRenderLayer<T, M> entityRenderLayer : this.layers) {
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
            double g = livingEntity.squaredDistanceTo(this.dispatcher.camera.m_0477329());
            float h = livingEntity.isSneaking() ? 32.0F : 64.0F;
            if (!(g >= h * h)) {
                String string = livingEntity.getDisplayName().getFormattedString();
                GlStateManager.alphaFunc(516, 0.1F);
                this.renderNameTag(livingEntity, d, e, f, string, g);
            }
        }
    }

    protected boolean shouldRenderNameTag(T livingEntity) {
        LocalClientPlayerEntity localClientPlayerEntity = Minecraft.getInstance().player;
        boolean bl = !livingEntity.isInvisibleTo(localClientPlayerEntity);
        if (livingEntity != localClientPlayerEntity) {
            AbstractTeam abstractTeam = livingEntity.getTeam();
            AbstractTeam abstractTeam2 = localClientPlayerEntity.getTeam();
            if (abstractTeam != null) {
                AbstractTeam.Visibility visibility = abstractTeam.getNameTagVisibility();
                switch (visibility) {
                    case ALWAYS:
                        return bl;
                    case NEVER:
                        return false;
                    case HIDE_FOR_OTHER_TEAMS:
                        return abstractTeam2 == null ? bl : abstractTeam.isAlliedTo(abstractTeam2) && (abstractTeam.showFriendlyInvisibles() || bl);
                    case HIDE_FOR_OWN_TEAM:
                        return abstractTeam2 == null ? bl : !abstractTeam.isAlliedTo(abstractTeam2) && bl;
                    default:
                        return true;
                }
            }
        }

        return Minecraft.isDisplayGui() && livingEntity != this.dispatcher.camera.m_6583901() && bl && !livingEntity.hasPassengers();
    }
}

