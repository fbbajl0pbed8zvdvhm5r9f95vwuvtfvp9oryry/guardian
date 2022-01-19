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
        int gb;
        float bb;
        float eb;
        float ab;
        float kb;
        float lb;
        if (fogType == FogType.WATER) {
            long l = Util.getMillis();
            gb = clientLevel.getBiome(new BlockPos(camera.getPosition())).getWaterFogColor();
            if (biomeChangedTime < 0L) {
                targetBiomeFog = gb;
                previousBiomeFog = gb;
                biomeChangedTime = l;
            }

            int k = targetBiomeFog >> 16 & 255;
            int m = targetBiomeFog >> 8 & 255;
            int n = targetBiomeFog & 255;
            int o = previousBiomeFog >> 16 & 255;
            int p = previousBiomeFog >> 8 & 255;
            int q = previousBiomeFog & 255;
            bb = Mth.clamp((float)(l - biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
            eb = Mth.lerp(bb, (float)o, (float)k);
            ab = Mth.lerp(bb, (float)p, (float)m);
            float t = Mth.lerp(bb, (float)q, (float)n);
            fogRed = eb / 255.0F;
            fogGreen = ab / 255.0F;
            fogBlue = t / 255.0F;
            if (targetBiomeFog != gb) {
                targetBiomeFog = gb;
                previousBiomeFog = Mth.floor(eb) << 16 | Mth.floor(ab) << 8 | Mth.floor(t);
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
            float u = 0.25F + 0.75F * (float)i / 32.0F;
            u = 1.0F - (float)Math.pow((double)u, 0.25);
            Vec3 vec3 = clientLevel.getSkyColor(camera.getPosition(), f);
            kb = (float)vec3.x;
            lb = (float)vec3.y;
            float x = (float)vec3.z;
            float y = Mth.clamp(Mth.cos(clientLevel.getTimeOfDay(f) * 6.2831855F) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeManager biomeManager = clientLevel.getBiomeManager();
            Vec3 vec32 = camera.getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
            Vec3 vec33 = CubicSampler.gaussianSampleVec3(vec32, (ix, j, kx) -> {
                return clientLevel.effects().getBrightnessDependentFogColor(Vec3.fromRGB24(biomeManager.getNoiseBiomeAtQuart(ix, j, kx).getFogColor()), y);
            });
            fogRed = (float)vec33.x();
            fogGreen = (float)vec33.y();
            fogBlue = (float)vec33.z();
            if (i >= 4) {
                bb = Mth.sin(clientLevel.getSunAngle(f)) > 0.0F ? -1.0F : 1.0F;
                Vector3f vector3f = new Vector3f(bb, 0.0F, 0.0F);
                ab = camera.getLookVector().dot(vector3f);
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

            fogRed += (kb - fogRed) * u;
            fogGreen += (lb - fogGreen) * u;
            fogBlue += (x - fogBlue) * u;
            bb = clientLevel.getRainLevel(f);
            if (bb > 0.0F) {
                eb = 1.0F - bb * 0.5F;
                ab = 1.0F - bb * 0.4F;
                fogRed *= eb;
                fogGreen *= eb;
                fogBlue *= ab;
            }

            eb = clientLevel.getThunderLevel(f);
            if (eb > 0.0F) {
                ab = 1.0F - eb * 0.5F;
                fogRed *= ab;
                fogGreen *= ab;
                fogBlue *= ab;
            }

            biomeChangedTime = -1L;
        }

        double d = (camera.getPosition().y - (double)clientLevel.getMinBuildHeight()) * clientLevel.getLevelData().getClearColorScale();
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            gb = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (gb < 20) {
                d = (double)(1.0F - (float)gb / 20.0F);
            } else {
                d = 0.0;
            }
        }

        if (d < 1.0 && fogType != FogType.LAVA && fogType != FogType.POWDER_SNOW) {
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

        if (fogType == FogType.WATER) {
            if (entity instanceof LocalPlayer) {
                kb = ((LocalPlayer)entity).getWaterVision();
            } else {
                kb = 1.0F;
            }
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.NIGHT_VISION)) {
            kb = GameRenderer.getNightVisionScale((LivingEntity)entity, f);
        } else {
            kb = 0.0F;
        }

        if (fogRed != 0.0F && fogGreen != 0.0F && fogBlue != 0.0F) {
            lb = Math.min(1.0F / fogRed, Math.min(1.0F / fogGreen, 1.0F / fogBlue));
            fogRed = fogRed * (1.0F - kb) + fogRed * lb * kb;
            fogGreen = fogGreen * (1.0F - kb) + fogGreen * lb * kb;
            fogBlue = fogBlue * (1.0F - kb) + fogBlue * lb * kb;
        }

        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }

    public static void setupNoFog() {
        RenderSystem.setShaderFogStart(Float.MAX_VALUE);
    }

    public static void setupFog(Camera camera, FogMode fogMode, float f, boolean bl) {
        FogType fogType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        FogShape fogShape = FogShape.SPHERE;
        float ab;
        float x;
        if (fogType == FogType.LAVA) {
            if (entity.isSpectator()) {
                ab = -8.0F;
                x = f * 0.5F;
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
                ab = 0.0F;
                x = 3.0F;
            } else {
                ab = 0.25F;
                x = 1.0F;
            }
        } else if (fogType == FogType.POWDER_SNOW) {
            if (entity.isSpectator()) {
                ab = -8.0F;
                x = f * 0.5F;
            } else {
                ab = 0.0F;
                x = 2.0F;
            }
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.BLINDNESS)) {
            int q = ((LivingEntity)entity).getEffect(MobEffects.BLINDNESS).getDuration();
            float r = Mth.lerp(Math.min(1.0F, (float)q / 20.0F), f, 5.0F);
            if (fogMode == FogRenderer.FogMode.FOG_SKY) {
                ab = 0.0F;
                x = r * 0.8F;
            } else {
                ab = fogType == FogType.WATER ? -4.0F : r * 0.25F;
                x = r;
            }
        } else if (fogType == FogType.WATER) {
            ab = -8.0F;
            x = 96.0F;
            if (entity instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)entity;
                x *= Math.max(0.25F, localPlayer.getWaterVision());
                Biome biome = localPlayer.level.getBiome(localPlayer.blockPosition());
                if (biome.getBiomeCategory() == Biome.BiomeCategory.SWAMP) {
                    x *= 0.85F;
                }
            }

            if (x > f) {
                x = f;
                fogShape = FogShape.CYLINDER;
            }
        } else if (bl) {
            ab = f * 0.05F;
            x = Math.min(f, 192.0F) * 0.5F;
        } else if (fogMode == FogRenderer.FogMode.FOG_SKY) {
            ab = 0.0F;
            x = f;
            fogShape = FogShape.CYLINDER;
        } else {
            float cb = Mth.clamp(f / 10.0F, 4.0F, 64.0F);
            ab = f - cb;
            x = f;
            fogShape = FogShape.CYLINDER;
        }

        RenderSystem.setShaderFogStart(ab);
        RenderSystem.setShaderFogEnd(x);
        RenderSystem.setShaderFogShape(fogShape);
    }

    public static void levelFogColor() {
        RenderSystem.setShaderFogColor(fogRed, fogGreen, fogBlue);
    }

    @Environment(EnvType.CLIENT)
    public static enum FogMode {
        FOG_SKY,
        FOG_TERRAIN;
    }
}

