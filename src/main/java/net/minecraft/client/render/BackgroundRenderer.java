package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.CubicSampler;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.dimension.Dimension;

@Environment(EnvType.CLIENT)
public class BackgroundRenderer {
    private static float red;
    private static float green;
    private static float blue;
    private static int waterFogColor = -1;
    private static int nextWaterFogColor = -1;
    private static long lastWaterFogColorUpdateTime = -1L;

    public static void render(Camera camera, float f, ClientWorld clientWorld, int i, float g) {
        FluidState fluidState = camera.getSubmergedFluidState();
        if (fluidState.matches(FluidTags.WATER)) {
            long l = Util.getMeasuringTimeMs();
            int j = clientWorld.getBiome(new BlockPos(camera.getPos())).getWaterFogColor();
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
            float h = MathHelper.clamp((float)(l - lastWaterFogColorUpdateTime) / 5000.0F, 0.0F, 1.0F);
            float r = MathHelper.lerp(h, o, k);
            float s = MathHelper.lerp(h, p, m);
            float t = MathHelper.lerp(h, q, n);
            red = r / 255.0F;
            green = s / 255.0F;
            blue = t / 255.0F;
            if (waterFogColor != j) {
                waterFogColor = j;
                nextWaterFogColor = MathHelper.floor(r) << 16 | MathHelper.floor(s) << 8 | MathHelper.floor(t);
                lastWaterFogColorUpdateTime = l;
            }
        } else if (fluidState.matches(FluidTags.LAVA)) {
            red = 0.6F;
            green = 0.1F;
            blue = 0.0F;
            lastWaterFogColorUpdateTime = -1L;
        } else {
            float u = 0.25F + 0.75F * i / 32.0F;
            u = 1.0F - (float)Math.pow(u, 0.25);
            Vec3d vec3d = clientWorld.method_23777(camera.getBlockPos(), f);
            float v = (float)vec3d.x;
            float w = (float)vec3d.y;
            float x = (float)vec3d.z;
            float y = MathHelper.clamp(MathHelper.cos(clientWorld.getSkyAngle(f) * (float) (Math.PI * 2)) * 2.0F + 0.5F, 0.0F, 1.0F);
            BiomeAccess biomeAccess = clientWorld.getBiomeAccess();
            Dimension dimension = clientWorld.getDimension();
            Vec3d vec3d2 = camera.getPos().subtract(2.0, 2.0, 2.0).multiply(0.25);
            Vec3d vec3d3 = CubicSampler.sampleColor(
                vec3d2, (ix, j, k) -> dimension.modifyFogColor(Vec3d.unpackRgb(biomeAccess.getBiomeForNoiseGen(ix, j, k).getFogColor()), y)
            );
            red = (float)vec3d3.getX();
            green = (float)vec3d3.getY();
            blue = (float)vec3d3.getZ();
            if (i >= 4) {
                float z = MathHelper.sin(clientWorld.getSkyAngleRadians(f)) > 0.0F ? -1.0F : 1.0F;
                Vector3f vector3f = new Vector3f(z, 0.0F, 0.0F);
                float ab = camera.getHorizontalPlane().dot(vector3f);
                if (ab < 0.0F) {
                    ab = 0.0F;
                }

                if (ab > 0.0F) {
                    float[] fs = clientWorld.dimension.getBackgroundColor(clientWorld.getSkyAngle(f), f);
                    if (fs != null) {
                        ab *= fs[3];
                        red = red * (1.0F - ab) + fs[0] * ab;
                        green = green * (1.0F - ab) + fs[1] * ab;
                        blue = blue * (1.0F - ab) + fs[2] * ab;
                    }
                }
            }

            red = red + (v - red) * u;
            green = green + (w - green) * u;
            blue = blue + (x - blue) * u;
            float bb = clientWorld.getRainGradient(f);
            if (bb > 0.0F) {
                float cb = 1.0F - bb * 0.5F;
                float db = 1.0F - bb * 0.4F;
                red *= cb;
                green *= cb;
                blue *= db;
            }

            float eb = clientWorld.getThunderGradient(f);
            if (eb > 0.0F) {
                float fb = 1.0F - eb * 0.5F;
                red *= fb;
                green *= fb;
                blue *= fb;
            }

            lastWaterFogColorUpdateTime = -1L;
        }

        double d = camera.getPos().y * clientWorld.dimension.getHorizonShadingRatio();
        if (camera.getFocusedEntity() instanceof LivingEntity && ((LivingEntity)camera.getFocusedEntity()).hasStatusEffect(StatusEffects.BLINDNESS)) {
            int gb = ((LivingEntity)camera.getFocusedEntity()).getStatusEffect(StatusEffects.BLINDNESS).getDuration();
            if (gb < 20) {
                d *= 1.0F - gb / 20.0F;
            } else {
                d = 0.0;
            }
        }

        if (d < 1.0) {
            if (d < 0.0) {
                d = 0.0;
            }

            d *= d;
            red = (float)(red * d);
            green = (float)(green * d);
            blue = (float)(blue * d);
        }

        if (g > 0.0F) {
            red = red * (1.0F - g) + red * 0.7F * g;
            green = green * (1.0F - g) + green * 0.6F * g;
            blue = blue * (1.0F - g) + blue * 0.6F * g;
        }

        if (fluidState.matches(FluidTags.WATER)) {
            float hb = 0.0F;
            if (camera.getFocusedEntity() instanceof ClientPlayerEntity) {
                ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)camera.getFocusedEntity();
                hb = clientPlayerEntity.getUnderwaterVisibility();
            }

            float ib = Math.min(1.0F / red, Math.min(1.0F / green, 1.0F / blue));
            red = red * (1.0F - hb) + red * ib * hb;
            green = green * (1.0F - hb) + green * ib * hb;
            blue = blue * (1.0F - hb) + blue * ib * hb;
        } else if (camera.getFocusedEntity() instanceof LivingEntity && ((LivingEntity)camera.getFocusedEntity()).hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            float jb = GameRenderer.getNightVisionStrength((LivingEntity)camera.getFocusedEntity(), f);
            float kb = Math.min(1.0F / red, Math.min(1.0F / green, 1.0F / blue));
            red = red * (1.0F - jb) + red * kb * jb;
            green = green * (1.0F - jb) + green * kb * jb;
            blue = blue * (1.0F - jb) + blue * kb * jb;
        }

