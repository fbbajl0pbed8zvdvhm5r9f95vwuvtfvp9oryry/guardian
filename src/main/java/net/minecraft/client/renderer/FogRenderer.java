package net.minecraft.client.renderer;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.shaders.FogShape;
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
import net.minecraft.util.ARGB;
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
import org.joml.Vector4f;

@Environment(EnvType.CLIENT)
public class FogRenderer {
    private static final int WATER_FOG_DISTANCE = 96;
    private static final List<FogRenderer.MobEffectFogFunction> MOB_EFFECT_FOG = Lists.newArrayList(
        new FogRenderer.BlindnessFogFunction(), new FogRenderer.DarknessFogFunction()
    );
    public static final float BIOME_FOG_TRANSITION_TIME = 5000.0F;
    private static int targetBiomeFog = -1;
    private static int previousBiomeFog = -1;
    private static long biomeChangedTime = -1L;
    private static boolean fogEnabled = true;

    public static Vector4f computeFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount) {
        FogType fogType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        float r;
        float s;
        float t;
        if (fogType == FogType.WATER) {
            long l = Util.getMillis();
            int i = level.getBiome(BlockPos.containing(camera.getPosition())).value().getWaterFogColor();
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
            r = g / 255.0F;
            s = h / 255.0F;
            t = q / 255.0F;
            if (targetBiomeFog != i) {
                targetBiomeFog = i;
                previousBiomeFog = Mth.floor(g) << 16 | Mth.floor(h) << 8 | Mth.floor(q);
                biomeChangedTime = l;
            }
        } else if (fogType == FogType.LAVA) {
            r = 0.6F;
            s = 0.1F;
            t = 0.0F;
            biomeChangedTime = -1L;
        } else if (fogType == FogType.POWDER_SNOW) {
            r = 0.623F;
            s = 0.734F;
            t = 0.785F;
            biomeChangedTime = -1L;
        } else {
            float ab = 0.25F + 0.75F * renderDistance / 32.0F;
            ab = 1.0F - (float)Math.pow(ab, 0.25);
            int bb = level.getSkyColor(camera.getPosition(), partialTick);
            float cb = ARGB.from8BitChannel(ARGB.red(bb));
            float db = ARGB.from8BitChannel(ARGB.green(bb));
            float eb = ARGB.from8BitChannel(ARGB.blue(bb));
            float fb = Mth.clamp(Mth.cos(level.getTimeOfDay(partialTick) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeManager biomeManager = level.getBiomeManager();
            Vec3 vec3 = camera.getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
            Vec3 vec32 = CubicSampler.gaussianSampleVec3(
                vec3,
                (i, j, k) -> level.effects()
                    .getBrightnessDependentFogColor(Vec3.fromRGB24(biomeManager.getNoiseBiomeAtQuart(i, j, k).value().getFogColor()), fb)
            );
            r = (float)vec32.x();
            s = (float)vec32.y();
            t = (float)vec32.z();
            if (renderDistance >= 4) {
                float jb = Mth.sin(level.getSunAngle(partialTick)) > 0.0F ? -1.0F : 1.0F;
                Vector3f vector3f = new Vector3f(jb, 0.0F, 0.0F);
                float kb = camera.getLookVector().dot(vector3f);
                if (kb < 0.0F) {
                    kb = 0.0F;
                }

                if (kb > 0.0F && level.effects().isSunriseOrSunset(level.getTimeOfDay(partialTick))) {
                    int lb = level.effects().getSunriseOrSunsetColor(level.getTimeOfDay(partialTick));
                    kb *= ARGB.from8BitChannel(ARGB.alpha(lb));
                    r = r * (1.0F - kb) + ARGB.from8BitChannel(ARGB.red(lb)) * kb;
                    s = s * (1.0F - kb) + ARGB.from8BitChannel(ARGB.green(lb)) * kb;
                    t = t * (1.0F - kb) + ARGB.from8BitChannel(ARGB.blue(lb)) * kb;
                }
            }

            r += (cb - r) * ab;
            s += (db - s) * ab;
            t += (eb - t) * ab;
            float mb = level.getRainLevel(partialTick);
            if (mb > 0.0F) {
                float nb = 1.0F - mb * 0.5F;
                float ob = 1.0F - mb * 0.4F;
                r *= nb;
                s *= nb;
                t *= ob;
            }

            float pb = level.getThunderLevel(partialTick);
            if (pb > 0.0F) {
                float qb = 1.0F - pb * 0.5F;
                r *= qb;
                s *= qb;
                t *= qb;
            }

            biomeChangedTime = -1L;
        }

        float rb = ((float)camera.getPosition().y - level.getMinY()) * level.getLevelData().getClearColorScale();
        FogRenderer.MobEffectFogFunction mobEffectFogFunction = getPriorityFogFunction(entity, partialTick);
        if (mobEffectFogFunction != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            rb = mobEffectFogFunction.getModifiedVoidDarkness(livingEntity, livingEntity.getEffect(mobEffectFogFunction.getMobEffect()), rb, partialTick);
        }

        if (rb < 1.0F && fogType != FogType.LAVA && fogType != FogType.POWDER_SNOW) {
            if (rb < 0.0F) {
                rb = 0.0F;
            }

            rb *= rb;
            r *= rb;
            s *= rb;
            t *= rb;
        }

        if (darkenWorldAmount > 0.0F) {
            r = r * (1.0F - darkenWorldAmount) + r * 0.7F * darkenWorldAmount;
            s = s * (1.0F - darkenWorldAmount) + s * 0.6F * darkenWorldAmount;
            t = t * (1.0F - darkenWorldAmount) + t * 0.6F * darkenWorldAmount;
        }

        float sb;
        if (fogType == FogType.WATER) {
            if (entity instanceof LocalPlayer) {
                sb = ((LocalPlayer)entity).getWaterVision();
            } else {
                sb = 1.0F;
            }
        } else if (entity instanceof LivingEntity livingEntity2
            && livingEntity2.hasEffect(MobEffects.NIGHT_VISION)
            && !livingEntity2.hasEffect(MobEffects.DARKNESS)) {
            sb = GameRenderer.getNightVisionScale(livingEntity2, partialTick);
        } else {
            sb = 0.0F;
        }

        if (r != 0.0F && s != 0.0F && t != 0.0F) {
            float wb = Math.min(1.0F / r, Math.min(1.0F / s, 1.0F / t));
            r = r * (1.0F - sb) + r * wb * sb;
            s = s * (1.0F - sb) + s * wb * sb;
            t = t * (1.0F - sb) + t * wb * sb;
        }

        return new Vector4f(r, s, t, 1.0F);
    }

    public static boolean toggleFog() {
        return fogEnabled = !fogEnabled;
    }

    @Nullable
    private static FogRenderer.MobEffectFogFunction getPriorityFogFunction(Entity entity, float partialTick) {
        return entity instanceof LivingEntity livingEntity
            ? MOB_EFFECT_FOG.stream().filter(effect -> effect.isEnabled(livingEntity, partialTick)).findFirst().orElse(null)
            : null;
    }

    public static FogParameters setupFog(
        Camera camera, FogRenderer.FogMode fogMode, Vector4f fogColor, float renderDistance, boolean isFoggy, float partialTick
    ) {
        if (!fogEnabled) {
            return FogParameters.NO_FOG;
        }

        FogType fogType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        FogRenderer.FogData fogData = new FogRenderer.FogData(fogMode);
        FogRenderer.MobEffectFogFunction mobEffectFogFunction = getPriorityFogFunction(entity, partialTick);
        if (fogType == FogType.LAVA) {
            if (entity.isSpectator()) {
                fogData.start = -8.0F;
                fogData.end = renderDistance * 0.5F;
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
                fogData.start = 0.0F;
                fogData.end = 5.0F;
            } else {
                fogData.start = 0.25F;
                fogData.end = 1.0F;
            }
        } else if (fogType == FogType.POWDER_SNOW) {
            if (entity.isSpectator()) {
                fogData.start = -8.0F;
                fogData.end = renderDistance * 0.5F;
            } else {
                fogData.start = 0.0F;
                fogData.end = 2.0F;
            }
        } else if (mobEffectFogFunction != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            MobEffectInstance mobEffectInstance = livingEntity.getEffect(mobEffectFogFunction.getMobEffect());
            if (mobEffectInstance != null) {
                mobEffectFogFunction.setupFog(fogData, livingEntity, mobEffectInstance, renderDistance, partialTick);
            }
        } else if (fogType == FogType.WATER) {
            fogData.start = -8.0F;
            fogData.end = 96.0F;
            if (entity instanceof LocalPlayer localPlayer) {
                fogData.end = fogData.end * Math.max(0.25F, localPlayer.getWaterVision());
                Holder<Biome> holder = localPlayer.level().getBiome(localPlayer.blockPosition());
                if (holder.is(BiomeTags.HAS_CLOSER_WATER_FOG)) {
                    fogData.end *= 0.85F;
                }
            }

            if (fogData.end > renderDistance) {
                fogData.end = renderDistance;
                fogData.shape = FogShape.CYLINDER;
            }
        } else if (isFoggy) {
            fogData.start = renderDistance * 0.05F;
            fogData.end = Math.min(renderDistance, 192.0F) * 0.5F;
        } else if (fogMode == FogRenderer.FogMode.FOG_SKY) {
            fogData.start = 0.0F;
            fogData.end = renderDistance;
            fogData.shape = FogShape.CYLINDER;
        } else if (fogMode == FogRenderer.FogMode.FOG_TERRAIN) {
            float f = Mth.clamp(renderDistance / 10.0F, 4.0F, 64.0F);
            fogData.start = renderDistance - f;
            fogData.end = renderDistance;
            fogData.shape = FogShape.CYLINDER;
        }

        return new FogParameters(fogData.start, fogData.end, fogData.shape, fogColor.x, fogColor.y, fogColor.z, fogColor.w);
    }

    @Environment(EnvType.CLIENT)
    static class BlindnessFogFunction implements FogRenderer.MobEffectFogFunction {
        @Override
        public Holder<MobEffect> getMobEffect() {
            return MobEffects.BLINDNESS;
        }

        @Override
        public void setupFog(FogRenderer.FogData fogData, LivingEntity entity, MobEffectInstance effectInstance, float farPlaneDistance, float partialTick) {
            float f = effectInstance.isInfiniteDuration() ? 5.0F : Mth.lerp(Math.min(1.0F, effectInstance.getDuration() / 20.0F), farPlaneDistance, 5.0F);
            if (fogData.mode == FogRenderer.FogMode.FOG_SKY) {
                fogData.start = 0.0F;
                fogData.end = f * 0.8F;
            } else if (fogData.mode == FogRenderer.FogMode.FOG_TERRAIN) {
                fogData.start = f * 0.25F;
                fogData.end = f;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class DarknessFogFunction implements FogRenderer.MobEffectFogFunction {
        @Override
        public Holder<MobEffect> getMobEffect() {
            return MobEffects.DARKNESS;
        }

        @Override
        public void setupFog(FogRenderer.FogData fogData, LivingEntity entity, MobEffectInstance effectInstance, float farPlaneDistance, float partialTick) {
            float f = Mth.lerp(effectInstance.getBlendFactor(entity, partialTick), farPlaneDistance, 15.0F);

            fogData.start = switch (fogData.mode) {
                case FOG_SKY -> 0.0F;
                case FOG_TERRAIN -> f * 0.75F;
            };
            fogData.end = f;
        }

        @Override
        public float getModifiedVoidDarkness(LivingEntity entity, MobEffectInstance effectInstance, float voidDarkness, float partialTick) {
            return 1.0F - effectInstance.getBlendFactor(entity, partialTick);
        }
    }

    @Environment(EnvType.CLIENT)
    static class FogData {
        public final FogRenderer.FogMode mode;
        public float start;
        public float end;
        public FogShape shape = FogShape.SPHERE;

        public FogData(FogRenderer.FogMode mode) {
            this.mode = mode;
        }
    }

    @Environment(EnvType.CLIENT)
    public enum FogMode {
        FOG_SKY,
        FOG_TERRAIN;
    }

    @Environment(EnvType.CLIENT)
    interface MobEffectFogFunction {
        Holder<MobEffect> getMobEffect();

        void setupFog(FogRenderer.FogData fogData, LivingEntity entity, MobEffectInstance effectInstance, float farPlaneDistance, float partialTick);

        default boolean isEnabled(LivingEntity entity, float partialTick) {
            return entity.hasEffect(this.getMobEffect());
        }

        default float getModifiedVoidDarkness(LivingEntity entity, MobEffectInstance effectInstance, float voidDarkness, float partialTick) {
            MobEffectInstance mobEffectInstance = entity.getEffect(this.getMobEffect());
            if (mobEffectInstance != null) {
                if (mobEffectInstance.endsWithin(19)) {
                    voidDarkness = 1.0F - mobEffectInstance.getDuration() / 20.0F;
                } else {
                    voidDarkness = 0.0F;
                }
            }

            return voidDarkness;
        }
    }
}

