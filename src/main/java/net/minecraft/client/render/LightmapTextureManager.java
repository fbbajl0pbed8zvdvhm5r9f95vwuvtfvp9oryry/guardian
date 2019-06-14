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
    private final NativeImageBackedTexture field_4138;
    private final NativeImage image;
    private final Identifier textureIdentifier;
    private boolean isDirty;
    private float prevFlicker;
    private float flicker;
    private final GameRenderer worldRenderer;
    private final MinecraftClient client;

    public LightmapTextureManager(GameRenderer gameRenderer) {
        this.worldRenderer = gameRenderer;
        this.client = gameRenderer.getClient();
        this.field_4138 = new NativeImageBackedTexture(16, 16, false);
        this.textureIdentifier = this.client.method_1531().registerDynamicTexture("light_map", this.field_4138);
        this.image = this.field_4138.getImage();
    }

    @Override
    public void close() {
        this.field_4138.close();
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
        this.client.method_1531().bindTexture(this.textureIdentifier);
        GlStateManager.texParameter(3553, 10241, 9729);
        GlStateManager.texParameter(3553, 10240, 9729);
        GlStateManager.texParameter(3553, 10242, 10496);
        GlStateManager.texParameter(3553, 10243, 10496);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableTexture();
        GlStateManager.activeTexture(GLX.GL_TEXTURE0);
    }

    public void update(float f) {
        if (this.isDirty) {
            this.client.getProfiler().push("lightTex");
            World world = this.client.field_1687;
            if (world != null) {
                float g = world.getAmbientLight(1.0F);
                float h = g * 0.95F + 0.05F;
                float i = this.client.field_1724.method_3140();
                float j;
                if (this.client.field_1724.hasStatusEffect(StatusEffects.field_5925)) {
                    j = this.worldRenderer.getNightVisionStrength(this.client.field_1724, f);
                } else if (i > 0.0F && this.client.field_1724.hasStatusEffect(StatusEffects.field_5927)) {
                    j = i;
                } else {
                    j = 0.0F;
                }

                for (int m = 0; m < 16; m++) {
                    for (int n = 0; n < 16; n++) {
                        float o = world.field_9247.getLightLevelToBrightness()[m] * h;
                        float p = world.field_9247.getLightLevelToBrightness()[n] * (this.prevFlicker * 0.1F + 1.5F);
                        if (world.getTicksSinceLightning() > 0) {
                            o = world.field_9247.getLightLevelToBrightness()[m];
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
                        if (this.worldRenderer.getSkyDarkness(f) > 0.0F) {
                            float z = this.worldRenderer.getSkyDarkness(f);
                            w = w * (1.0F - z) + w * 0.7F * z;
                            x = x * (1.0F - z) + x * 0.6F * z;
                            y = y * (1.0F - z) + y * 0.6F * z;
                        }

                        if (world.field_9247.method_12460() == DimensionType.field_13078) {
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

                        float bb = (float)this.client.field_1690.gamma;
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
                        this.image.setPixelRGBA(n, m, 0xFF000000 | ib << 16 | hb << 8 | gb);
                    }
                }

                this.field_4138.upload();
                this.isDirty = false;
                this.client.getProfiler().pop();
            }
        }
    }
}

