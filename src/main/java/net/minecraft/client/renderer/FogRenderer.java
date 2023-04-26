package net.minecraft.client.renderer;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import javax.annotation.Nullable;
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
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class FogRenderer {
    private static final int WATER_FOG_DISTANCE = 96;
    private static final List<MobEffectFogFunction> MOB_EFFECT_FOG = Lists.newArrayList((Object[])(new BlindnessFogFunction(), new DarknessFogFunction()));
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
        float bb;
        float eb;
        float ab;
        float gb;
        float kb;
        float lb;
        if (fogType == FogType.WATER) {
            long l = Util.getMillis();
            int j = ((Biome)clientLevel.getBiome(BlockPos.containing(camera.getPosition())).value()).getWaterFogColor();
            if (biomeChangedTime < 0L) {
                targetBiomeFog = j;
                previousBiomeFog = j;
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
            if (targetBiomeFog != j) {
                targetBiomeFog = j;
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
            gb = 0.25F + 0.75F * (float)i / 32.0F;
            gb = 1.0F - (float)Math.pow((double)gb, 0.25);
            Vec3 vec3 = clientLevel.getSkyColor(camera.getPosition(), f);
            kb = (float)vec3.x;
            lb = (float)vec3.y;
            float x = (float)vec3.z;
            float y = Mth.clamp(Mth.cos(clientLevel.getTimeOfDay(f) * 6.2831855F) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeManager biomeManager = clientLevel.getBiomeManager();
            Vec3 vec32 = camera.getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
            Vec3 vec33 = CubicSampler.gaussianSampleVec3(vec32, (ix, jx, kx) -> {
                return clientLevel.effects().getBrightnessDependentFogColor(Vec3.fromRGB24(((Biome)biomeManager.getNoiseBiomeAtQuart(ix, jx, kx).value()).getFogColor()), y);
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

            fogRed += (kb - fogRed) * gb;
            fogGreen += (lb - fogGreen) * gb;
            fogBlue += (x - fogBlue) * gb;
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

        gb = ((float)camera.getPosition().y - (float)clientLevel.getMinBuildHeight()) * clientLevel.getLevelData().getClearColorScale();
        MobEffectFogFunction mobEffectFogFunction = getPriorityFogFunction(entity, f);
        if (mobEffectFogFunction != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            gb = mobEffectFogFunction.getModifiedVoidDarkness(livingEntity, livingEntity.getEffect(mobEffectFogFunction.getMobEffect()), gb, f);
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

        if (fogType == FogType.WATER) {
            if (entity instanceof LocalPlayer) {
                kb = ((LocalPlayer)entity).getWaterVision();
            } else {
                kb = 1.0F;
            }
        } else {
            label86: {
                if (entity instanceof LivingEntity) {
                    LivingEntity livingEntity2 = (LivingEntity)entity;
                    if (livingEntity2.hasEffect(MobEffects.NIGHT_VISION) && !livingEntity2.hasEffect(MobEffects.DARKNESS)) {
                        kb = GameRenderer.getNightVisionScale(livingEntity2, f);
                        break label86;
                    }
                }

                kb = 0.0F;
            }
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

    @Nullable
    private static MobEffectFogFunction getPriorityFogFunction(Entity entity, float f) {
        if (entity instanceof LivingEntity livingEntity) {
            return (MobEffectFogFunction)MOB_EFFECT_FOG.stream().filter((mobEffectFogFunction) -> {
                return mobEffectFogFunction.isEnabled(livingEntity, f);
            }).findFirst().orElse((Object)null);
        } else {
            return null;
        }
    }

    public static void setupFog(Camera camera, FogMode fogMode, float f, boolean bl, float g) {
        FogType fogType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        FogData fogData = new FogData(fogMode);
        MobEffectFogFunction mobEffectFogFunction = getPriorityFogFunction(entity, g);
        if (fogType == FogType.LAVA) {
            if (entity.isSpectator()) {
                fogData.start = -8.0F;
                fogData.end = f * 0.5F;
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
                fogData.start = 0.0F;
                fogData.end = 3.0F;
            } else {
                fogData.start = 0.25F;
                fogData.end = 1.0F;
            }
        } else if (fogType == FogType.POWDER_SNOW) {
            if (entity.isSpectator()) {
                fogData.start = -8.0F;
                fogData.end = f * 0.5F;
            } else {
                fogData.start = 0.0F;
                fogData.end = 2.0F;
            }
        } else if (mobEffectFogFunction != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            MobEffectInstance mobEffectInstance = livingEntity.getEffect(mobEffectFogFunction.getMobEffect());
            if (mobEffectInstance != null) {
                mobEffectFogFunction.setupFog(fogData, livingEntity, mobEffectInstance, f, g);
            }
        } else if (fogType == FogType.WATER) {
            fogData.start = -8.0F;
            fogData.end = 96.0F;
            if (entity instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)entity;
                fogData.end *= Math.max(0.25F, localPlayer.getWaterVision());
                Holder<Biome> holder = localPlayer.level().getBiome(localPlayer.blockPosition());
                if (holder.is(BiomeTags.HAS_CLOSER_WATER_FOG)) {
                    fogData.end *= 0.85F;
                }
            }

            if (fogData.end > f) {
                fogData.end = f;
                fogData.shape = FogShape.CYLINDER;
            }
        } else if (bl) {
            fogData.start = f * 0.05F;
            fogData.end = Math.min(f, 192.0F) * 0.5F;
        } else if (fogMode == FogRenderer.FogMode.FOG_SKY) {
            fogData.start = 0.0F;
            fogData.end = f;
            fogData.shape = FogShape.CYLINDER;
        } else {
            float h = Mth.clamp(f / 10.0F, 4.0F, 64.0F);
            fogData.start = f - h;
            fogData.end = f;
            fogData.shape = FogShape.CYLINDER;
        }

        RenderSystem.setShaderFogStart(fogData.start);
        RenderSystem.setShaderFogEnd(fogData.end);
        RenderSystem.setShaderFogShape(fogData.shape);
    }

    public static void levelFogColor() {
        RenderSystem.setShaderFogColor(fogRed, fogGreen, fogBlue);
    }

    @Environment(EnvType.CLIENT)
    private interface MobEffectFogFunction {
        MobEffect getMobEffect();

        void setupFog(FogData var1, LivingEntity var2, MobEffectInstance var3, float var4, float var5);

        default boolean isEnabled(LivingEntity livingEntity, float f) {
            return livingEntity.hasEffect(this.getMobEffect());
        }

        default float getModifiedVoidDarkness(LivingEntity livingEntity, MobEffectInstance mobEffectInstance, float f, float g) {
            MobEffectInstance mobEffectInstance2 = livingEntity.getEffect(this.getMobEffect());
            if (mobEffectInstance2 != null) {
                if (mobEffectInstance2.endsWithin(19)) {
                    f = 1.0F - (float)mobEffectInstance2.getDuration() / 20.0F;
                } else {
                    f = 0.0F;
                }
            }

            return f;
        }
    }

    @Environment(EnvType.CLIENT)
    private static class FogData {
        public final FogMode mode;
        public float start;
        public float end;
        public FogShape shape;

        public FogData(FogMode fogMode) {
            this.shape = FogShape.SPHERE;
            this.mode = fogMode;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum FogMode {
        FOG_SKY,
        FOG_TERRAIN;
    }

    @Environment(EnvType.CLIENT)
    private static class BlindnessFogFunction implements MobEffectFogFunction {
        BlindnessFogFunction() {
        }

        public MobEffect getMobEffect() {
            return MobEffects.BLINDNESS;
        }

        public void setupFog(FogData fogData, LivingEntity livingEntity, MobEffectInstance mobEffectInstance, float f, float g) {
            float h = mobEffectInstance.isInfiniteDuration() ? 5.0F : Mth.lerp(Math.min(1.0F, (float)mobEffectInstance.getDuration() / 20.0F), f, 5.0F);
            if (fogData.mode == FogRenderer.FogMode.FOG_SKY) {
                fogData.start = 0.0F;
                fogData.end = h * 0.8F;
            } else {
                fogData.start = h * 0.25F;
                fogData.end = h;
            }

        }
    }

    @Environment(EnvType.CLIENT)
    private static class DarknessFogFunction implements MobEffectFogFunction {
        DarknessFogFunction() {
        }

        public MobEffect getMobEffect() {
            return MobEffects.DARKNESS;
        }

        public void setupFog(FogData fogData, LivingEntity livingEntity, MobEffectInstance mobEffectInstance, float f, float g) {
            if (!mobEffectInstance.getFactorData().isEmpty()) {
                float h = Mth.lerp(((MobEffectInstance.FactorData)mobEffectInstance.getFactorData().get()).getFactor(livingEntity, g), f, 15.0F);
                fogData.start = fogData.mode == FogRenderer.FogMode.FOG_SKY ? 0.0F : h * 0.75F;
                fogData.end = h;
            }
        }

        public float getModifiedVoidDarkness(LivingEntity livingEntity, MobEffectInstance mobEffectInstance, float f, float g) {
            return mobEffectInstance.getFactorData().isEmpty() ? 0.0F : 1.0F - ((MobEffectInstance.FactorData)mobEffectInstance.getFactorData().get()).getFactor(livingEntity, g);
        }
    }
}

