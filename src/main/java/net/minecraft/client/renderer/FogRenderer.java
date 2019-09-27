package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class FogRenderer {
    private static final FloatBuffer BLACK_BUFFER = Util.make(
        MemoryTracker.createFloatBuffer(16), floatBuffer -> ((Buffer)floatBuffer.put(0.0F).put(0.0F).put(0.0F).put(1.0F)).flip()
    );
    private static final FloatBuffer COLOR_BUFFER = MemoryTracker.createFloatBuffer(16);
    private float fogRed;
    private float fogGreen;
    private float fogBlue;
    private int targetBiomeFog = -1;
    private int previousBiomeFog = -1;
    private long biomeChangedTime = -1L;

    public void setupClearColor(Camera camera, float f, Level level, int i, float g) {
        FluidState fluidState = camera.getFluidInCamera();
        float u;
        float v;
        float w;
        if (fluidState.is(FluidTags.WATER)) {
            long l = Util.getMillis();
            int j = level.getBiome(new BlockPos(camera.getPosition())).getWaterFogColor();
            if (this.biomeChangedTime < 0L) {
                this.targetBiomeFog = j;
                this.previousBiomeFog = j;
                this.biomeChangedTime = l;
            }

            int k = this.targetBiomeFog >> 16 & 0xFF;
            int m = this.targetBiomeFog >> 8 & 0xFF;
            int n = this.targetBiomeFog & 0xFF;
            int o = this.previousBiomeFog >> 16 & 0xFF;
            int p = this.previousBiomeFog >> 8 & 0xFF;
            int q = this.previousBiomeFog & 0xFF;
            float h = Mth.clamp((float)(l - this.biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
            float r = Mth.lerp(h, o, k);
            float s = Mth.lerp(h, p, m);
            float t = Mth.lerp(h, q, n);
            u = r / 255.0F;
            v = s / 255.0F;
            w = t / 255.0F;
            if (this.targetBiomeFog != j) {
                this.targetBiomeFog = j;
                this.previousBiomeFog = Mth.floor(r) << 16 | Mth.floor(s) << 8 | Mth.floor(t);
                this.biomeChangedTime = l;
            }
        } else if (fluidState.is(FluidTags.LAVA)) {
            u = 0.6F;
            v = 0.1F;
            w = 0.0F;
            this.biomeChangedTime = -1L;
        } else {
            float ab = 0.25F + 0.75F * i / 32.0F;
            ab = 1.0F - (float)Math.pow(ab, 0.25);
            Vec3 vec3 = level.getSkyColor(camera.getBlockPosition(), f);
            float bb = (float)vec3.x;
            float cb = (float)vec3.y;
            float db = (float)vec3.z;
            Vec3 vec32 = level.getFogColor(f);
            u = (float)vec32.x;
            v = (float)vec32.y;
            w = (float)vec32.z;
            if (i >= 4) {
                double d = Mth.sin(level.getSunAngle(f)) > 0.0F ? -1.0 : 1.0;
                Vec3 vec33 = new Vec3(d, 0.0, 0.0);
                float hb = (float)camera.getLookVector().dot(vec33);
                if (hb < 0.0F) {
                    hb = 0.0F;
                }

                if (hb > 0.0F) {
                    float[] fs = level.dimension.getSunriseColor(level.getTimeOfDay(f), f);
                    if (fs != null) {
                        hb *= fs[3];
                        u = u * (1.0F - hb) + fs[0] * hb;
                        v = v * (1.0F - hb) + fs[1] * hb;
                        w = w * (1.0F - hb) + fs[2] * hb;
                    }
                }
            }

            u += (bb - u) * ab;
            v += (cb - v) * ab;
            w += (db - w) * ab;
            float ib = level.getRainLevel(f);
            if (ib > 0.0F) {
                float jb = 1.0F - ib * 0.5F;
                float kb = 1.0F - ib * 0.4F;
                u *= jb;
                v *= jb;
                w *= kb;
            }

            float lb = level.getThunderLevel(f);
            if (lb > 0.0F) {
                float mb = 1.0F - lb * 0.5F;
                u *= mb;
                v *= mb;
                w *= mb;
            }

            this.biomeChangedTime = -1L;
        }

        double e = camera.getPosition().y * level.dimension.getClearColorScale();
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            int nb = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (nb < 20) {
                e *= 1.0F - nb / 20.0F;
            } else {
                e = 0.0;
            }
        }

        if (e < 1.0) {
            if (e < 0.0) {
                e = 0.0;
            }

            e *= e;
            u = (float)(u * e);
            v = (float)(v * e);
            w = (float)(w * e);
        }

        if (g > 0.0F) {
            u = u * (1.0F - g) + u * 0.7F * g;
            v = v * (1.0F - g) + v * 0.6F * g;
            w = w * (1.0F - g) + w * 0.6F * g;
        }

        if (fluidState.is(FluidTags.WATER)) {
            float ob = 0.0F;
            if (camera.getEntity() instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)camera.getEntity();
                ob = localPlayer.getWaterVision();
            }

            float pb = Math.min(1.0F / u, Math.min(1.0F / v, 1.0F / w));
            u = u * (1.0F - ob) + u * pb * ob;
            v = v * (1.0F - ob) + v * pb * ob;
            w = w * (1.0F - ob) + w * pb * ob;
        } else if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.NIGHT_VISION)) {
            float qb = GameRenderer.getNightVisionScale((LivingEntity)camera.getEntity(), f);
            float rb = Math.min(1.0F / u, Math.min(1.0F / v, 1.0F / w));
            u = u * (1.0F - qb) + u * rb * qb;
            v = v * (1.0F - qb) + v * rb * qb;
            w = w * (1.0F - qb) + w * rb * qb;
        }

        RenderSystem.clearColor(u, v, w, 0.0F);
        if (this.fogRed != u || this.fogGreen != v || this.fogBlue != w) {
            ((Buffer)COLOR_BUFFER).clear();
            COLOR_BUFFER.put(u).put(v).put(w).put(1.0F);
            ((Buffer)COLOR_BUFFER).flip();
            this.fogRed = u;
            this.fogGreen = v;
            this.fogBlue = w;
        }
    }

    public static void setupFog(Camera camera, FogRenderer.FogMode fogMode, float f, boolean bl) {
        resetFogColor(false);
        RenderSystem.normal3f(0.0F, -1.0F, 0.0F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        FluidState fluidState = camera.getFluidInCamera();
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            float g = 5.0F;
            int i = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (i < 20) {
                g = Mth.lerp(1.0F - i / 20.0F, 5.0F, f);
            }

            RenderSystem.fogMode(GlStateManager.FogMode.LINEAR);
            if (fogMode == FogRenderer.FogMode.FOG_SKY) {
                RenderSystem.fogStart(0.0F);
                RenderSystem.fogEnd(g * 0.8F);
            } else {
                RenderSystem.fogStart(g * 0.25F);
                RenderSystem.fogEnd(g);
            }

            RenderSystem.setupNvFogDistance();
        } else if (fluidState.is(FluidTags.WATER)) {
            RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
            if (camera.getEntity() instanceof LivingEntity) {
                if (camera.getEntity() instanceof LocalPlayer) {
                    LocalPlayer localPlayer = (LocalPlayer)camera.getEntity();
                    float h = 0.05F - localPlayer.getWaterVision() * localPlayer.getWaterVision() * 0.03F;
                    Biome biome = localPlayer.level.getBiome(new BlockPos(localPlayer));
                    if (biome == Biomes.SWAMP || biome == Biomes.SWAMP_HILLS) {
                        h += 0.005F;
                    }

                    RenderSystem.fogDensity(h);
                } else {
                    RenderSystem.fogDensity(0.05F);
                }
            } else {
                RenderSystem.fogDensity(0.1F);
            }
        } else if (fluidState.is(FluidTags.LAVA)) {
            RenderSystem.fogMode(GlStateManager.FogMode.EXP);
            RenderSystem.fogDensity(2.0F);
        } else {
            RenderSystem.fogMode(GlStateManager.FogMode.LINEAR);
            if (fogMode == FogRenderer.FogMode.FOG_SKY) {
                RenderSystem.fogStart(0.0F);
                RenderSystem.fogEnd(f);
            } else {
                RenderSystem.fogStart(f * 0.75F);
                RenderSystem.fogEnd(f);
            }

            RenderSystem.setupNvFogDistance();
            if (bl) {
                RenderSystem.fogStart(f * 0.05F);
                RenderSystem.fogEnd(Math.min(f, 192.0F) * 0.5F);
            }
        }

        RenderSystem.enableFog();
        RenderSystem.colorMaterial(1028, 4608);
    }

    public static void resetFogColor(boolean bl) {
        RenderSystem.fog(2918, bl ? BLACK_BUFFER : COLOR_BUFFER);
    }

    @Environment(EnvType.CLIENT)
    public enum FogMode {
        FOG_SKY,
        FOG_TERRAIN;
    }
}

