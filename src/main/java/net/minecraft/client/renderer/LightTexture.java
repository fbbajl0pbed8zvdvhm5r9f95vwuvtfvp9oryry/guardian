package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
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
    private float blockLightRedFlicker;
    private final GameRenderer renderer;
    private final Minecraft minecraft;

    public LightTexture(GameRenderer gameRenderer, Minecraft minecraft) {
        this.renderer = gameRenderer;
        this.minecraft = minecraft;
        this.lightTexture = new DynamicTexture(16, 16, false);
        this.lightTextureLocation = this.minecraft.getTextureManager().register("light_map", this.lightTexture);
        this.lightPixels = this.lightTexture.getPixels();

        for(int i = 0; i < 16; ++i) {
            for(int j = 0; j < 16; ++j) {
                this.lightPixels.setPixelRGBA(j, i, -1);
            }
        }

        this.lightTexture.upload();
    }

    public void close() {
        this.lightTexture.close();
    }

    public void tick() {
        this.blockLightRedFlicker = (float)((double)this.blockLightRedFlicker + (Math.random() - Math.random()) * Math.random() * Math.random() * 0.1);
        this.blockLightRedFlicker = (float)((double)this.blockLightRedFlicker * 0.9);
        this.updateLightTexture = true;
    }

    public void turnOffLightLayer() {
        RenderSystem.activeTexture(33986);
        RenderSystem.disableTexture();
        RenderSystem.activeTexture(33984);
    }

    public void turnOnLightLayer() {
        RenderSystem.activeTexture(33986);
        RenderSystem.matrixMode(5890);
        RenderSystem.loadIdentity();
        float f = 0.00390625F;
        RenderSystem.scalef(0.00390625F, 0.00390625F, 0.00390625F);
        RenderSystem.translatef(8.0F, 8.0F, 8.0F);
        RenderSystem.matrixMode(5888);
        this.minecraft.getTextureManager().bind(this.lightTextureLocation);
        RenderSystem.texParameter(3553, 10241, 9729);
        RenderSystem.texParameter(3553, 10240, 9729);
        RenderSystem.texParameter(3553, 10242, 10496);
        RenderSystem.texParameter(3553, 10243, 10496);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableTexture();
        RenderSystem.activeTexture(33984);
    }

    public void updateLightTexture(float f) {
        if (this.updateLightTexture) {
            this.updateLightTexture = false;
            this.minecraft.getProfiler().push("lightTex");
            ClientLevel clientLevel = this.minecraft.level;
            if (clientLevel != null) {
                float g = clientLevel.getSkyDarken(1.0F);
                float i;
                if (clientLevel.getSkyFlashTime() > 0) {
                    i = 1.0F;
                } else {
                    i = g * 0.95F + 0.05F;
                }

                float j = this.minecraft.player.getWaterVision();
                float m;
                if (this.minecraft.player.hasEffect(MobEffects.NIGHT_VISION)) {
                    m = GameRenderer.getNightVisionScale(this.minecraft.player, f);
                } else if (j > 0.0F && this.minecraft.player.hasEffect(MobEffects.CONDUIT_POWER)) {
                    m = j;
                } else {
                    m = 0.0F;
                }

                Vector3f vector3f = new Vector3f(g, g, 1.0F);
                vector3f.lerp(new Vector3f(1.0F, 1.0F, 1.0F), 0.35F);
                float n = this.blockLightRedFlicker + 1.5F;
                Vector3f vector3f2 = new Vector3f();

                for(int o = 0; o < 16; ++o) {
                    for(int p = 0; p < 16; ++p) {
                        float q = this.getBrightness(clientLevel, o) * i;
                        float r = this.getBrightness(clientLevel, p) * n;
                        float t = r * ((r * 0.6F + 0.4F) * 0.6F + 0.4F);
                        float u = r * (r * r * 0.6F + 0.4F);
                        vector3f2.set(r, t, u);
                        float x;
                        Vector3f vector3f5;
                        if (clientLevel.dimensionType() == DimensionType.THE_END) {
                            vector3f2.lerp(new Vector3f(0.99F, 1.12F, 1.0F), 0.25F);
                        } else {
                            Vector3f vector3f3 = vector3f.copy();
                            vector3f3.mul(q);
                            vector3f2.add(vector3f3);
                            vector3f2.lerp(new Vector3f(0.75F, 0.75F, 0.75F), 0.04F);
                            if (this.renderer.getDarkenWorldAmount(f) > 0.0F) {
                                x = this.renderer.getDarkenWorldAmount(f);
                                vector3f5 = vector3f2.copy();
                                vector3f5.mul(0.7F, 0.6F, 0.6F);
                                vector3f2.lerp(vector3f5, x);
                            }
                        }

                        vector3f2.clamp(0.0F, 1.0F);
                        float w;
                        if (m > 0.0F) {
                            w = Math.max(vector3f2.x(), Math.max(vector3f2.y(), vector3f2.z()));
                            if (w < 1.0F) {
                                x = 1.0F / w;
                                vector3f5 = vector3f2.copy();
                                vector3f5.mul(x);
                                vector3f2.lerp(vector3f5, m);
                            }
                        }

                        w = (float)this.minecraft.options.gamma;
                        Vector3f vector3f6 = vector3f2.copy();
                        vector3f6.map(this::notGamma);
                        vector3f2.lerp(vector3f6, w);
                        vector3f2.lerp(new Vector3f(0.75F, 0.75F, 0.75F), 0.04F);
                        vector3f2.clamp(0.0F, 1.0F);
                        vector3f2.mul(255.0F);
                        int z = true;
                        int ab = (int)vector3f2.x();
                        int bb = (int)vector3f2.y();
                        int cb = (int)vector3f2.z();
                        this.lightPixels.setPixelRGBA(p, o, -16777216 | cb << 16 | bb << 8 | ab);
                    }
                }

                this.lightTexture.upload();
                this.minecraft.getProfiler().pop();
            }
        }
    }

    private float notGamma(float f) {
        float g = 1.0F - f;
        return 1.0F - g * g * g * g;
    }

    private float getBrightness(Level level, int i) {
        return level.getDimension().getBrightness(i);
    }

    public static int pack(int i, int j) {
        return i << 4 | j << 20;
    }

    public static int block(int i) {
        return i >> 4 & '\uffff';
    }

    public static int sky(int i) {
        return i >> 20 & '\uffff';
    }
}

