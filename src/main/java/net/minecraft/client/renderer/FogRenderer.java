package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.MemoryTracker;
import com.mojang.blaze3d.systems.RenderSystem;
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
    private static final FloatBuffer BLACK_BUFFER = (FloatBuffer)Util.make(MemoryTracker.createFloatBuffer(16), (floatBuffer) -> {
        floatBuffer.put(0.0F).put(0.0F).put(0.0F).put(1.0F).flip();
    });
    private static final FloatBuffer COLOR_BUFFER = MemoryTracker.createFloatBuffer(16);
    private float fogRed;
    private float fogGreen;
    private float fogBlue;
    private int targetBiomeFog = -1;
    private int previousBiomeFog = -1;
    private long biomeChangedTime = -1L;

    public void setupClearColor(Camera camera, float f, Level level, int i, float g) {
        FluidState fluidState = camera.getFluidInCamera();
        float eb;
        float fb;
        float gb;
        int nb;
        float hb;
        float ob;
        float pb;
        if (fluidState.is(FluidTags.WATER)) {
            long l = Util.getMillis();
            nb = level.getBiome(new BlockPos(camera.getPosition())).getWaterFogColor();
            if (this.biomeChangedTime < 0L) {
                this.targetBiomeFog = nb;
                this.previousBiomeFog = nb;
                this.biomeChangedTime = l;
            }

            int k = this.targetBiomeFog >> 16 & 255;
            int m = this.targetBiomeFog >> 8 & 255;
            int n = this.targetBiomeFog & 255;
            int o = this.previousBiomeFog >> 16 & 255;
            int p = this.previousBiomeFog >> 8 & 255;
            int q = this.previousBiomeFog & 255;
            hb = Mth.clamp((float)(l - this.biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
            float r = Mth.lerp(hb, (float)o, (float)k);
            float s = Mth.lerp(hb, (float)p, (float)m);
            float t = Mth.lerp(hb, (float)q, (float)n);
            eb = r / 255.0F;
            fb = s / 255.0F;
            gb = t / 255.0F;
            if (this.targetBiomeFog != nb) {
                this.targetBiomeFog = nb;
                this.previousBiomeFog = Mth.floor(r) << 16 | Mth.floor(s) << 8 | Mth.floor(t);
                this.biomeChangedTime = l;
            }
        } else if (fluidState.is(FluidTags.LAVA)) {
            eb = 0.6F;
            fb = 0.1F;
            gb = 0.0F;
            this.biomeChangedTime = -1L;
        } else {
            float ab = 0.25F + 0.75F * (float)i / 32.0F;
            ab = 1.0F - (float)Math.pow((double)ab, 0.25);
            Vec3 vec3 = level.getSkyColor(camera.getBlockPosition(), f);
            ob = (float)vec3.x;
            pb = (float)vec3.y;
            float db = (float)vec3.z;
            Vec3 vec32 = level.getFogColor(f);
            eb = (float)vec32.x;
            fb = (float)vec32.y;
            gb = (float)vec32.z;
            if (i >= 4) {
                double d = Mth.sin(level.getSunAngle(f)) > 0.0F ? -1.0 : 1.0;
                Vec3 vec33 = new Vec3(d, 0.0, 0.0);
                hb = (float)camera.getLookVector().dot(vec33);
                if (hb < 0.0F) {
                    hb = 0.0F;
                }

                if (hb > 0.0F) {
                    float[] fs = level.dimension.getSunriseColor(level.getTimeOfDay(f), f);
                    if (fs != null) {
                        hb *= fs[3];
                        eb = eb * (1.0F - hb) + fs[0] * hb;
                        fb = fb * (1.0F - hb) + fs[1] * hb;
                        gb = gb * (1.0F - hb) + fs[2] * hb;
                    }
                }
            }

            eb += (ob - eb) * ab;
            fb += (pb - fb) * ab;
            gb += (db - gb) * ab;
            float ib = level.getRainLevel(f);
            float lb;
            float mb;
            if (ib > 0.0F) {
                lb = 1.0F - ib * 0.5F;
                mb = 1.0F - ib * 0.4F;
                eb *= lb;
                fb *= lb;
                gb *= mb;
            }

            lb = level.getThunderLevel(f);
            if (lb > 0.0F) {
                mb = 1.0F - lb * 0.5F;
                eb *= mb;
                fb *= mb;
                gb *= mb;
            }

            this.biomeChangedTime = -1L;
        }

        double e = camera.getPosition().y * level.dimension.getClearColorScale();
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            nb = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (nb < 20) {
                e *= (double)(1.0F - (float)nb / 20.0F);
            } else {
                e = 0.0;
            }
        }

        if (e < 1.0) {
            if (e < 0.0) {
                e = 0.0;
            }

            e *= e;
            eb = (float)((double)eb * e);
            fb = (float)((double)fb * e);
            gb = (float)((double)gb * e);
        }

        if (g > 0.0F) {
            eb = eb * (1.0F - g) + eb * 0.7F * g;
            fb = fb * (1.0F - g) + fb * 0.6F * g;
            gb = gb * (1.0F - g) + gb * 0.6F * g;
        }

        if (fluidState.is(FluidTags.WATER)) {
            ob = 0.0F;
            if (camera.getEntity() instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)camera.getEntity();
                ob = localPlayer.getWaterVision();
            }

            pb = Math.min(1.0F / eb, Math.min(1.0F / fb, 1.0F / gb));
            eb = eb * (1.0F - ob) + eb * pb * ob;
            fb = fb * (1.0F - ob) + fb * pb * ob;
            gb = gb * (1.0F - ob) + gb * pb * ob;
        } else if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.NIGHT_VISION)) {
            ob = GameRenderer.getNightVisionScale((LivingEntity)camera.getEntity(), f);
            pb = Math.min(1.0F / eb, Math.min(1.0F / fb, 1.0F / gb));
            eb = eb * (1.0F - ob) + eb * pb * ob;
            fb = fb * (1.0F - ob) + fb * pb * ob;
            gb = gb * (1.0F - ob) + gb * pb * ob;
        }

        RenderSystem.clearColor(eb, fb, gb, 0.0F);
        if (this.fogRed != eb || this.fogGreen != fb || this.fogBlue != gb) {
            COLOR_BUFFER.clear();
            COLOR_BUFFER.put(eb).put(fb).put(gb).put(1.0F);
            COLOR_BUFFER.flip();
            this.fogRed = eb;
            this.fogGreen = fb;
            this.fogBlue = gb;
        }

    }

    public static void setupFog(Camera camera, FogMode fogMode, float f, boolean bl) {
        resetFogColor(false);
        RenderSystem.normal3f(0.0F, -1.0F, 0.0F);
        RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        FluidState fluidState = camera.getFluidInCamera();
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            float g = 5.0F;
            int i = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (i < 20) {
                g = Mth.lerp(1.0F - (float)i / 20.0F, 5.0F, f);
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
    public static enum FogMode {
        FOG_SKY,
        FOG_TERRAIN;
    }
}

