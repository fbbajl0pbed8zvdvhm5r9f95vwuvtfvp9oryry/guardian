package net.minecraft.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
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
            int j = clientLevel.getBiome(new BlockPos(camera.getPosition())).getWaterFogColor();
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
                    .getBrightnessDependentFogColor(Vec3.fromRGB24(biomeManager.getNoiseBiomeAtQuart(ix, jx, k).getFogColor()), y)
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

        double d = (camera.getPosition().y - clientLevel.getMinBuildHeight()) * clientLevel.getLevelData().getClearColorScale();
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            int gb = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (gb < 20) {
                d *= 1.0F - gb / 20.0F;
            } else {
                d = 0.0;
            }
        }

        if (d < 1.0 && fogType != FogType.LAVA) {
            if (d < 0.0) {
                d = 0.0;
            }

            d *= d;
            fogRed = (float)(fogRed * d);
            fogGreen = (float)(fogGreen * d);
            fogBlue = (float)(fogBlue * d);
        }

        if (g > 0.0F) {
            fogRed = fogRed * (1.0F - g) + fogRed * 0.7F * g;
            fogGreen = fogGreen * (1.0F - g) + fogGreen * 0.6F * g;
            fogBlue = fogBlue * (1.0F - g) + fogBlue * 0.6F * g;
        }

        if (fogType == FogType.WATER) {
            float hb = 0.0F;
            if (entity instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)entity;
                hb = localPlayer.getWaterVision();
            }

            float ib = Math.min(1.0F / fogRed, Math.min(1.0F / fogGreen, 1.0F / fogBlue));
            fogRed = fogRed * (1.0F - hb) + fogRed * ib * hb;
            fogGreen = fogGreen * (1.0F - hb) + fogGreen * ib * hb;
            fogBlue = fogBlue * (1.0F - hb) + fogBlue * ib * hb;
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.NIGHT_VISION)) {
            float jb = GameRenderer.getNightVisionScale((LivingEntity)entity, f);
            float kb = Math.min(1.0F / fogRed, Math.min(1.0F / fogGreen, 1.0F / fogBlue));
            fogRed = fogRed * (1.0F - jb) + fogRed * kb * jb;
            fogGreen = fogGreen * (1.0F - jb) + fogGreen * kb * jb;
            fogBlue = fogBlue * (1.0F - jb) + fogBlue * kb * jb;
        }

        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }

    public static void setupNoFog() {
        RenderSystem.setShaderFogStart(Float.MAX_VALUE);
    }

    public static void setupFog(Camera camera, FogRenderer.FogMode fogMode, float f, boolean bl) {
        FogType fogType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        if (fogType == FogType.WATER) {
            float g = f;
            LocalPlayer localPlayer = (LocalPlayer)entity;
            if (entity instanceof LocalPlayer) {
                g *= Math.max(0.25F, localPlayer.getWaterVision());
                Biome biome = localPlayer.level.getBiome(localPlayer.blockPosition());
                if (biome.getBiomeCategory() == Biome.BiomeCategory.SWAMP) {
                    g *= 0.85F;
                }
            }

            RenderSystem.setShaderFogStart(-8.0F);
            RenderSystem.setShaderFogEnd(g * 0.5F);
        } else {
            float h;
            float i;
            if (fogType == FogType.LAVA) {
                if (entity.isSpectator()) {
                    h = -8.0F;
                    i = f * 0.5F;
                } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
                    h = 0.0F;
                    i = 3.0F;
                } else {
                    h = 0.25F;
                    i = 1.0F;
                }
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.BLINDNESS)) {
                int n = ((LivingEntity)entity).getEffect(MobEffects.BLINDNESS).getDuration();
                float o = Mth.lerp(Math.min(1.0F, n / 20.0F), f, 5.0F);
                if (fogMode == FogRenderer.FogMode.FOG_SKY) {
                    h = 0.0F;
                    i = o * 0.8F;
                } else {
                    h = o * 0.25F;
                    i = o;
                }
            } else if (fogType == FogType.POWDER_SNOW) {
                if (entity.isSpectator()) {
                    h = -8.0F;
                    i = f * 0.5F;
                } else {
                    h = 0.0F;
                    i = 2.0F;
                }
            } else if (bl) {
                h = f * 0.05F;
                i = Math.min(f, 192.0F) * 0.5F;
            } else if (fogMode == FogRenderer.FogMode.FOG_SKY) {
                h = 0.0F;
                i = f;
            } else {
                h = f * 0.75F;
                i = f;
            }

            RenderSystem.setShaderFogStart(h);
            RenderSystem.setShaderFogEnd(i);
        }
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

