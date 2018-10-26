package net.minecraft.client.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.renderer.system.GLX;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.resource.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class LightMap implements AutoCloseable {
    private final DynamicTexture texture;
    private final NativeImage pixels;
    private final Identifier textureLocation;
    private boolean dirty;
    private float flicker;
    private float flickerTotal;
    private final GameRenderer gameRenderer;
    private final Minecraft minecraft;

    public LightMap(GameRenderer gameRenderer) {
        this.gameRenderer = gameRenderer;
        this.minecraft = gameRenderer.getMinecraft();
        this.texture = new DynamicTexture(16, 16, false);
        this.textureLocation = this.minecraft.getTextureManager().register("light_map", this.texture);
        this.pixels = this.texture.getPixels();
    }

    @Override
    public void close() {
        this.texture.close();
    }

    public void tick() {
        this.flickerTotal = (float)(this.flickerTotal + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.flickerTotal = (float)(this.flickerTotal * 0.9);
        this.flicker = this.flicker + (this.flickerTotal - this.flicker);
        this.dirty = true;
    }

    public void disable() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    public void enable() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.m_76931806(5890);
        GlStateManager.m_89802155();
        float f = 0.00390625F;
        GlStateManager.m_77345436(0.00390625F, 0.00390625F, 0.00390625F);
        GlStateManager.m_36201038(8.0F, 8.0F, 8.0F);
        GlStateManager.m_76931806(5888);
        this.minecraft.getTextureManager().bind(this.textureLocation);
        GlStateManager.texParameter(3553, 10241, 9729);
        GlStateManager.texParameter(3553, 10240, 9729);
        GlStateManager.texParameter(3553, 10242, 10496);
        GlStateManager.texParameter(3553, 10243, 10496);
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    public void update(float f) {
        if (this.dirty) {
            this.minecraft.profiler.push("lightTex");
            World world = this.minecraft.world;
            if (world != null) {
                float g = world.calculateAmbientLight(1.0F);
                float h = g * 0.95F + 0.05F;
                float i = this.minecraft.player.getUnderwaterVisibility();
                float j;
                if (this.minecraft.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                    j = this.gameRenderer.getNightVisionScale(this.minecraft.player, f);
                } else if (i > 0.0F && this.minecraft.player.hasStatusEffect(StatusEffects.CONDUIT_POWER)) {
                    j = i;
                } else {
                    j = 0.0F;
                }

                for (int m = 0; m < 16; m++) {
                    for (int n = 0; n < 16; n++) {
                        float o = world.dimension.getBrightnessTable()[m] * h;
                        float p = world.dimension.getBrightnessTable()[n] * (this.flicker * 0.1F + 1.5F);
                        if (world.getLightningCooldown() > 0) {
                            o = world.dimension.getBrightnessTable()[m];
                        }

                        float q = o * (g * 0.65F + 0.35F);
                        float r = o * (g * 0.65F + 0.35F);
                        float s = o;
                        float t = p;
                        float u = p * ((p * 0.6F + 0.4F) * 0.6F + 0.4F);
                        float v = p * (p * p * 0.6F + 0.4F);
                        float w = q + t;
                        float x = r + u;
                        float y = s + v;
                        w = w * 0.96F + 0.03F;
                        x = x * 0.96F + 0.03F;
                        y = y * 0.96F + 0.03F;
                        if (this.gameRenderer.getSkyDarkness(f) > 0.0F) {
                            float z = this.gameRenderer.getSkyDarkness(f);
                            w = w * (1.0F - z) + w * 0.7F * z;
                            x = x * (1.0F - z) + x * 0.6F * z;
                            y = y * (1.0F - z) + y * 0.6F * z;
                        }

                        if (world.dimension.getType() == DimensionType.THE_END) {
                            w = 0.22F + t * 0.75F;
                            x = 0.28F + u * 0.75F;
                            y = 0.25F + v * 0.75F;
                        }

                        if (j > 0.0F) {
                            float ab = 1.0F / w;
                            if (ab > 1.0F / x) {
                                ab = 1.0F / x;
                            }

                            if (ab > 1.0F / y) {
                                ab = 1.0F / y;
                            }

                            w = w * (1.0F - j) + w * ab * j;
                            x = x * (1.0F - j) + x * ab * j;
                            y = y * (1.0F - j) + y * ab * j;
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

                        float bb = (float)this.minecraft.options.gamma;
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

                        int fb = 255;
                        int gb = (int)(w * 255.0F);
                        int hb = (int)(x * 255.0F);
                        int ib = (int)(y * 255.0F);
                        this.pixels.setPixelRGBA(n, m, 0xFF000000 | ib << 16 | hb << 8 | gb);
                    }
                }

                this.texture.upload();
                this.dirty = false;
                this.minecraft.profiler.pop();
            }
        }
    }
}

