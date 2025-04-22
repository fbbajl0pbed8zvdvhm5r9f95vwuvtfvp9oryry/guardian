package net.minecraft.client.renderer;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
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
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class FogRenderer implements AutoCloseable {
    public static final int FOG_UBO_SIZE = new Std140SizeCalculator().putVec4().putInt().putFloat().putFloat().putFloat().putFloat().get();
    private static final int WATER_FOG_DISTANCE = 96;
    private static final List<FogRenderer.MobEffectFogFunction> MOB_EFFECT_FOG = Lists.newArrayList(
        new FogRenderer.BlindnessFogFunction(), new FogRenderer.DarknessFogFunction()
    );
    public static final float BIOME_FOG_TRANSITION_TIME = 5000.0F;
    private static int targetBiomeFog = -1;
    private static int previousBiomeFog = -1;
    private static long biomeChangedTime = -1L;
    private static boolean fogEnabled = true;
    private final GpuBuffer emptyBuffer;
    private final MappableRingBuffer regularBuffer;

    public FogRenderer() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.regularBuffer = new MappableRingBuffer(() -> "Fog UBO", 130, FOG_UBO_SIZE);

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer byteBuffer = memoryStack.malloc(FOG_UBO_SIZE);
            this.updateBuffer(byteBuffer, 0, new Vector4f(0.0F), FogShape.SPHERE, Float.MAX_VALUE, 0.0F, 0.0F, 0.0F);
            this.emptyBuffer = gpuDevice.createBuffer(() -> "Empty fog", 128, byteBuffer.flip());
        }

        RenderSystem.setShaderFog(this.getBuffer(FogRenderer.FogMode.NONE));
    }

    @Override
    public void close() {
        this.emptyBuffer.close();
        this.regularBuffer.close();
    }

    public void endFrame() {
        this.regularBuffer.rotate();
    }

    public GpuBufferSlice getBuffer(FogRenderer.FogMode fogMode) {
        if (!fogEnabled) {
            return this.emptyBuffer.slice(0, FOG_UBO_SIZE);
        }

        return switch (fogMode) {
            case NONE -> this.emptyBuffer.slice(0, FOG_UBO_SIZE);
            case WORLD -> this.regularBuffer.currentBuffer().slice(0, FOG_UBO_SIZE);
        };
    }

    public static Vector4f computeFogColor(Camera camera, float f, ClientLevel clientLevel, int i, float g) {
        FogType fogType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        float u;
        float v;
        float w;
        if (fogType == FogType.WATER) {
            long l = Util.getMillis();
            int j = clientLevel.getBiome(BlockPos.containing(camera.getPosition())).value().getWaterFogColor();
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
            u = r / 255.0F;
            v = s / 255.0F;
            w = t / 255.0F;
            if (targetBiomeFog != j) {
                targetBiomeFog = j;
                previousBiomeFog = Mth.floor(r) << 16 | Mth.floor(s) << 8 | Mth.floor(t);
                biomeChangedTime = l;
            }
        } else if (fogType == FogType.LAVA) {
            u = 0.6F;
            v = 0.1F;
            w = 0.0F;
            biomeChangedTime = -1L;
        } else if (fogType == FogType.POWDER_SNOW) {
            u = 0.623F;
            v = 0.734F;
            w = 0.785F;
            biomeChangedTime = -1L;
        } else {
            float db = 0.25F + 0.75F * i / 32.0F;
            db = 1.0F - (float)Math.pow(db, 0.25);
            int eb = clientLevel.getSkyColor(camera.getPosition(), f);
            float fb = ARGB.redFloat(eb);
            float gb = ARGB.greenFloat(eb);
            float hb = ARGB.blueFloat(eb);
            float ib = Mth.clamp(Mth.cos(clientLevel.getTimeOfDay(f) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeManager biomeManager = clientLevel.getBiomeManager();
            Vec3 vec3 = camera.getPosition().subtract(2.0, 2.0, 2.0).scale(0.25);
            Vec3 vec32 = CubicSampler.gaussianSampleVec3(
                vec3,
                (ix, jx, k) -> clientLevel.effects()
                    .getBrightnessDependentFogColor(Vec3.fromRGB24(biomeManager.getNoiseBiomeAtQuart(ix, jx, k).value().getFogColor()), ib)
            );
            u = (float)vec32.x();
            v = (float)vec32.y();
            w = (float)vec32.z();
            if (i >= 4) {
                float mb = Mth.sin(clientLevel.getSunAngle(f)) > 0.0F ? -1.0F : 1.0F;
                Vector3f vector3f = new Vector3f(mb, 0.0F, 0.0F);
                float nb = camera.getLookVector().dot(vector3f);
                if (nb < 0.0F) {
                    nb = 0.0F;
                }

                if (nb > 0.0F && clientLevel.effects().isSunriseOrSunset(clientLevel.getTimeOfDay(f))) {
                    int ob = clientLevel.effects().getSunriseOrSunsetColor(clientLevel.getTimeOfDay(f));
                    nb *= ARGB.alphaFloat(ob);
                    u = u * (1.0F - nb) + ARGB.redFloat(ob) * nb;
                    v = v * (1.0F - nb) + ARGB.greenFloat(ob) * nb;
                    w = w * (1.0F - nb) + ARGB.blueFloat(ob) * nb;
                }
            }

            u += (fb - u) * db;
            v += (gb - v) * db;
            w += (hb - w) * db;
            float pb = clientLevel.getRainLevel(f);
            if (pb > 0.0F) {
                float qb = 1.0F - pb * 0.5F;
                float rb = 1.0F - pb * 0.4F;
                u *= qb;
                v *= qb;
                w *= rb;
            }

            float sb = clientLevel.getThunderLevel(f);
            if (sb > 0.0F) {
                float tb = 1.0F - sb * 0.5F;
                u *= tb;
                v *= tb;
                w *= tb;
            }

            biomeChangedTime = -1L;
        }

        float ub = ((float)camera.getPosition().y - clientLevel.getMinY()) * clientLevel.getLevelData().getClearColorScale();
        FogRenderer.MobEffectFogFunction mobEffectFogFunction = getPriorityFogFunction(entity, f);
        if (mobEffectFogFunction != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            ub = mobEffectFogFunction.getModifiedVoidDarkness(livingEntity, livingEntity.getEffect(mobEffectFogFunction.getMobEffect()), ub, f);
        }

        if (ub < 1.0F && fogType != FogType.LAVA && fogType != FogType.POWDER_SNOW) {
            if (ub < 0.0F) {
                ub = 0.0F;
            }

            ub *= ub;
            u *= ub;
            v *= ub;
            w *= ub;
        }

        if (g > 0.0F) {
            u = u * (1.0F - g) + u * 0.7F * g;
            v = v * (1.0F - g) + v * 0.6F * g;
            w = w * (1.0F - g) + w * 0.6F * g;
        }

        float vb;
        if (fogType == FogType.WATER) {
            if (entity instanceof LocalPlayer) {
                vb = ((LocalPlayer)entity).getWaterVision();
            } else {
                vb = 1.0F;
            }
        } else if (entity instanceof LivingEntity livingEntity2
            && livingEntity2.hasEffect(MobEffects.NIGHT_VISION)
            && !livingEntity2.hasEffect(MobEffects.DARKNESS)) {
            vb = GameRenderer.getNightVisionScale(livingEntity2, f);
        } else {
            vb = 0.0F;
        }

        if (u != 0.0F && v != 0.0F && w != 0.0F) {
            float zb = Math.min(1.0F / u, Math.min(1.0F / v, 1.0F / w));
            u = u * (1.0F - vb) + u * zb * vb;
            v = v * (1.0F - vb) + v * zb * vb;
            w = w * (1.0F - vb) + w * zb * vb;
        }

        return new Vector4f(u, v, w, 1.0F);
    }

    public static boolean toggleFog() {
        return fogEnabled = !fogEnabled;
    }

    @Nullable
    private static FogRenderer.MobEffectFogFunction getPriorityFogFunction(Entity entity, float f) {
        return entity instanceof LivingEntity livingEntity
            ? MOB_EFFECT_FOG.stream().filter(mobEffectFogFunction -> mobEffectFogFunction.isEnabled(livingEntity, f)).findFirst().orElse(null)
            : null;
    }

    public void setupFog(Camera camera, Vector4f vector4f, float f, boolean bl, float g) {
        FogType fogType = camera.getFluidInCamera();
        Entity entity = camera.getEntity();
        FogRenderer.FogData fogData = new FogRenderer.FogData();
        FogRenderer.MobEffectFogFunction mobEffectFogFunction = getPriorityFogFunction(entity, g);
        if (fogType == FogType.LAVA) {
            if (entity.isSpectator()) {
                fogData.start = -8.0F;
                fogData.end = f * 0.5F;
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasEffect(MobEffects.FIRE_RESISTANCE)) {
                fogData.start = 0.0F;
                fogData.end = 5.0F;
            } else {
                fogData.start = 0.25F;
                fogData.end = 1.0F;
            }

            fogData.skyEnd = fogData.end;
            fogData.cloudEnd = fogData.end;
        } else if (fogType == FogType.POWDER_SNOW) {
            if (entity.isSpectator()) {
                fogData.start = -8.0F;
                fogData.end = f * 0.5F;
            } else {
                fogData.start = 0.0F;
                fogData.end = 2.0F;
            }

            fogData.skyEnd = fogData.end;
            fogData.cloudEnd = fogData.end;
        } else if (mobEffectFogFunction != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            MobEffectInstance mobEffectInstance = livingEntity.getEffect(mobEffectFogFunction.getMobEffect());
            if (mobEffectInstance != null) {
                mobEffectFogFunction.setupFog(fogData, livingEntity, mobEffectInstance, f, g);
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

            if (fogData.end > f) {
                fogData.end = f;
                fogData.shape = FogShape.CYLINDER;
            }

            fogData.skyEnd = fogData.end;
            fogData.cloudEnd = fogData.end;
        } else if (bl) {
            fogData.start = f * 0.05F;
            fogData.end = Math.min(f, 192.0F) * 0.5F;
            fogData.skyEnd = fogData.end;
            fogData.cloudEnd = fogData.end;
        } else {
            float h = Mth.clamp(f / 10.0F, 4.0F, 64.0F);
            fogData.start = f - h;
            fogData.end = f;
            fogData.shape = FogShape.CYLINDER;
            fogData.skyEnd = fogData.end;
            fogData.cloudEnd = Minecraft.getInstance().options.cloudRange().get() * 16;
        }

        try (GpuBuffer.MappedView mappedView = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.regularBuffer.currentBuffer(), false, true)) {
            this.updateBuffer(mappedView.data(), 0, vector4f, fogData.shape, fogData.start, fogData.end, fogData.skyEnd, fogData.cloudEnd);
        }
    }

    private void updateBuffer(ByteBuffer byteBuffer, int i, Vector4f vector4f, FogShape fogShape, float f, float g, float h, float j) {
        byteBuffer.position(i);
        Std140Builder.intoBuffer(byteBuffer).putVec4(vector4f).putInt(fogShape.getIndex()).putFloat(f).putFloat(g).putFloat(h).putFloat(j);
    }

    @Environment(EnvType.CLIENT)
    static class BlindnessFogFunction implements FogRenderer.MobEffectFogFunction {
        @Override
        public Holder<MobEffect> getMobEffect() {
            return MobEffects.BLINDNESS;
        }

        @Override
        public void setupFog(FogRenderer.FogData fogData, LivingEntity livingEntity, MobEffectInstance mobEffectInstance, float f, float g) {
            float h = mobEffectInstance.isInfiniteDuration() ? 5.0F : Mth.lerp(Math.min(1.0F, mobEffectInstance.getDuration() / 20.0F), f, 5.0F);
            fogData.start = h * 0.25F;
            fogData.end = h;
            fogData.skyEnd = h * 0.8F;
            fogData.cloudEnd = h * 0.8F;
        }
    }

    @Environment(EnvType.CLIENT)
    static class DarknessFogFunction implements FogRenderer.MobEffectFogFunction {
        @Override
        public Holder<MobEffect> getMobEffect() {
            return MobEffects.DARKNESS;
        }

        @Override
        public void setupFog(FogRenderer.FogData fogData, LivingEntity livingEntity, MobEffectInstance mobEffectInstance, float f, float g) {
            float h = Mth.lerp(mobEffectInstance.getBlendFactor(livingEntity, g), f, 15.0F);
            fogData.start = h * 0.75F;
            fogData.end = h;
            fogData.skyEnd = h;
            fogData.cloudEnd = h;
        }

        @Override
        public float getModifiedVoidDarkness(LivingEntity livingEntity, MobEffectInstance mobEffectInstance, float f, float g) {
            return 1.0F - mobEffectInstance.getBlendFactor(livingEntity, g);
        }
    }

    @Environment(EnvType.CLIENT)
    static class FogData {
        public float start;
        public float end;
        public float skyEnd;
        public float cloudEnd;
        public FogShape shape = FogShape.SPHERE;
    }

    @Environment(EnvType.CLIENT)
    public enum FogMode {
        NONE,
        WORLD;
    }

    @Environment(EnvType.CLIENT)
    interface MobEffectFogFunction {
        Holder<MobEffect> getMobEffect();

        void setupFog(FogRenderer.FogData fogData, LivingEntity livingEntity, MobEffectInstance mobEffectInstance, float f, float g);

        default boolean isEnabled(LivingEntity livingEntity, float f) {
            return livingEntity.hasEffect(this.getMobEffect());
        }

        default float getModifiedVoidDarkness(LivingEntity livingEntity, MobEffectInstance mobEffectInstance, float f, float g) {
            MobEffectInstance mobEffectInstance2 = livingEntity.getEffect(this.getMobEffect());
            if (mobEffectInstance2 != null) {
                if (mobEffectInstance2.endsWithin(19)) {
                    f = 1.0F - mobEffectInstance2.getDuration() / 20.0F;
                } else {
                    f = 0.0F;
                }
            }

            return f;
        }
    }
}