        RenderSystem.clearColor(red, green, blue, 0.0F);
    }

    public static void method_23792() {
        RenderSystem.fogDensity(0.0F);
        RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
    }

    public static void applyFog(Camera camera, BackgroundRenderer.FogType fogType, float viewDistance, boolean thickFog) {
        FluidState fluidState = camera.getSubmergedFluidState();
        Entity entity = camera.getFocusedEntity();
        boolean bl = fluidState.getFluid() != Fluids.EMPTY;
        if (bl) {
            float f = 1.0F;
            if (fluidState.matches(FluidTags.WATER)) {
                f = 0.05F;
                if (entity instanceof ClientPlayerEntity) {
                    ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)entity;
                    f -= clientPlayerEntity.getUnderwaterVisibility() * clientPlayerEntity.getUnderwaterVisibility() * 0.03F;
                    Biome biome = clientPlayerEntity.world.getBiome(clientPlayerEntity.getSenseCenterPos());
                    if (biome == Biomes.SWAMP || biome == Biomes.SWAMP_HILLS) {
                        f += 0.005F;
                    }
                }
            } else if (fluidState.matches(FluidTags.LAVA)) {
                f = 2.0F;
            }

            RenderSystem.fogDensity(f);
            RenderSystem.fogMode(GlStateManager.FogMode.EXP2);
        } else {
            float h;
            float j;
            if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.BLINDNESS)) {
                int i = ((LivingEntity)entity).getStatusEffect(StatusEffects.BLINDNESS).getDuration();
                float g = MathHelper.lerp(Math.min(1.0F, i / 20.0F), viewDistance, 5.0F);
                if (fogType == BackgroundRenderer.FogType.FOG_SKY) {
                    h = 0.0F;
                    j = g * 0.8F;
                } else {
                    h = g * 0.25F;
                    j = g;
                }
            } else if (thickFog) {
                h = viewDistance * 0.05F;
                j = Math.min(viewDistance, 192.0F) * 0.5F;
            } else if (fogType == BackgroundRenderer.FogType.FOG_SKY) {
                h = 0.0F;
                j = viewDistance;
            } else {
                h = viewDistance * 0.75F;
                j = viewDistance;
            }

            RenderSystem.fogStart(h);
            RenderSystem.fogEnd(j);
            RenderSystem.fogMode(GlStateManager.FogMode.LINEAR);
            RenderSystem.setupNvFogDistance();
        }
    }

    public static void setFogBlack() {
        RenderSystem.fog(2918, red, green, blue, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    public enum FogType {
        FOG_SKY,
        FOG_TERRAIN;
    }
}

