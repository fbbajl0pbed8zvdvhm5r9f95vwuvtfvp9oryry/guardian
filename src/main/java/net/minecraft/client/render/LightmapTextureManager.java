package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;

@Environment(EnvType.CLIENT)
public class LightmapTextureManager implements AutoCloseable {
    private final NativeImageBackedTexture texture;
    private final NativeImage image;
    private final Identifier textureIdentifier;
    private boolean isDirty;
    private float prevFlicker;
    private float flicker;
    private final GameRenderer worldRenderer;
    private final MinecraftClient client;

    public LightmapTextureManager(GameRenderer worldRenderer) {
        this.worldRenderer = worldRenderer;
        this.client = worldRenderer.getClient();
        this.texture = new NativeImageBackedTexture(16, 16, false);
        this.textureIdentifier = this.client.getTextureManager().registerDynamicTexture("light_map", this.texture);
        this.image = this.texture.getImage();
    }

    @Override
    public void close() {
        this.texture.close();
    }

    public void tick() {
        this.flicker = (float)(this.flicker + (Math.random() - Math.random()) * Math.random() * Math.random());
        this.flicker = (float)(this.flicker * 0.9);
        this.prevFlicker = this.prevFlicker + (this.flicker - this.prevFlicker);
        this.isDirty = true;
    }

    public void disable() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.disableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    public void enable() {
        GlStateManager.activeTexture(GLX.GL_TEXTURE1);
        GlStateManager.matrixMode(5890);
        GlStateManager.loadIdentity();
        float f = 0.00390625F;
        GlStateManager.scalef(0.00390625F, 0.00390625F, 0.00390625F);
        GlStateManager.translatef(8.0F, 8.0F, 8.0F);
        GlStateManager.matrixMode(5888);
        this.client.getTextureManager().bindTexture(this.textureIdentifier);
        GlStateManager.texParameter(3553, 10241, 9729);
        GlStateManager.texParameter(3553, 10240, 9729);
        GlStateManager.texParameter(3553, 10242, 10496);
        GlStateManager.texParameter(3553, 10243, 10496);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    public void update(float delta) {
        if (this.isDirty) {
            this.client.getProfiler().push("lightTex");
            World world = this.client.world;
            if (world != null) {
                float f = world.getAmbientLight(1.0F);
                float g = f * 0.95F + 0.05F;
                float h = this.client.player.method_3140();
                float i;
                if (this.client.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
                    i = this.worldRenderer.getNightVisionStrength(this.client.player, delta);
                } else if (h > 0.0F && this.client.player.hasStatusEffect(StatusEffects.CONDUIT_POWER)) {
                    i = h;
                } else {
                    i = 0.0F;
                }

                for (int l = 0; l < 16; l++) {
                    for (int m = 0; m < 16; m++) {
                        float n = world.dimension.getLightLevelToBrightness()[l] * g;
                        float o = world.dimension.getLightLevelToBrightness()[m] * (this.prevFlicker * 0.1F + 1.5F);
                        if (world.getTicksSinceLightning() > 0) {
                            n = world.dimension.getLightLevelToBrightness()[l];
                        }

                        float p = n * (f * 0.65F + 0.35F);
                        float q = n * (f * 0.65F + 0.35F);
                        float r = n;
                        float s = o;
                        float t = o * ((o * 0.6F + 0.4F) * 0.6F + 0.4F);
                        float u = o * (o * o * 0.6F + 0.4F);
                        float v = p + s;
                        float w = q + t;
                        float x = r + u;
                        v = v * 0.96F + 0.03F;
                        w = w * 0.96F + 0.03F;
                        x = x * 0.96F + 0.03F;
                        if (this.worldRenderer.getSkyDarkness(delta) > 0.0F) {
                            float y = this.worldRenderer.getSkyDarkness(delta);
                            v = v * (1.0F - y) + v * 0.7F * y;
                            w = w * (1.0F - y) + w * 0.6F * y;
                            x = x * (1.0F - y) + x * 0.6F * y;
                        }

                        if (world.dimension.getType() == DimensionType.THE_END) {
                            v = 0.22F + s * 0.75F;
                            w = 0.28F + t * 0.75F;
                            x = 0.25F + u * 0.75F;
                        }

                        if (i > 0.0F) {
                            float z = 1.0F / v;
                            if (z > 1.0F / w) {
                                z = 1.0F / w;
                            }

                            if (z > 1.0F / x) {
                                z = 1.0F / x;
                            }

                            v = v * (1.0F - i) + v * z * i;
                            w = w * (1.0F - i) + w * z * i;
                            x = x * (1.0F - i) + x * z * i;
                        }

                        if (v > 1.0F) {
                            v = 1.0F;
                        }

                        if (w > 1.0F) {
                            w = 1.0F;
                        }

                        if (x > 1.0F) {
                            x = 1.0F;
                        }

                        float ab = (float)this.client.options.gamma;
                        float bb = 1.0F - v;
                        float cb = 1.0F - w;
                        float db = 1.0F - x;
                        bb = 1.0F - bb * bb * bb * bb;
                        cb = 1.0F - cb * cb * cb * cb;
                        db = 1.0F - db * db * db * db;
                        v = v * (1.0F - ab) + bb * ab;
                        w = w * (1.0F - ab) + cb * ab;
                        x = x * (1.0F - ab) + db * ab;
                        v = v * 0.96F + 0.03F;
                        w = w * 0.96F + 0.03F;
                        x = x * 0.96F + 0.03F;
                        if (v > 1.0F) {
                            v = 1.0F;
                        }

                        if (w > 1.0F) {
                            w = 1.0F;
                        }

                        if (x > 1.0F) {
                            x = 1.0F;
                        }

                        if (v < 0.0F) {
                            v = 0.0F;
                        }

                        if (w < 0.0F) {
                            w = 0.0F;
                        }

                        if (x < 0.0F) {
                            x = 0.0F;
                        }

                        int eb = 255;
                        int fb = (int)(v * 255.0F);
                        int gb = (int)(w * 255.0F);
                        int hb = (int)(x * 255.0F);
                        this.image.setPixelRgba(m, l, 0xFF000000 | hb << 16 | gb << 8 | fb);
                    }
                }

                this.texture.upload();
                this.isDirty = false;
                this.client.getProfiler().pop();
            }
        }
    }
}

