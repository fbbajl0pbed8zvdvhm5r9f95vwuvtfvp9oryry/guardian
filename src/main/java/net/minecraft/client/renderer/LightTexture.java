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

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                this.lightPixels.setPixelRGBA(j, i, -1);
            }
        }

        this.lightTexture.upload();
    }

    @Override
    public void close() {
        this.lightTexture.close();
    }

    public void tick() {
        this.blockLightRedFlicker = (float)(this.blockLightRedFlicker + (Math.random() - Math.random()) * Math.random() * Math.random() * 0.1);
        this.blockLightRedFlicker = (float)(this.blockLightRedFlicker * 0.9);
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

    public void updateLightTexture(float partialTicks) {
        if (this.updateLightTexture) {
            this.updateLightTexture = false;
            this.minecraft.getProfiler().push("lightTex");
            ClientLevel clientLevel = this.minecraft.level;
            if (clientLevel != null) {
                float f = clientLevel.getSkyDarken(1.0F);
                float g;
                if (clientLevel.getSkyFlashTime() > 0) {
                    g = 1.0F;
                } else {
                    g = f * 0.95F + 0.05F;
                }

                float i = this.minecraft.player.getWaterVision();
                float j;
                if (this.minecraft.player.hasEffect(MobEffects.NIGHT_VISION)) {
                    j = GameRenderer.getNightVisionScale(this.minecraft.player, partialTicks);
                } else if (i > 0.0F && this.minecraft.player.hasEffect(MobEffects.CONDUIT_POWER)) {
                    j = i;
                } else {
                    j = 0.0F;
                }

                Vector3f vector3f = new Vector3f(f, f, 1.0F);
                vector3f.lerp(new Vector3f(1.0F, 1.0F, 1.0F), 0.35F);
                float m = this.blockLightRedFlicker + 1.5F;
                Vector3f vector3f2 = new Vector3f();

                for (int n = 0; n < 16; n++) {
                    for (int o = 0; o < 16; o++) {
                        float p = this.getBrightness(clientLevel, n) * g;
                        float q = this.getBrightness(clientLevel, o) * m;
                        float r = q;
                        float s = q * ((q * 0.6F + 0.4F) * 0.6F + 0.4F);
                        float t = q * (q * q * 0.6F + 0.4F);
                        vector3f2.set(r, s, t);
                        if (clientLevel.effects().forceBrightLightmap()) {
                            vector3f2.lerp(new Vector3f(0.99F, 1.12F, 1.0F), 0.25F);
                        } else {
                            Vector3f vector3f3 = vector3f.copy();
                            vector3f3.mul(p);
                            vector3f2.add(vector3f3);
                            vector3f2.lerp(new Vector3f(0.75F, 0.75F, 0.75F), 0.04F);
                            if (this.renderer.getDarkenWorldAmount(partialTicks) > 0.0F) {
                                float u = this.renderer.getDarkenWorldAmount(partialTicks);
                                Vector3f vector3f4 = vector3f2.copy();
                                vector3f4.mul(0.7F, 0.6F, 0.6F);
                                vector3f2.lerp(vector3f4, u);
                            }
                        }

                        vector3f2.clamp(0.0F, 1.0F);
                        if (j > 0.0F) {
                            float v = Math.max(vector3f2.x(), Math.max(vector3f2.y(), vector3f2.z()));
                            if (v < 1.0F) {
                                float w = 1.0F / v;
                                Vector3f vector3f5 = vector3f2.copy();
                                vector3f5.mul(w);
                                vector3f2.lerp(vector3f5, j);
                            }
                        }

                        float x = (float)this.minecraft.options.gamma;
                        Vector3f vector3f6 = vector3f2.copy();
                        vector3f6.map(this::notGamma);
                        vector3f2.lerp(vector3f6, x);
                        vector3f2.lerp(new Vector3f(0.75F, 0.75F, 0.75F), 0.04F);
                        vector3f2.clamp(0.0F, 1.0F);
                        vector3f2.mul(255.0F);
                        int y = 255;
                        int z = (int)vector3f2.x();
                        int ab = (int)vector3f2.y();
                        int bb = (int)vector3f2.z();
                        this.lightPixels.setPixelRGBA(o, n, 0xFF000000 | bb << 16 | ab << 8 | z);
                    }
                }

                this.lightTexture.upload();
                this.minecraft.getProfiler().pop();
            }
        }
    }

    private float notGamma(float value) {
        float f = 1.0F - value;
        return 1.0F - f * f * f * f;
    }

    private float getBrightness(Level level, int lightLevel) {
        return level.dimensionType().brightness(lightLevel);
    }

    public static int pack(int blockLight, int skyLight) {
        return blockLight << 4 | skyLight << 20;
    }

    public static int block(int packedLight) {
        return packedLight >> 4 & 65535;
    }

    public static int sky(int packedLight) {
        return packedLight >> 20 & 65535;
    }
}

