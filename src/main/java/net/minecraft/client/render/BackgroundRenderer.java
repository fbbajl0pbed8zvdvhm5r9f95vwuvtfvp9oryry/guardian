package net.minecraft.client.render;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import java.nio.ByteBuffer;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.MappableRingBuffer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.BiomeTags;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeAccess;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryStack;

@Environment(EnvType.CLIENT)
public class BackgroundRenderer implements AutoCloseable {
    public static final int FOG_UBO_SIZE = new Std140SizeCalculator().putVec4().putInt().putFloat().putFloat().putFloat().putFloat().get();
    private static final int WATER_FOG_LENGTH = 96;
    private static final List<BackgroundRenderer.StatusEffectFogModifier> FOG_MODIFIERS = Lists.newArrayList(
        new BackgroundRenderer.BlindnessFogModifier(), new BackgroundRenderer.DarknessFogModifier()
    );
    public static final float WATER_FOG_CHANGE_DURATION = 5000.0F;
    private static int waterFogColor = -1;
    private static int nextWaterFogColor = -1;
    private static long lastWaterFogColorUpdateTime = -1L;
    private static boolean fogEnabled = true;
    private final GpuBuffer emptyBuffer;
    private final MappableRingBuffer fogBuffer;

    public BackgroundRenderer() {
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.fogBuffer = new MappableRingBuffer(() -> "Fog UBO", 130, FOG_UBO_SIZE);

        try (MemoryStack memoryStack = MemoryStack.stackPush()) {
            ByteBuffer byteBuffer = memoryStack.malloc(FOG_UBO_SIZE);
            this.applyFog(byteBuffer, 0, new Vector4f(0.0F), FogShape.SPHERE, Float.MAX_VALUE, 0.0F, 0.0F, 0.0F);
            this.emptyBuffer = gpuDevice.createBuffer(() -> "Empty fog", 128, byteBuffer.flip());
        }

        RenderSystem.setShaderFog(this.getFogBuffer(BackgroundRenderer.FogType.NONE));
    }

    @Override
    public void close() {
        this.emptyBuffer.close();
        this.fogBuffer.close();
    }

    public void method_71108() {
        this.fogBuffer.rotate();
    }

    public GpuBufferSlice getFogBuffer(BackgroundRenderer.FogType fogType) {
        if (!fogEnabled) {
            return this.emptyBuffer.slice(0, FOG_UBO_SIZE);
        }

        return switch (fogType) {
            case NONE -> this.emptyBuffer.slice(0, FOG_UBO_SIZE);
            case WORLD -> this.fogBuffer.getBlocking().slice(0, FOG_UBO_SIZE);
        };
    }

