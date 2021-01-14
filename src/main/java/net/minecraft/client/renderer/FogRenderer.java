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
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class FogRenderer {
    private static float fogRed;
    private static float fogGreen;
    private static float fogBlue;
    private static int targetBiomeFog = -1;
    private static int previousBiomeFog = -1;
    private static long biomeChangedTime = -1L;

    public static void setupColor(Camera activeRenderInfo, float partialTicks, ClientLevel level, int renderDistanceChunks, float bossColorModifier) {
        FluidState fluidState = activeRenderInfo.getFluidInCamera();
        if (fluidState.is(FluidTags.WATER)) {
            long l = Util.getMillis();
            int i = level.getBiome(new BlockPos(activeRenderInfo.getPosition())).getWaterFogColor();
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
        } else if (fluidState.is(FluidTags.LAVA)) {
            fogRed = 0.6F;
            fogGreen = 0.1F;
            fogBlue = 0.0F;
            biomeChangedTime = -1L;
        } else {
            float r = 0.25F + 0.75F * renderDistanceChunks / 32.0F;
            r = 1.0F - (float)Math.pow(r, 0.25);
            Vec3 vec3 = level.getSkyColor(activeRenderInfo.getBlockPosition(), partialTicks);
            float s = (float)vec3.x;
            float t = (float)vec3.y;
            float u = (float)vec3.z;
            float v = Mth.clamp(Mth.cos(level.getTimeOfDay(partialTicks) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeManager biomeManager = level.getBiomeManager();
            Vec3 vec32 = activeRenderInfo.getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
            Vec3 vec33 = CubicSampler.gaussianSampleVec3(
                vec32, (i, j, k) -> level.effects().getBrightnessDependentFogColor(Vec3.fromRGB24(biomeManager.getNoiseBiomeAtQuart(i, j, k).getFogColor()), v)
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

        double d = activeRenderInfo.getPosition().y * level.getLevelData().getClearColorScale();
        if (activeRenderInfo.getEntity() instanceof LivingEntity && ((LivingEntity)activeRenderInfo.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            int db = ((LivingEntity)activeRenderInfo.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (db < 20) {
                d *= 1.0F - db / 20.0F;
            } else {
                d = 0.0;
            }
        }

        if (d < 1.0 && !fluidState.is(FluidTags.LAVA)) {
            if (d < 0.0) {
                d = 0.0;
            }

            d *= d;
            fogRed = (float)(fogRed * d);
            fogGreen = (float)(fogGreen * d);
            fogBlue = (float)(fogBlue * d);
        }

        if (bossColorModifier > 0.0F) {
            fogRed = fogRed * (1.0F - bossColorModifier) + fogRed * 0.7F * bossColorModifier;
            fogGreen = fogGreen * (1.0F - bossColorModifier) + fogGreen * 0.6F * bossColorModifier;
            fogBlue = fogBlue * (1.0F - bossColorModifier) + fogBlue * 0.6F * bossColorModifier;
        }

        if (fluidState.is(FluidTags.WATER)) {
            float eb = 0.0F;
            if (activeRenderInfo.getEntity() instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)activeRenderInfo.getEntity();
                eb = localPlayer.getWaterVision();
            }

            float fb = Math.min(1.0F / fogRed, Math.min(1.0F / fogGreen, 1.0F / fogBlue));
            fogRed = fogRed * (1.0F - eb) + fogRed * fb * eb;
            fogGreen = fogGreen * (1.0F - eb) + fogGreen * fb * eb;
            fogBlue = fogBlue * (1.0F - eb) + fogBlue * fb * eb;
        } else if (activeRenderInfo.getEntity() instanceof LivingEntity && ((LivingEntity)activeRenderInfo.getEntity()).hasEffect(MobEffects.NIGHT_VISION)) {
            float gb = GameRenderer.getNightVisionScale((LivingEntity)activeRenderInfo.getEntity(), partialTicks);
            float hb = Math.min(1.0F / fogRed, Math.min(1.0F / fogGreen, 1.0F / fogBlue));
            fogRed = fogRed * (1.0F - gb) + fogRed * hb * gb;
            fogGreen = fogGreen * (1.0F - gb) + fogGreen * hb * gb;
            fogBlue = fogBlue * (1.0F - gb) + fogBlue * hb * gb;
        }

        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }

    public static void setupNoFog() {
        RenderSystem.fogDensity(0.0F);
        RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
    }

    public static void setupFog(Camera activeRenderInfo, FogRenderer.FogMode fogType, float farPlaneDistance, boolean nearFog) {
        FluidState fluidState = activeRenderInfo.getFluidInCamera();
        Entity entity = activeRenderInfo.getEntity();
        if (fluidState.is(FluidTags.WATER)) {
            float f = 1.0F;
            f = 0.05F;
            if (entity instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)entity;
                f -= localPlayer.getWaterVision() * localPlayer.getWaterVision() * 0.03F;
                Biome biome = localPlayer.level.getBiome(localPlayer.blockPosition());
                if (biome.getBiomeCategory() == Biome.BiomeCategory.SWAMP) {
                    f += 0.005F;
                }
            }

            RenderSystem.fogDensity(f);
            RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
        } else {
            float g;
            float h;
            if (fluidState.is(FluidTags.LAVA)) {
                if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
                    g = 0.0F;
                    h = 3.0F;
                } else {
                    g = 0.25F;
                    h = 1.0F;
                }
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.BLINDNESS)) {
                int k = ((LivingEntity)entity).getEffect(MobEffects.BLINDNESS).getDuration();
                float l = Mth.lerp(Math.min(1.0F, k / 20.0F), farPlaneDistance, 5.0F);
                if (fogType == FogRenderer.FogMode.FOG_SKY) {
                    g = 0.0F;
                    h = l * 0.8F;
                } else {
                    g = l * 0.25F;
                    h = l;
                }
            } else if (nearFog) {
                g = farPlaneDistance * 0.05F;
                h = Math.min(farPlaneDistance, 192.0F) * 0.5F;
            } else if (fogType == FogRenderer.FogMode.FOG_SKY) {
                g = 0.0F;
                h = farPlaneDistance;
            } else {
                g = farPlaneDistance * 0.75F;
                h = farPlaneDistance;
            }

            RenderSystem.fogStart(g);
            RenderSystem.fogEnd(h);
            RenderSystem.fogMode(GlStateManager.FogMode.LINEAR);
            RenderSystem.setupNvFogDistance();
        }
    }

    public static void levelFogColor() {
        RenderSystem.fog(2918, fogRed, fogGreen, fogBlue, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public enum FogMode {
        FOG_SKY,
        FOG_TERRAIN;
    }
}

