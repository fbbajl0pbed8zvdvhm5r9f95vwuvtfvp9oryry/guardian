package net.minecraft.client.renderer;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class FogRenderer {
    private static final int WATER_FOG_DISTANCE = 96;
    public static final float BIOME_FOG_TRANSITION_TIME = 5000.0F;
    private static float fogRed;
    private static float fogGreen;
    private static float fogBlue;
    private static int targetBiomeFog = -1;
    private static int previousBiomeFog = -1;
    private static long biomeChangedTime = -1L;

    public static void setupColor(Camera activeRenderInfo, float partialTicks, ClientLevel level, int renderDistanceChunks, float bossColorModifier) {
        FogType fogType = activeRenderInfo.getFluidInCamera();
        Entity entity = activeRenderInfo.getEntity();
        if (fogType == FogType.WATER) {
            long l = Util.getMillis();
            int i = level.getBiome(new BlockPos(activeRenderInfo.getPosition())).value().getWaterFogColor();
            if (biomeChangedTime < 0L) {
                targetBiomeFog = i;
                previousBiomeFog = i;
                biomeChangedTime = l;
            }

            int j = targetBiomeFog >> 16 & 0xFF;
            int k = targetBiomeFog >> 8 & 0xFF;
            int m = targetBiomeFog & 0xFF;
            int n = previousBiomeFog >> 16 & 0xFF;
            int o = previousBiomeFog >> 8 & 0xFF;
            int p = previousBiomeFog & 0xFF;
            float f = Mth.clamp((float)(l - biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
            float g = Mth.lerp(f, n, j);
            float h = Mth.lerp(f, o, k);
            float q = Mth.lerp(f, p, m);
            fogRed = g / 255.0F;
            fogGreen = h / 255.0F;
            fogBlue = q / 255.0F;
            if (targetBiomeFog != i) {
                targetBiomeFog = i;
                previousBiomeFog = Mth.floor(g) << 16 | Mth.floor(h) << 8 | Mth.floor(q);
                biomeChangedTime = l;
            }
        } else if (fogType == FogType.LAVA) {
            fogRed = 0.6F;
            fogGreen = 0.1F;
            fogBlue = 0.0F;
            biomeChangedTime = -1L;
        } else if (fogType == FogType.POWDER_SNOW) {
            fogRed = 0.623F;
            fogGreen = 0.734F;
            fogBlue = 0.785F;
            biomeChangedTime = -1L;
            RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
        } else {
            float r = 0.25F + 0.75F * renderDistanceChunks / 32.0F;
            r = 1.0F - (float)Math.pow(r, 0.25);
            Vec3 vec3 = level.getSkyColor(activeRenderInfo.getPosition(), partialTicks);
            float s = (float)vec3.x;
            float t = (float)vec3.y;
            float u = (float)vec3.z;
            float v = Mth.clamp(Mth.cos(level.getTimeOfDay(partialTicks) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeManager biomeManager = level.getBiomeManager();
            Vec3 vec32 = activeRenderInfo.getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
            Vec3 vec33 = CubicSampler.gaussianSampleVec3(
                vec32,
                (x, yx, z) -> level.effects()
                    .getBrightnessDependentFogColor(Vec3.fromRGB24(biomeManager.getNoiseBiomeAtQuart(x, yx, z).value().getFogColor()), v)
            );
            fogRed = (float)vec33.x();
            fogGreen = (float)vec33.y();
            fogBlue = (float)vec33.z();
            if (renderDistanceChunks >= 4) {
                float w = Mth.sin(level.getSunAngle(partialTicks)) > 0.0F ? -1.0F : 1.0F;
                Vector3f vector3f = new Vector3f(w, 0.0F, 0.0F);
                float x = activeRenderInfo.getLookVector().dot(vector3f);
                if (x < 0.0F) {
                    x = 0.0F;
                }

                if (x > 0.0F) {
                    float[] fs = level.effects().getSunriseColor(level.getTimeOfDay(partialTicks), partialTicks);
                    if (fs != null) {
                        x *= fs[3];
                        fogRed = fogRed * (1.0F - x) + fs[0] * x;
                        fogGreen = fogGreen * (1.0F - x) + fs[1] * x;
                        fogBlue = fogBlue * (1.0F - x) + fs[2] * x;
                    }
                }
            }

            fogRed = fogRed + (s - fogRed) * r;
            fogGreen = fogGreen + (t - fogGreen) * r;
            fogBlue = fogBlue + (u - fogBlue) * r;
            float y = level.getRainLevel(partialTicks);
            if (y > 0.0F) {
                float z = 1.0F - y * 0.5F;
                float ab = 1.0F - y * 0.4F;
                fogRed *= z;
                fogGreen *= z;
                fogBlue *= ab;
            }

            float bb = level.getThunderLevel(partialTicks);
            if (bb > 0.0F) {
                float cb = 1.0F - bb * 0.5F;
                fogRed *= cb;
                fogGreen *= cb;
                fogBlue *= cb;
            }

            biomeChangedTime = -1L;
        }

        float db = ((float)activeRenderInfo.getPosition().y - level.getMinBuildHeight()) * level.getLevelData().getClearColorScale();
        if (activeRenderInfo.getEntity() instanceof LivingEntity && ((LivingEntity)activeRenderInfo.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            int eb = ((LivingEntity)activeRenderInfo.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (eb < 20) {
                db = 1.0F - eb / 20.0F;
            } else {
                db = 0.0F;
            }
        }

        if (db < 1.0F && fogType != FogType.LAVA && fogType != FogType.POWDER_SNOW) {
            if (db < 0.0F) {
                db = 0.0F;
            }

            db *= db;
            fogRed *= db;
            fogGreen *= db;
            fogBlue *= db;
        }

        if (bossColorModifier > 0.0F) {
            fogRed = fogRed * (1.0F - bossColorModifier) + fogRed * 0.7F * bossColorModifier;
            fogGreen = fogGreen * (1.0F - bossColorModifier) + fogGreen * 0.6F * bossColorModifier;
            fogBlue = fogBlue * (1.0F - bossColorModifier) + fogBlue * 0.6F * bossColorModifier;
        }

        float fb;
        if (fogType == FogType.WATER) {
            if (entity instanceof LocalPlayer) {
                fb = ((LocalPlayer)entity).getWaterVision();
            } else {
                fb = 1.0F;
            }
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.NIGHT_VISION)) {
            fb = GameRenderer.getNightVisionScale((LivingEntity)entity, partialTicks);
        } else {
            fb = 0.0F;
        }

        if (fogRed != 0.0F && fogGreen != 0.0F && fogBlue != 0.0F) {
            float jb = Math.min(1.0F / fogRed, Math.min(1.0F / fogGreen, 1.0F / fogBlue));
            fogRed = fogRed * (1.0F - fb) + fogRed * jb * fb;
            fogGreen = fogGreen * (1.0F - fb) + fogGreen * jb * fb;
            fogBlue = fogBlue * (1.0F - fb) + fogBlue * jb * fb;
        }

        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }

    public static void setupNoFog() {
        RenderSystem.setShaderFogStart(Float.MAX_VALUE);
    }

    public static void setupFog(Camera activeRenderInfo, FogRenderer.FogMode fogType, float farPlaneDistance, boolean nearFog) {
        FogType fogType2 = activeRenderInfo.getFluidInCamera();
        Entity entity = activeRenderInfo.getEntity();
        FogShape fogShape = FogShape.SPHERE;
        float f;
        float g;
        if (fogType2 == FogType.LAVA) {
            if (entity.isSpectator()) {
                f = -8.0F;
                g = farPlaneDistance * 0.5F;
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
                f = 0.0F;
                g = 3.0F;
            } else {
                f = 0.25F;
                g = 1.0F;
            }
        } else if (fogType2 == FogType.POWDER_SNOW) {
            if (entity.isSpectator()) {
                f = -8.0F;
                g = farPlaneDistance * 0.5F;
            } else {
                f = 0.0F;
                g = 2.0F;
            }
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.BLINDNESS)) {
            int p = ((LivingEntity)entity).getEffect(MobEffects.BLINDNESS).getDuration();
            float q = Mth.lerp(Math.min(1.0F, p / 20.0F), farPlaneDistance, 5.0F);
            if (fogType == FogRenderer.FogMode.FOG_SKY) {
                f = 0.0F;
                g = q * 0.8F;
            } else {
                f = fogType2 == FogType.WATER ? -4.0F : q * 0.25F;
                g = q;
            }
        } else if (fogType2 == FogType.WATER) {
            f = -8.0F;
            g = 96.0F;
            if (entity instanceof LocalPlayer localPlayer) {
                g *= Math.max(0.25F, localPlayer.getWaterVision());
                Holder<Biome> holder = localPlayer.level.getBiome(localPlayer.blockPosition());
                if (Biome.getBiomeCategory(holder) == Biome.BiomeCategory.SWAMP) {
                    g *= 0.85F;
                }
            }

            if (g > farPlaneDistance) {
                g = farPlaneDistance;
                fogShape = FogShape.CYLINDER;
            }
        } else if (nearFog) {
            f = farPlaneDistance * 0.05F;
            g = Math.min(farPlaneDistance, 192.0F) * 0.5F;
        } else if (fogType == FogRenderer.FogMode.FOG_SKY) {
            f = 0.0F;
            g = farPlaneDistance;
            fogShape = FogShape.CYLINDER;
        } else {
            float bb = Mth.clamp(farPlaneDistance / 10.0F, 4.0F, 64.0F);
            f = farPlaneDistance - bb;
            g = farPlaneDistance;
            fogShape = FogShape.CYLINDER;
        }

        RenderSystem.setShaderFogStart(f);
        RenderSystem.setShaderFogEnd(g);
        RenderSystem.setShaderFogShape(fogShape);
    }

    public static void levelFogColor() {
        RenderSystem.setShaderFogColor(fogRed, fogGreen, fogBlue);
    }

    @Environment(EnvType.CLIENT)
    public enum FogMode {
        FOG_SKY,
        FOG_TERRAIN;
    }
}