    public static Vector4f getFogColor(Camera camera, float tickProgress, ClientWorld world, int clampedViewDistance, float skyDarkness) {
        CameraSubmersionType cameraSubmersionType = camera.getSubmersionType();
        Entity entity = camera.getFocusedEntity();
        float r;
        float s;
        float t;
        if (cameraSubmersionType == CameraSubmersionType.WATER) {
            long l = Util.getMeasuringTimeMs();
            int i = world.getBiome(BlockPos.ofFloored(camera.getPos())).value().getWaterFogColor();
            if (lastWaterFogColorUpdateTime < 0L) {
                waterFogColor = i;
                nextWaterFogColor = i;
                lastWaterFogColorUpdateTime = l;
            }

            int j = waterFogColor >> 16 & 0xFF;
            int k = waterFogColor >> 8 & 0xFF;
            int m = waterFogColor & 0xFF;
            int n = nextWaterFogColor >> 16 & 0xFF;
            int o = nextWaterFogColor >> 8 & 0xFF;
            int p = nextWaterFogColor & 0xFF;
            float f = MathHelper.clamp((float)(l - lastWaterFogColorUpdateTime) / 5000.0F, 0.0F, 1.0F);
            float g = MathHelper.lerp(f, (float)n, (float)j);
            float h = MathHelper.lerp(f, (float)o, (float)k);
            float q = MathHelper.lerp(f, (float)p, (float)m);
            r = g / 255.0F;
            s = h / 255.0F;
            t = q / 255.0F;
            if (waterFogColor != i) {
                waterFogColor = i;
                nextWaterFogColor = MathHelper.floor(g) << 16 | MathHelper.floor(h) << 8 | MathHelper.floor(q);
                lastWaterFogColorUpdateTime = l;
            }
        } else if (cameraSubmersionType == CameraSubmersionType.LAVA) {
            r = 0.6F;
            s = 0.1F;
            t = 0.0F;
            lastWaterFogColorUpdateTime = -1L;
        } else if (cameraSubmersionType == CameraSubmersionType.POWDER_SNOW) {
            r = 0.623F;
            s = 0.734F;
            t = 0.785F;
            lastWaterFogColorUpdateTime = -1L;
        } else {
            float ab = 0.25F + 0.75F * clampedViewDistance / 32.0F;
            ab = 1.0F - (float)Math.pow(ab, 0.25);
            int bb = world.getSkyColor(camera.getPos(), tickProgress);
            float cb = ColorHelper.getRedFloat(bb);
            float db = ColorHelper.getGreenFloat(bb);
            float eb = ColorHelper.getBlueFloat(bb);
            float fb = MathHelper.clamp(MathHelper.cos(world.getSkyAngle(tickProgress) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeAccess biomeAccess = world.getBiomeAccess();
            Vec3d vec3d = camera.getPos().subtract(2.0, 2.0, 2.0).multiply(0.25);
            Vec3d vec3d2 = CubicSampler.sampleColor(
                vec3d,
                (biomeX, biomeY, biomeZ) -> world.getDimensionEffects()
                    .adjustFogColor(Vec3d.unpackRgb(biomeAccess.getBiomeForNoiseGen(biomeX, biomeY, biomeZ).value().getFogColor()), fb)
            );
            r = (float)vec3d2.getX();
            s = (float)vec3d2.getY();
            t = (float)vec3d2.getZ();
            if (clampedViewDistance >= 4) {
                float jb = MathHelper.sin(world.getSkyAngleRadians(tickProgress)) > 0.0F ? -1.0F : 1.0F;
                Vector3f vector3f = new Vector3f(jb, 0.0F, 0.0F);
                float kb = camera.getHorizontalPlane().dot(vector3f);
                if (kb < 0.0F) {
                    kb = 0.0F;
                }

                if (kb > 0.0F && world.getDimensionEffects().isSunRisingOrSetting(world.getSkyAngle(tickProgress))) {
                    int lb = world.getDimensionEffects().getSkyColor(world.getSkyAngle(tickProgress));
                    kb *= ColorHelper.getAlphaFloat(lb);
                    r = r * (1.0F - kb) + ColorHelper.getRedFloat(lb) * kb;
                    s = s * (1.0F - kb) + ColorHelper.getGreenFloat(lb) * kb;
                    t = t * (1.0F - kb) + ColorHelper.getBlueFloat(lb) * kb;
                }
            }

            r += (cb - r) * ab;
            s += (db - s) * ab;
            t += (eb - t) * ab;
            float mb = world.getRainGradient(tickProgress);
            if (mb > 0.0F) {
                float nb = 1.0F - mb * 0.5F;
                float ob = 1.0F - mb * 0.4F;
                r *= nb;
                s *= nb;
                t *= ob;
            }

            float pb = world.getThunderGradient(tickProgress);
            if (pb > 0.0F) {
                float qb = 1.0F - pb * 0.5F;
                r *= qb;
                s *= qb;
                t *= qb;
            }

            lastWaterFogColorUpdateTime = -1L;
        }

        float rb = ((float)camera.getPos().y - world.getBottomY()) * world.getLevelProperties().getHorizonShadingRatio();
        BackgroundRenderer.StatusEffectFogModifier statusEffectFogModifier = getFogModifier(entity, tickProgress);
        if (statusEffectFogModifier != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            rb = statusEffectFogModifier.applyColorModifier(
                livingEntity, livingEntity.getStatusEffect(statusEffectFogModifier.getStatusEffect()), rb, tickProgress
            );
        }

        if (rb < 1.0F && cameraSubmersionType != CameraSubmersionType.LAVA && cameraSubmersionType != CameraSubmersionType.POWDER_SNOW) {
            if (rb < 0.0F) {
                rb = 0.0F;
            }

            rb *= rb;
            r *= rb;
            s *= rb;
            t *= rb;
        }

        if (skyDarkness > 0.0F) {
            r = r * (1.0F - skyDarkness) + r * 0.7F * skyDarkness;
            s = s * (1.0F - skyDarkness) + s * 0.6F * skyDarkness;
            t = t * (1.0F - skyDarkness) + t * 0.6F * skyDarkness;
        }

        float sb;
        if (cameraSubmersionType == CameraSubmersionType.WATER) {
            if (entity instanceof ClientPlayerEntity) {
                sb = ((ClientPlayerEntity)entity).getUnderwaterVisibility();
            } else {
                sb = 1.0F;
            }
        } else if (entity instanceof LivingEntity livingEntity2
            && livingEntity2.hasStatusEffect(StatusEffects.NIGHT_VISION)
            && !livingEntity2.hasStatusEffect(StatusEffects.DARKNESS)) {
            sb = GameRenderer.getNightVisionStrength(livingEntity2, tickProgress);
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
    private static BackgroundRenderer.StatusEffectFogModifier getFogModifier(Entity entity, float tickProgress) {
        return entity instanceof LivingEntity livingEntity
            ? FOG_MODIFIERS.stream().filter(modifier -> modifier.shouldApply(livingEntity, tickProgress)).findFirst().orElse(null)
            : null;
    }

    public void applyFog(Camera camera, Vector4f fogColor, float viewDistance, boolean thickenFog, float tickProgress) {
        CameraSubmersionType cameraSubmersionType = camera.getSubmersionType();
        Entity entity = camera.getFocusedEntity();
        BackgroundRenderer.FogData fogData = new BackgroundRenderer.FogData();
        BackgroundRenderer.StatusEffectFogModifier statusEffectFogModifier = getFogModifier(entity, tickProgress);
        if (cameraSubmersionType == CameraSubmersionType.LAVA) {
            if (entity.isSpectator()) {
                fogData.fogStart = -8.0F;
                fogData.fogEnd = viewDistance * 0.5F;
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
                fogData.fogStart = 0.0F;
                fogData.fogEnd = 5.0F;
            } else {
                fogData.fogStart = 0.25F;
                fogData.fogEnd = 1.0F;
            }

            fogData.skyEnd = fogData.fogEnd;
            fogData.cloudEnd = fogData.fogEnd;
        } else if (cameraSubmersionType == CameraSubmersionType.POWDER_SNOW) {
            if (entity.isSpectator()) {
                fogData.fogStart = -8.0F;
                fogData.fogEnd = viewDistance * 0.5F;
            } else {
                fogData.fogStart = 0.0F;
                fogData.fogEnd = 2.0F;
            }

            fogData.skyEnd = fogData.fogEnd;
            fogData.cloudEnd = fogData.fogEnd;
        } else if (statusEffectFogModifier != null) {
            LivingEntity livingEntity = (LivingEntity)entity;
            StatusEffectInstance statusEffectInstance = livingEntity.getStatusEffect(statusEffectFogModifier.getStatusEffect());
            if (statusEffectInstance != null) {
                statusEffectFogModifier.applyStartEndModifier(fogData, livingEntity, statusEffectInstance, viewDistance, tickProgress);
            }
        } else if (cameraSubmersionType == CameraSubmersionType.WATER) {
            fogData.fogStart = -8.0F;
            fogData.fogEnd = 96.0F;
            if (entity instanceof ClientPlayerEntity clientPlayerEntity) {
                fogData.fogEnd = fogData.fogEnd * Math.max(0.25F, clientPlayerEntity.getUnderwaterVisibility());
                RegistryEntry<Biome> registryEntry = clientPlayerEntity.getWorld().getBiome(clientPlayerEntity.getBlockPos());
                if (registryEntry.isIn(BiomeTags.HAS_CLOSER_WATER_FOG)) {
                    fogData.fogEnd *= 0.85F;
                }
            }

            if (fogData.fogEnd > viewDistance) {
                fogData.fogEnd = viewDistance;
                fogData.fogShape = FogShape.CYLINDER;
            }

            fogData.skyEnd = fogData.fogEnd;
            fogData.cloudEnd = fogData.fogEnd;
        } else if (thickenFog) {
            fogData.fogStart = viewDistance * 0.05F;
            fogData.fogEnd = Math.min(viewDistance, 192.0F) * 0.5F;
            fogData.skyEnd = fogData.fogEnd;
            fogData.cloudEnd = fogData.fogEnd;
        } else {
            float f = MathHelper.clamp(viewDistance / 10.0F, 4.0F, 64.0F);
            fogData.fogStart = viewDistance - f;
            fogData.fogEnd = viewDistance;
            fogData.fogShape = FogShape.CYLINDER;
            fogData.skyEnd = fogData.fogEnd;
            fogData.cloudEnd = MinecraftClient.getInstance().options.getCloudRenderDistance().getValue() * 16;
        }

        try (GpuBuffer.MappedView mappedView = RenderSystem.getDevice().createCommandEncoder().mapBuffer(this.fogBuffer.getBlocking(), false, true)) {
            this.applyFog(mappedView.data(), 0, fogColor, fogData.fogShape, fogData.fogStart, fogData.fogEnd, fogData.skyEnd, fogData.cloudEnd);
        }
    }

    private void applyFog(ByteBuffer buffer, int i, Vector4f fogColor, FogShape fogShape, float fogStart, float fogEnd, float skyEnd, float cloudEnd) {
        buffer.position(i);
        Std140Builder.intoBuffer(buffer).putVec4(fogColor).putInt(fogShape.getId()).putFloat(fogStart).putFloat(fogEnd).putFloat(skyEnd).putFloat(cloudEnd);
    }

    @Environment(EnvType.CLIENT)
    static class BlindnessFogModifier implements BackgroundRenderer.StatusEffectFogModifier {
        @Override
        public RegistryEntry<StatusEffect> getStatusEffect() {
            return StatusEffects.BLINDNESS;
        }

        @Override
        public void applyStartEndModifier(
            BackgroundRenderer.FogData fogData, LivingEntity entity, StatusEffectInstance effect, float viewDistance, float tickProgress
        ) {
            float f = effect.isInfinite() ? 5.0F : MathHelper.lerp(Math.min(1.0F, effect.getDuration() / 20.0F), viewDistance, 5.0F);
            fogData.fogStart = f * 0.25F;
            fogData.fogEnd = f;
            fogData.skyEnd = f * 0.8F;
            fogData.cloudEnd = f * 0.8F;
        }
    }

    @Environment(EnvType.CLIENT)
    static class DarknessFogModifier implements BackgroundRenderer.StatusEffectFogModifier {
        @Override
        public RegistryEntry<StatusEffect> getStatusEffect() {
            return StatusEffects.DARKNESS;
        }

        @Override
        public void applyStartEndModifier(
            BackgroundRenderer.FogData fogData, LivingEntity entity, StatusEffectInstance effect, float viewDistance, float tickProgress
        ) {
            float f = MathHelper.lerp(effect.getFadeFactor(entity, tickProgress), viewDistance, 15.0F);
            fogData.fogStart = f * 0.75F;
            fogData.fogEnd = f;
            fogData.skyEnd = f;
            fogData.cloudEnd = f;
        }

        @Override
        public float applyColorModifier(LivingEntity entity, StatusEffectInstance effect, float defaultModifier, float tickProgress) {
            return 1.0F - effect.getFadeFactor(entity, tickProgress);
        }
    }

    @Environment(EnvType.CLIENT)
    static class FogData {
        public float fogStart;
        public float fogEnd;
        public float skyEnd;
        public float cloudEnd;
        public FogShape fogShape = FogShape.SPHERE;
    }

    @Environment(EnvType.CLIENT)
    public enum FogType {
        NONE,
        WORLD;
    }

    @Environment(EnvType.CLIENT)
    interface StatusEffectFogModifier {
        RegistryEntry<StatusEffect> getStatusEffect();

        void applyStartEndModifier(BackgroundRenderer.FogData fogData, LivingEntity entity, StatusEffectInstance effect, float viewDistance, float tickProgress);

        default boolean shouldApply(LivingEntity entity, float tickProgress) {
            return entity.hasStatusEffect(this.getStatusEffect());
        }

        default float applyColorModifier(LivingEntity entity, StatusEffectInstance effect, float defaultModifier, float tickProgress) {
            StatusEffectInstance statusEffectInstance = entity.getStatusEffect(this.getStatusEffect());
            if (statusEffectInstance != null) {
                if (statusEffectInstance.isDurationBelow(19)) {
                    defaultModifier = 1.0F - statusEffectInstance.getDuration() / 20.0F;
                } else {
                    defaultModifier = 0.0F;
                }
            }

            return defaultModifier;
        }
    }
}

