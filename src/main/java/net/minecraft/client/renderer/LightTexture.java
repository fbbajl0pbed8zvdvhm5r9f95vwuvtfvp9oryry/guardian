package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class LightTexture implements AutoCloseable {
    private final DynamicTexture lightTexture;
    private final NativeImage lightPixels;
    private final ResourceLocation lightTextureLocation;
    private boolean updateLightTexture;
    private float blockLightRed;
    private float blockLightRedTotal;
    private final GameRenderer renderer;
    private final Minecraft minecraft;

    public LightTexture(GameRenderer gameRenderer) {
        this.renderer = gameRenderer;
        this.minecraft = gameRenderer.getMinecraft();
        this.lightTexture = new DynamicTexture(16, 16, false);
        this.lightTextureLocation = this.minecraft.getTextureManager().register("light_map", this.lightTexture);
        this.lightPixels = this.lightTexture.getPixels();
    }

    public void close() {
        this.lightTexture.close();
    }

    public void tick() {
        this.blockLightRedTotal = (float)((double)this.blockLightRedTotal + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.blockLightRedTotal = (float)((double)this.blockLightRedTotal * 0.9);
        this.blockLightRed += this.blockLightRedTotal - this.blockLightRed;
        this.updateLightTexture = true;
    }

    public void turnOffLightLayer() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    public void turnOnLightLayer() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        float f = 0.00390625F;
        GlStateManager.scalef(0.00390625F, 0.00390625F, 0.00390625F);
        GlStateManager.translatef(8.0F, 8.0F, 8.0F);
        GlStateManager.matrixMode(5888);
        this.minecraft.getTextureManager().bind(this.lightTextureLocation);
        GlStateManager.texParameter(3553, 10241, 9729);
        GlStateManager.texParameter(3553, 10240, 9729);
        GlStateManager.texParameter(3553, 10242, 10496);
        GlStateManager.texParameter(3553, 10243, 10496);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    public void updateLightTexture(float f) {
        if (this.updateLightTexture) {
            this.minecraft.getProfiler().push("lightTex");
            Level level = this.minecraft.level;
            if (level != null) {
                float g = level.getSkyDarken(1.0F);
                float h = g * 0.95F + 0.05F;
                float i = this.minecraft.player.getWaterVision();
                float l;
                if (this.minecraft.player.hasEffect(MobEffects.NIGHT_VISION)) {
                    l = this.renderer.getNightVisionScale(this.minecraft.player, f);
                } else if (i > 0.0F && this.minecraft.player.hasEffect(MobEffects.CONDUIT_POWER)) {
                    l = i;
                } else {
                    l = 0.0F;
                }

                for(int m = 0; m < 16; ++m) {
                    for(int n = 0; n < 16; ++n) {
                        float o = level.dimension.getBrightnessRamp()[m] * h;
                        float p = level.dimension.getBrightnessRamp()[n] * (this.blockLightRed * 0.1F + 1.5F);
                        if (level.getSkyFlashTime() > 0) {
                            o = level.dimension.getBrightnessRamp()[m];
                        }

                        float q = o * (g * 0.65F + 0.35F);
                        float r = o * (g * 0.65F + 0.35F);
                        float u = p * ((p * 0.6F + 0.4F) * 0.6F + 0.4F);
                        float v = p * (p * p * 0.6F + 0.4F);
                        float w = q + p;
                        float x = r + u;
                        float y = o + v;
                        w = w * 0.96F + 0.03F;
                        x = x * 0.96F + 0.03F;
                        y = y * 0.96F + 0.03F;
                        float bb;
                        if (this.renderer.getDarkenWorldAmount(f) > 0.0F) {
                            bb = this.renderer.getDarkenWorldAmount(f);
                            w = w * (1.0F - bb) + w * 0.7F * bb;
                            x = x * (1.0F - bb) + x * 0.6F * bb;
                            y = y * (1.0F - bb) + y * 0.6F * bb;
                        }

                        if (level.dimension.getType() == DimensionType.THE_END) {
                            w = 0.22F + p * 0.75F;
                            x = 0.28F + u * 0.75F;
                            y = 0.25F + v * 0.75F;
                        }

                        if (l > 0.0F) {
                            bb = 1.0F / w;
                            if (bb > 1.0F / x) {
                                bb = 1.0F / x;
                            }

                            if (bb > 1.0F / y) {
                                bb = 1.0F / y;
                            }

                            w = w * (1.0F - l) + w * bb * l;
                            x = x * (1.0F - l) + x * bb * l;
                            y = y * (1.0F - l) + y * bb * l;
                        }

                        if (w > 1.0F) {
                            w = 1.0F;
                        }

                        if (x > 1.0F) {
                            x = 1.0F;
                        }

                        if (y > 1.0F) {
                            y = 1.0F;
                        }

                        bb = (float)this.minecraft.options.gamma;
                        float cb = 1.0F - w;
                        float db = 1.0F - x;
                        float eb = 1.0F - y;
                        cb = 1.0F - cb * cb * cb * cb;
                        db = 1.0F - db * db * db * db;
                        eb = 1.0F - eb * eb * eb * eb;
                        w = w * (1.0F - bb) + cb * bb;
                        x = x * (1.0F - bb) + db * bb;
                        y = y * (1.0F - bb) + eb * bb;
                        w = w * 0.96F + 0.03F;
                        x = x * 0.96F + 0.03F;
                        y = y * 0.96F + 0.03F;
                        if (w > 1.0F) {
                            w = 1.0F;
                        }

                        if (x > 1.0F) {
                            x = 1.0F;
                        }

                        if (y > 1.0F) {
                            y = 1.0F;
                        }

                        if (w < 0.0F) {
                            w = 0.0F;
                        }

                        if (x < 0.0F) {
                            x = 0.0F;
                        }

                        if (y < 0.0F) {
                            y = 0.0F;
                        }

                        int fb = true;
                        int gb = (int)(w * 255.0F);
                        int hb = (int)(x * 255.0F);
                        int ib = (int)(y * 255.0F);
                        this.lightPixels.setPixelRGBA(n, m, -16777216 | ib << 16 | hb << 8 | gb);
                    }
                }

                this.lightTexture.upload();
                this.updateLightTexture = false;
                this.minecraft.getProfiler().pop();
            }
        }
    }
}

