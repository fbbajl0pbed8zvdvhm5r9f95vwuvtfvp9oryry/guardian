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
import net.minecraft.tags.BiomeTags;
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

    public static void setupColor(Camera camera, float f, ClientLevel clientLevel, int i, float g) {
        FogType fogType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        if (fogType == FogType.WATER) {
            long l = Util.getMillis();
            int j = clientLevel.getBiome(new BlockPos(camera.getPosition())).value().getWaterFogColor();
            if (biomeChangedTime < 0L) {
                targetBiomeFog = j;
                previousBiomeFog = j;
                biomeChangedTime = l;
            }

            int k = targetBiomeFog >> 16 & 0xFF;
            int m = targetBiomeFog >> 8 & 0xFF;
            int n = targetBiomeFog & 0xFF;
            int o = previousBiomeFog >> 16 & 0xFF;
            int p = previousBiomeFog >> 8 & 0xFF;
            int q = previousBiomeFog & 0xFF;
            float h = Mth.clamp((float)(l - biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
            float r = Mth.lerp(h, o, k);
            float s = Mth.lerp(h, p, m);
            float t = Mth.lerp(h, q, n);
            fogRed = r / 255.0F;
            fogGreen = s / 255.0F;
            fogBlue = t / 255.0F;
            if (targetBiomeFog != j) {
                targetBiomeFog = j;
                previousBiomeFog = Mth.floor(r) << 16 | Mth.floor(s) << 8 | Mth.floor(t);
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
            float u = 0.25F + 0.75F * i / 32.0F;
            u = 1.0F - (float)Math.pow(u, 0.25);
            Vec3 vec3 = clientLevel.getSkyColor(camera.getPosition(), f);
            float v = (float)vec3.x;
            float w = (float)vec3.y;
            float x = (float)vec3.z;
            float y = Mth.clamp(Mth.cos(clientLevel.getTimeOfDay(f) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeManager biomeManager = clientLevel.getBiomeManager();
            Vec3 vec32 = camera.getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
            Vec3 vec33 = CubicSampler.gaussianSampleVec3(
                vec32,
                (ix, jx, k) -> clientLevel.effects()
                    .getBrightnessDependentFogColor(Vec3.fromRGB24(biomeManager.getNoiseBiomeAtQuart(ix, jx, k).value().getFogColor()), y)
            );
            fogRed = (float)vec33.x();
            fogGreen = (float)vec33.y();
            fogBlue = (float)vec33.z();
            if (i >= 4) {
                float z = Mth.sin(clientLevel.getSunAngle(f)) > 0.0F ? -1.0F : 1.0F;
                Vector3f vector3f = new Vector3f(z, 0.0F, 0.0F);
                float ab = camera.getLookVector().dot(vector3f);
                if (ab < 0.0F) {
                    ab = 0.0F;
                }

                if (ab > 0.0F) {
                    float[] fs = clientLevel.effects().getSunriseColor(clientLevel.getTimeOfDay(f), f);
                    if (fs != null) {
                        ab *= fs[3];
                        fogRed = fogRed * (1.0F - ab) + fs[0] * ab;
                        fogGreen = fogGreen * (1.0F - ab) + fs[1] * ab;
                        fogBlue = fogBlue * (1.0F - ab) + fs[2] * ab;
                    }
                }
            }

            fogRed = fogRed + (v - fogRed) * u;
            fogGreen = fogGreen + (w - fogGreen) * u;
            fogBlue = fogBlue + (x - fogBlue) * u;
            float bb = clientLevel.getRainLevel(f);
            if (bb > 0.0F) {
                float cb = 1.0F - bb * 0.5F;
                float db = 1.0F - bb * 0.4F;
                fogRed *= cb;
                fogGreen *= cb;
                fogBlue *= db;
            }

            float eb = clientLevel.getThunderLevel(f);
            if (eb > 0.0F) {
                float fb = 1.0F - eb * 0.5F;
                fogRed *= fb;
                fogGreen *= fb;
                fogBlue *= fb;
            }

            biomeChangedTime = -1L;
        }

        float gb = ((float)camera.getPosition().y - clientLevel.getMinBuildHeight()) * clientLevel.getLevelData().getClearColorScale();
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            int hb = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (hb < 20) {
                gb = 1.0F - hb / 20.0F;
            } else {
                gb = 0.0F;
            }
        }

        if (gb < 1.0F && fogType != FogType.LAVA && fogType != FogType.POWDER_SNOW) {
            if (gb < 0.0F) {
                gb = 0.0F;
            }

            gb *= gb;
            fogRed *= gb;
            fogGreen *= gb;
            fogBlue *= gb;
        }

        if (g > 0.0F) {
            fogRed = fogRed * (1.0F - g) + fogRed * 0.7F * g;
            fogGreen = fogGreen * (1.0F - g) + fogGreen * 0.6F * g;
            fogBlue = fogBlue * (1.0F - g) + fogBlue * 0.6F * g;
        }

        float ib;
        if (fogType == FogType.WATER) {
            if (entity instanceof LocalPlayer) {
                ib = ((LocalPlayer)entity).getWaterVision();
            } else {
                ib = 1.0F;
            }
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.NIGHT_VISION)) {
            ib = GameRenderer.getNightVisionScale((LivingEntity)entity, f);
        } else {
            ib = 0.0F;
        }

        if (fogRed != 0.0F && fogGreen != 0.0F && fogBlue != 0.0F) {
            float mb = Math.min(1.0F / fogRed, Math.min(1.0F / fogGreen, 1.0F / fogBlue));
            fogRed = fogRed * (1.0F - ib) + fogRed * mb * ib;
            fogGreen = fogGreen * (1.0F - ib) + fogGreen * mb * ib;
            fogBlue = fogBlue * (1.0F - ib) + fogBlue * mb * ib;
        }

        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }

    public static void setupNoFog() {
        RenderSystem.setShaderFogStart(Float.MAX_VALUE);
    }

    public static void setupFog(Camera camera, FogRenderer.FogMode fogMode, float f, boolean bl) {
        FogType fogType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        FogShape fogShape = FogShape.SPHERE;
        float g;
        float h;
        if (fogType == FogType.LAVA) {
            if (entity.isSpectator()) {
                g = -8.0F;
                h = f * 0.5F;
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
                g = 0.0F;
                h = 3.0F;
            } else {
                g = 0.25F;
                h = 1.0F;
            }
        } else if (fogType == FogType.POWDER_SNOW) {
            if (entity.isSpectator()) {
                g = -8.0F;
                h = f * 0.5F;
            } else {
                g = 0.0F;
                h = 2.0F;
            }
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.BLINDNESS)) {
            int q = ((LivingEntity)entity).getEffect(MobEffects.BLINDNESS).getDuration();
            float r = Mth.lerp(Math.min(1.0F, q / 20.0F), f, 5.0F);
            if (fogMode == FogRenderer.FogMode.FOG_SKY) {
                g = 0.0F;
                h = r * 0.8F;
            } else {
                g = fogType == FogType.WATER ? -4.0F : r * 0.25F;
                h = r;
            }
        } else if (fogType == FogType.WATER) {
            g = -8.0F;
            h = 96.0F;
            if (entity instanceof LocalPlayer localPlayer) {
                h *= Math.max(0.25F, localPlayer.getWaterVision());
                Holder<Biome> holder = localPlayer.level.getBiome(localPlayer.blockPosition());
                if (holder.is(BiomeTags.HAS_CLOSER_WATER_FOG)) {
                    h *= 0.85F;
                }
            }

            if (h > f) {
                h = f;
                fogShape = FogShape.CYLINDER;
            }
        } else if (bl) {
            g = f * 0.05F;
            h = Math.min(f, 192.0F) * 0.5F;
        } else if (fogMode == FogRenderer.FogMode.FOG_SKY) {
            g = 0.0F;
            h = f;
            fogShape = FogShape.CYLINDER;
        } else {
            float cb = Mth.clamp(f / 10.0F, 4.0F, 64.0F);
            g = f - cb;
            h = f;
            fogShape = FogShape.CYLINDER;
        }

        RenderSystem.setShaderFogStart(g);
        RenderSystem.setShaderFogEnd(h);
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

