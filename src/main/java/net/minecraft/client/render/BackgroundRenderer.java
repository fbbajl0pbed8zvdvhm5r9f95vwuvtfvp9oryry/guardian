package net.minecraft.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3f;
import net.minecraft.util.registry.RegistryEntry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeAccess;

@Environment(EnvType.CLIENT)
public class BackgroundRenderer {
    private static final int field_32685 = 96;
    public static final float field_32684 = 5000.0F;
    private static float red;
    private static float green;
    private static float blue;
    private static int waterFogColor = -1;
    private static int nextWaterFogColor = -1;
    private static long lastWaterFogColorUpdateTime = -1L;

    public static void render(Camera camera, float tickDelta, ClientWorld world, int i, float f) {
        CameraSubmersionType cameraSubmersionType = camera.getSubmersionType();
        Entity entity = camera.getFocusedEntity();
        if (cameraSubmersionType == CameraSubmersionType.WATER) {
            long l = Util.getMeasuringTimeMs();
            int j = world.getBiome(new BlockPos(camera.getPos())).value().getWaterFogColor();
            if (lastWaterFogColorUpdateTime < 0L) {
                waterFogColor = j;
                nextWaterFogColor = j;
                lastWaterFogColorUpdateTime = l;
            }

            int k = waterFogColor >> 16 & 0xFF;
            int m = waterFogColor >> 8 & 0xFF;
            int n = waterFogColor & 0xFF;
            int o = nextWaterFogColor >> 16 & 0xFF;
            int p = nextWaterFogColor >> 8 & 0xFF;
            int q = nextWaterFogColor & 0xFF;
            float g = MathHelper.clamp((float)(l - lastWaterFogColorUpdateTime) / 5000.0F, 0.0F, 1.0F);
            float h = MathHelper.lerp(g, o, k);
            float r = MathHelper.lerp(g, p, m);
            float s = MathHelper.lerp(g, q, n);
            red = h / 255.0F;
            green = r / 255.0F;
            blue = s / 255.0F;
            if (waterFogColor != j) {
                waterFogColor = j;
                nextWaterFogColor = MathHelper.floor(h) << 16 | MathHelper.floor(r) << 8 | MathHelper.floor(s);
                lastWaterFogColorUpdateTime = l;
            }
        } else if (cameraSubmersionType == CameraSubmersionType.LAVA) {
            red = 0.6F;
            green = 0.1F;
            blue = 0.0F;
            lastWaterFogColorUpdateTime = -1L;
        } else if (cameraSubmersionType == CameraSubmersionType.POWDER_SNOW) {
            red = 0.623F;
            green = 0.734F;
            blue = 0.785F;
            lastWaterFogColorUpdateTime = -1L;
            RenderSystem.clearColor(red, green, blue, 0.0F);
        } else {
            float t = 0.25F + 0.75F * i / 32.0F;
            t = 1.0F - (float)Math.pow(t, 0.25);
            Vec3d vec3d = world.getSkyColor(camera.getPos(), tickDelta);
            float u = (float)vec3d.x;
            float v = (float)vec3d.y;
            float w = (float)vec3d.z;
            float x = MathHelper.clamp(MathHelper.cos(world.getSkyAngle(tickDelta) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeAccess biomeAccess = world.getBiomeAccess();
            Vec3d vec3d2 = camera.getPos().subtract(2.0, 2.0, 2.0).multiply(0.25);
            Vec3d vec3d3 = CubicSampler.sampleColor(
                vec3d2,
                (ix, j, k) -> world.getDimensionEffects().adjustFogColor(Vec3d.unpackRgb(biomeAccess.getBiomeForNoiseGen(ix, j, k).value().getFogColor()), x)
            );
            red = (float)vec3d3.getX();
            green = (float)vec3d3.getY();
            blue = (float)vec3d3.getZ();
            if (i >= 4) {
                float y = MathHelper.sin(world.getSkyAngleRadians(tickDelta)) > 0.0F ? -1.0F : 1.0F;
                Vec3f vec3f = new Vec3f(y, 0.0F, 0.0F);
                float z = camera.getHorizontalPlane().dot(vec3f);
                if (z < 0.0F) {
                    z = 0.0F;
                }

                if (z > 0.0F) {
                    float[] fs = world.getDimensionEffects().getFogColorOverride(world.getSkyAngle(tickDelta), tickDelta);
                    if (fs != null) {
                        z *= fs[3];
                        red = red * (1.0F - z) + fs[0] * z;
                        green = green * (1.0F - z) + fs[1] * z;
                        blue = blue * (1.0F - z) + fs[2] * z;
                    }
                }
            }

            red = red + (u - red) * t;
            green = green + (v - green) * t;
            blue = blue + (w - blue) * t;
            float ab = world.getRainGradient(tickDelta);
            if (ab > 0.0F) {
                float bb = 1.0F - ab * 0.5F;
                float cb = 1.0F - ab * 0.4F;
                red *= bb;
                green *= bb;
                blue *= cb;
            }

            float db = world.getThunderGradient(tickDelta);
            if (db > 0.0F) {
                float eb = 1.0F - db * 0.5F;
                red *= eb;
                green *= eb;
                blue *= eb;
            }

            lastWaterFogColorUpdateTime = -1L;
        }

        float fb = ((float)camera.getPos().y - world.getBottomY()) * world.getLevelProperties().getHorizonShadingRatio();
        if (camera.getFocusedEntity() instanceof LivingEntity && ((LivingEntity)camera.getFocusedEntity()).hasStatusEffect(StatusEffects.BLINDNESS)) {
            int gb = ((LivingEntity)camera.getFocusedEntity()).getStatusEffect(StatusEffects.BLINDNESS).getDuration();
            if (gb < 20) {
                fb = 1.0F - gb / 20.0F;
            } else {
                fb = 0.0F;
            }
        }

        if (fb < 1.0F && cameraSubmersionType != CameraSubmersionType.LAVA && cameraSubmersionType != CameraSubmersionType.POWDER_SNOW) {
            if (fb < 0.0F) {
                fb = 0.0F;
            }

            fb *= fb;
            red *= fb;
            green *= fb;
            blue *= fb;
        }

        if (f > 0.0F) {
            red = red * (1.0F - f) + red * 0.7F * f;
            green = green * (1.0F - f) + green * 0.6F * f;
            blue = blue * (1.0F - f) + blue * 0.6F * f;
        }

        float hb;
        if (cameraSubmersionType == CameraSubmersionType.WATER) {
            if (entity instanceof ClientPlayerEntity) {
                hb = ((ClientPlayerEntity)entity).getUnderwaterVisibility();
            } else {
                hb = 1.0F;
            }
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            hb = GameRenderer.getNightVisionStrength((LivingEntity)entity, tickDelta);
        } else {
            hb = 0.0F;
        }

        if (red != 0.0F && green != 0.0F && blue != 0.0F) {
            float lb = Math.min(1.0F / red, Math.min(1.0F / green, 1.0F / blue));
            red = red * (1.0F - hb) + red * lb * hb;
            green = green * (1.0F - hb) + green * lb * hb;
            blue = blue * (1.0F - hb) + blue * lb * hb;
        }

        RenderSystem.clearColor(red, green, blue, 0.0F);
    }

    public static void clearFog() {
        RenderSystem.setShaderFogStart(Float.MAX_VALUE);
    }

    public static void applyFog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance, boolean thickFog) {
        CameraSubmersionType cameraSubmersionType = camera.getSubmersionType();
        Entity entity = camera.getFocusedEntity();
        FogShape fogShape = FogShape.SPHERE;
        float f;
        float g;
        if (cameraSubmersionType == CameraSubmersionType.LAVA) {
            if (entity.isSpectator()) {
                f = -8.0F;
                g = viewDistance * 0.5F;
            } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
                f = 0.0F;
                g = 3.0F;
            } else {
                f = 0.25F;
                g = 1.0F;
            }
        } else if (cameraSubmersionType == CameraSubmersionType.POWDER_SNOW) {
            if (entity.isSpectator()) {
                f = -8.0F;
                g = viewDistance * 0.5F;
            } else {
                f = 0.0F;
                g = 2.0F;
            }
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.BLINDNESS)) {
            int p = ((LivingEntity)entity).getStatusEffect(StatusEffects.BLINDNESS).getDuration();
            float q = MathHelper.lerp(Math.min(1.0F, p / 20.0F), viewDistance, 5.0F);
            if (fogType == BackgroundRenderer.FogType.FOG_SKY) {
                f = 0.0F;
                g = q * 0.8F;
            } else {
                f = cameraSubmersionType == CameraSubmersionType.WATER ? -4.0F : q * 0.25F;
                g = q;
            }
        } else if (cameraSubmersionType == CameraSubmersionType.WATER) {
            f = -8.0F;
            g = 96.0F;
            if (entity instanceof ClientPlayerEntity clientPlayerEntity) {
                g *= Math.max(0.25F, clientPlayerEntity.getUnderwaterVisibility());
                RegistryEntry<Biome> registryEntry = clientPlayerEntity.world.getBiome(clientPlayerEntity.getBlockPos());
                if (Biome.getCategory(registryEntry) == Biome.Category.SWAMP) {
                    g *= 0.85F;
                }
            }

            if (g > viewDistance) {
                g = viewDistance;
                fogShape = FogShape.CYLINDER;
            }
        } else if (thickFog) {
            f = viewDistance * 0.05F;
            g = Math.min(viewDistance, 192.0F) * 0.5F;
        } else if (fogType == BackgroundRenderer.FogType.FOG_SKY) {
            f = 0.0F;
            g = viewDistance;
            fogShape = FogShape.CYLINDER;
        } else {
            float bb = MathHelper.clamp(viewDistance / 10.0F, 4.0F, 64.0F);
            f = viewDistance - bb;
            g = viewDistance;
            fogShape = FogShape.CYLINDER;
        }

        RenderSystem.setShaderFogStart(f);
        RenderSystem.setShaderFogEnd(g);
        RenderSystem.setShaderFogShape(fogShape);
    }

    public static void setFogBlack() {
        RenderSystem.setShaderFogColor(red, green, blue);
    }

    @Environment(EnvType.CLIENT)
    public enum FogType {
        FOG_SKY,
        FOG_TERRAIN;
    }
}

