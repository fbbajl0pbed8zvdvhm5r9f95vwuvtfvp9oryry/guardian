package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class FogRenderer {
    private static float fogRed;
    private static float fogGreen;
    private static float fogBlue;
    private static int targetBiomeFog = -1;
    private static int previousBiomeFog = -1;
    private static long biomeChangedTime = -1L;

    public static void setupColor(Camera camera, float f, ClientLevel clientLevel, int i, float g) {
        FluidState fluidState = camera.getFluidInCamera();
        int hb;
        int n;
        float fb;
        float bb;
        float ib;
        float jb;
        if (fluidState.is(FluidTags.WATER)) {
            long l = Util.getMillis();
            hb = clientLevel.getBiome(new BlockPos(camera.getPosition())).getWaterFogColor();
            if (biomeChangedTime < 0L) {
                targetBiomeFog = hb;
                previousBiomeFog = hb;
                biomeChangedTime = l;
            }

            int k = targetBiomeFog >> 16 & 255;
            int m = targetBiomeFog >> 8 & 255;
            n = targetBiomeFog & 255;
            int o = previousBiomeFog >> 16 & 255;
            int p = previousBiomeFog >> 8 & 255;
            int q = previousBiomeFog & 255;
            fb = Mth.clamp((float)(l - biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
            bb = Mth.lerp(fb, (float)o, (float)k);
            float s = Mth.lerp(fb, (float)p, (float)m);
            float t = Mth.lerp(fb, (float)q, (float)n);
            fogRed = bb / 255.0F;
            fogGreen = s / 255.0F;
            fogBlue = t / 255.0F;
            if (targetBiomeFog != hb) {
                targetBiomeFog = hb;
                previousBiomeFog = Mth.floor(bb) << 16 | Mth.floor(s) << 8 | Mth.floor(t);
                biomeChangedTime = l;
            }
        } else if (fluidState.is(FluidTags.LAVA)) {
            fogRed = 0.6F;
            fogGreen = 0.1F;
            fogBlue = 0.0F;
            biomeChangedTime = -1L;
        } else {
            float u = 0.25F + 0.75F * (float)i / 32.0F;
            u = 1.0F - (float)Math.pow((double)u, 0.25);
            Vec3 vec3 = clientLevel.getSkyColor(camera.getBlockPosition(), f);
            ib = (float)vec3.x;
            jb = (float)vec3.y;
            float x = (float)vec3.z;
            n = clientLevel.getBiome(camera.getBlockPosition()).getFogColor();
            float z = Mth.cos(clientLevel.getTimeOfDay(f) * 6.2831855F) * 2.0F + 0.5F;
            Vec3 vec32 = clientLevel.getDimension().getBrightnessDependentFogColor(n, Mth.clamp(z, 0.0F, 1.0F));
            fogRed = (float)vec32.x;
            fogGreen = (float)vec32.y;
            fogBlue = (float)vec32.z;
            float cb;
            if (i >= 4) {
                cb = Mth.sin(clientLevel.getSunAngle(f)) > 0.0F ? -1.0F : 1.0F;
                Vector3f vector3f = new Vector3f(cb, 0.0F, 0.0F);
                bb = camera.getLookVector().dot(vector3f);
                if (bb < 0.0F) {
                    bb = 0.0F;
                }

                if (bb > 0.0F) {
                    float[] fs = clientLevel.dimension.getSunriseColor(clientLevel.getTimeOfDay(f), f);
                    if (fs != null) {
                        bb *= fs[3];
                        fogRed = fogRed * (1.0F - bb) + fs[0] * bb;
                        fogGreen = fogGreen * (1.0F - bb) + fs[1] * bb;
                        fogBlue = fogBlue * (1.0F - bb) + fs[2] * bb;
                    }
                }
            }

            fogRed += (ib - fogRed) * u;
            fogGreen += (jb - fogGreen) * u;
            fogBlue += (x - fogBlue) * u;
            cb = clientLevel.getRainLevel(f);
            if (cb > 0.0F) {
                fb = 1.0F - cb * 0.5F;
                bb = 1.0F - cb * 0.4F;
                fogRed *= fb;
                fogGreen *= fb;
                fogBlue *= bb;
            }

            fb = clientLevel.getThunderLevel(f);
            if (fb > 0.0F) {
                bb = 1.0F - fb * 0.5F;
                fogRed *= bb;
                fogGreen *= bb;
                fogBlue *= bb;
            }

            biomeChangedTime = -1L;
        }

        double d = camera.getPosition().y * clientLevel.dimension.getClearColorScale();
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            hb = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (hb < 20) {
                d *= (double)(1.0F - (float)hb / 20.0F);
            } else {
                d = 0.0;
            }
        }

        if (d < 1.0) {
            if (d < 0.0) {
                d = 0.0;
            }

            d *= d;
            fogRed = (float)((double)fogRed * d);
            fogGreen = (float)((double)fogGreen * d);
            fogBlue = (float)((double)fogBlue * d);
        }

        if (g > 0.0F) {
            fogRed = fogRed * (1.0F - g) + fogRed * 0.7F * g;
            fogGreen = fogGreen * (1.0F - g) + fogGreen * 0.6F * g;
            fogBlue = fogBlue * (1.0F - g) + fogBlue * 0.6F * g;
        }

        if (fluidState.is(FluidTags.WATER)) {
            ib = 0.0F;
            if (camera.getEntity() instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)camera.getEntity();
                ib = localPlayer.getWaterVision();
            }

            jb = Math.min(1.0F / fogRed, Math.min(1.0F / fogGreen, 1.0F / fogBlue));
            fogRed = fogRed * (1.0F - ib) + fogRed * jb * ib;
            fogGreen = fogGreen * (1.0F - ib) + fogGreen * jb * ib;
            fogBlue = fogBlue * (1.0F - ib) + fogBlue * jb * ib;
        } else if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.NIGHT_VISION)) {
            ib = GameRenderer.getNightVisionScale((LivingEntity)camera.getEntity(), f);
            jb = Math.min(1.0F / fogRed, Math.min(1.0F / fogGreen, 1.0F / fogBlue));
            fogRed = fogRed * (1.0F - ib) + fogRed * jb * ib;
            fogGreen = fogGreen * (1.0F - ib) + fogGreen * jb * ib;
            fogBlue = fogBlue * (1.0F - ib) + fogBlue * jb * ib;
        }

        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }

    public static void setupNoFog() {
        RenderSystem.fogDensity(0.0F);
        RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
    }

    public static void setupFog(Camera camera, FogMode fogMode, float f, boolean bl) {
        FluidState fluidState = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        boolean bl2 = fluidState.getType() != Fluids.EMPTY;
        float g;
        if (bl2) {
            g = 1.0F;
            if (fluidState.is(FluidTags.WATER)) {
                g = 0.05F;
                if (entity instanceof LocalPlayer) {
                    LocalPlayer localPlayer = (LocalPlayer)entity;
                    g -= localPlayer.getWaterVision() * localPlayer.getWaterVision() * 0.03F;
                    Biome biome = localPlayer.level.getBiome(new BlockPos(localPlayer));
                    if (biome == Biomes.SWAMP || biome == Biomes.SWAMP_HILLS) {
                        g += 0.005F;
                    }
                }
            } else if (fluidState.is(FluidTags.LAVA)) {
                g = 2.0F;
            }

            RenderSystem.fogDensity(g);
            RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
        } else {
            float s;
            if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.BLINDNESS)) {
                int i = ((LivingEntity)entity).getEffect(MobEffects.BLINDNESS).getDuration();
                float h = Mth.lerp(Math.min(1.0F, (float)i / 20.0F), f, 5.0F);
                if (fogMode == FogRenderer.FogMode.FOG_SKY) {
                    g = 0.0F;
                    s = h * 0.8F;
                } else {
                    g = h * 0.25F;
                    s = h;
                }
            } else if (bl) {
                g = f * 0.05F;
                s = Math.min(f, 192.0F) * 0.5F;
            } else if (fogMode == FogRenderer.FogMode.FOG_SKY) {
                g = 0.0F;
                s = f;
            } else {
                g = f * 0.75F;
                s = f;
            }

            RenderSystem.fogStart(g);
            RenderSystem.fogEnd(s);
            RenderSystem.fogMode(GlStateManager.FogMode.LINEAR);
            RenderSystem.setupNvFogDistance();
        }

    }

    public static void levelFogColor() {
        RenderSystem.fog(2918, fogRed, fogGreen, fogBlue, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public static enum FogMode {
        FOG_SKY,
        FOG_TERRAIN;
    }
}

