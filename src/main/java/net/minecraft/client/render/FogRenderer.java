package net.minecraft.client.render;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.MemoryTracker;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;

@Environment(EnvType.CLIENT)
public class FogRenderer {
    private final FloatBuffer blackBuffer = MemoryTracker.createFloatBuffer(16);
    private final FloatBuffer colorBuffer = MemoryTracker.createFloatBuffer(16);
    private float fogRed;
    private float fogGreen;
    private float fogBlue;
    private float oldFogRed = -1.0F;
    private float oldFogGreen = -1.0F;
    private float oldFogBlue = -1.0F;
    private int biomeFogColor = -1;
    private int oldBiomeFogColor = -1;
    private long biomeChangedTime = -1L;
    private final GameRenderer gameRenderer;
    private final Minecraft minecraft;

    public FogRenderer(GameRenderer gameRenderer) {
        this.gameRenderer = gameRenderer;
        this.minecraft = gameRenderer.getMinecraft();
        ((Buffer)this.blackBuffer.put(0.0F).put(0.0F).put(0.0F).put(1.0F)).flip();
    }

    public void setupClearColor(Camera camera, float f) {
        World world = this.minecraft.world;
        FluidState fluidState = camera.m_18697950();
        if (fluidState.is(FluidTags.WATER)) {
            this.updateColorForWater(camera, world);
        } else if (fluidState.is(FluidTags.LAVA)) {
            this.fogRed = 0.6F;
            this.fogGreen = 0.1F;
            this.fogBlue = 0.0F;
            this.biomeChangedTime = -1L;
        } else {
            this.updateColorForLand(camera, world, f);
            this.biomeChangedTime = -1L;
        }

        double d = camera.m_10610650().y * world.dimension.getFogSize();
        if (camera.m_09950619() instanceof LivingEntity && ((LivingEntity)camera.m_09950619()).hasStatusEffect(StatusEffects.BLINDNESS)) {
            int i = ((LivingEntity)camera.m_09950619()).getEffectInstance(StatusEffects.BLINDNESS).getDuration();
            if (i < 20) {
                d *= 1.0F - i / 20.0F;
            } else {
                d = 0.0;
            }
        }

        if (d < 1.0) {
            if (d < 0.0) {
                d = 0.0;
            }

            d *= d;
            this.fogRed = (float)(this.fogRed * d);
            this.fogGreen = (float)(this.fogGreen * d);
            this.fogBlue = (float)(this.fogBlue * d);
        }

        if (this.gameRenderer.getSkyDarkness(f) > 0.0F) {
            float g = this.gameRenderer.getSkyDarkness(f);
            this.fogRed = this.fogRed * (1.0F - g) + this.fogRed * 0.7F * g;
            this.fogGreen = this.fogGreen * (1.0F - g) + this.fogGreen * 0.6F * g;
            this.fogBlue = this.fogBlue * (1.0F - g) + this.fogBlue * 0.6F * g;
        }

        if (fluidState.is(FluidTags.WATER)) {
            float h = 0.0F;
            if (camera.m_09950619() instanceof LocalClientPlayerEntity) {
                LocalClientPlayerEntity localClientPlayerEntity = (LocalClientPlayerEntity)camera.m_09950619();
                h = localClientPlayerEntity.getUnderwaterVisibility();
            }

            float j = 1.0F / this.fogRed;
            if (j > 1.0F / this.fogGreen) {
                j = 1.0F / this.fogGreen;
            }

            if (j > 1.0F / this.fogBlue) {
                j = 1.0F / this.fogBlue;
            }

            this.fogRed = this.fogRed * (1.0F - h) + this.fogRed * j * h;
            this.fogGreen = this.fogGreen * (1.0F - h) + this.fogGreen * j * h;
            this.fogBlue = this.fogBlue * (1.0F - h) + this.fogBlue * j * h;
        } else if (camera.m_09950619() instanceof LivingEntity && ((LivingEntity)camera.m_09950619()).hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            float k = this.gameRenderer.getNightVisionScale((LivingEntity)camera.m_09950619(), f);
            float l = 1.0F / this.fogRed;
            if (l > 1.0F / this.fogGreen) {
                l = 1.0F / this.fogGreen;
            }

            if (l > 1.0F / this.fogBlue) {
                l = 1.0F / this.fogBlue;
            }

            this.fogRed = this.fogRed * (1.0F - k) + this.fogRed * l * k;
            this.fogGreen = this.fogGreen * (1.0F - k) + this.fogGreen * l * k;
            this.fogBlue = this.fogBlue * (1.0F - k) + this.fogBlue * l * k;
        }

        GlStateManager.clearColor(this.fogRed, this.fogGreen, this.fogBlue, 0.0F);
    }

    private void updateColorForLand(Camera camera, World world, float f) {
        float g = 0.25F + 0.75F * this.minecraft.options.viewDistance / 32.0F;
        g = 1.0F - (float)Math.pow(g, 0.25);
        Vec3d vec3d = world.getSkyColor(camera.m_80425967(), f);
        float h = (float)vec3d.x;
        float i = (float)vec3d.y;
        float j = (float)vec3d.z;
        Vec3d vec3d2 = world.getFogColor(f);
        this.fogRed = (float)vec3d2.x;
        this.fogGreen = (float)vec3d2.y;
        this.fogBlue = (float)vec3d2.z;
        if (this.minecraft.options.viewDistance >= 4) {
            double d = MathHelper.sin(world.getSunAngle(f)) > 0.0F ? -1.0 : 1.0;
            Vec3d vec3d3 = new Vec3d(d, 0.0, 0.0);
            float k = (float)camera.m_49958644().dot(vec3d3);
            if (k < 0.0F) {
                k = 0.0F;
            }

            if (k > 0.0F) {
                float[] fs = world.dimension.getSunriseColor(world.getTimeOfDay(f), f);
                if (fs != null) {
                    k *= fs[3];
                    this.fogRed = this.fogRed * (1.0F - k) + fs[0] * k;
                    this.fogGreen = this.fogGreen * (1.0F - k) + fs[1] * k;
                    this.fogBlue = this.fogBlue * (1.0F - k) + fs[2] * k;
                }
            }
        }

        this.fogRed = this.fogRed + (h - this.fogRed) * g;
        this.fogGreen = this.fogGreen + (i - this.fogGreen) * g;
        this.fogBlue = this.fogBlue + (j - this.fogBlue) * g;
        float l = world.getRain(f);
        if (l > 0.0F) {
            float m = 1.0F - l * 0.5F;
            float n = 1.0F - l * 0.4F;
            this.fogRed *= m;
            this.fogGreen *= m;
            this.fogBlue *= n;
        }

        float o = world.getThunder(f);
        if (o > 0.0F) {
            float p = 1.0F - o * 0.5F;
            this.fogRed *= p;
            this.fogGreen *= p;
            this.fogBlue *= p;
        }
    }

    private void updateColorForWater(Camera camera, WorldView worldView) {
        long l = Utils.getTimeMillis();
        int i = worldView.getBiome(new BlockPos(camera.m_10610650())).getWaterFogColor();
        if (this.biomeChangedTime < 0L) {
            this.biomeFogColor = i;
            this.oldBiomeFogColor = i;
            this.biomeChangedTime = l;
        }

        int j = this.biomeFogColor >> 16 & 0xFF;
        int k = this.biomeFogColor >> 8 & 0xFF;
        int m = this.biomeFogColor & 0xFF;
        int n = this.oldBiomeFogColor >> 16 & 0xFF;
        int o = this.oldBiomeFogColor >> 8 & 0xFF;
        int p = this.oldBiomeFogColor & 0xFF;
        float f = MathHelper.clamp((float)(l - this.biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
        float g = MathHelper.m_59757993(f, n, j);
        float h = MathHelper.m_59757993(f, o, k);
        float q = MathHelper.m_59757993(f, p, m);
        this.fogRed = g / 255.0F;
        this.fogGreen = h / 255.0F;
        this.fogBlue = q / 255.0F;
        if (this.biomeFogColor != i) {
            this.biomeFogColor = i;
            this.oldBiomeFogColor = MathHelper.floor(g) << 16 | MathHelper.floor(h) << 8 | MathHelper.floor(q);
            this.biomeChangedTime = l;
        }
    }

    public void setupFog(Camera camera, int i) {
        this.resetColor(false);
        GlStateManager.normal(0.0F, -1.0F, 0.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        FluidState fluidState = camera.m_18697950();
        if (camera.m_09950619() instanceof LivingEntity && ((LivingEntity)camera.m_09950619()).hasStatusEffect(StatusEffects.BLINDNESS)) {
            float f = 5.0F;
            int j = ((LivingEntity)camera.m_09950619()).getEffectInstance(StatusEffects.BLINDNESS).getDuration();
            if (j < 20) {
                f = MathHelper.m_59757993(1.0F - j / 20.0F, 5.0F, this.gameRenderer.getRenderDistance());
            }

            GlStateManager.setFogMode(GlStateManager.FogMode.LINEAR);
            if (i == -1) {
                GlStateManager.setFogStart(0.0F);
                GlStateManager.setFogEnd(f * 0.8F);
            } else {
                GlStateManager.setFogStart(f * 0.25F);
                GlStateManager.setFogEnd(f);
            }

            GLX.m_07228859();
        } else if (fluidState.is(FluidTags.WATER)) {
            GlStateManager.setFogMode(GlStateManager.FogMode.EXP2);
            if (camera.m_09950619() instanceof LivingEntity) {
                if (camera.m_09950619() instanceof LocalClientPlayerEntity) {
                    LocalClientPlayerEntity localClientPlayerEntity = (LocalClientPlayerEntity)camera.m_09950619();
                    float g = 0.05F - localClientPlayerEntity.getUnderwaterVisibility() * localClientPlayerEntity.getUnderwaterVisibility() * 0.03F;
                    Biome biome = localClientPlayerEntity.world.getBiome(new BlockPos(localClientPlayerEntity));
                    if (biome == Biomes.SWAMPLAND || biome == Biomes.MUTATED_SWAMPLAND) {
                        g += 0.005F;
                    }

                    GlStateManager.setFogDensity(g);
                } else {
                    GlStateManager.setFogDensity(0.05F);
                }
            } else {
                GlStateManager.setFogDensity(0.1F);
            }
        } else if (fluidState.is(FluidTags.LAVA)) {
            GlStateManager.setFogMode(GlStateManager.FogMode.EXP);
            GlStateManager.setFogDensity(2.0F);
        } else {
            float h = this.gameRenderer.getRenderDistance();
            GlStateManager.setFogMode(GlStateManager.FogMode.LINEAR);
            if (i == -1) {
                GlStateManager.setFogStart(0.0F);
                GlStateManager.setFogEnd(h);
            } else {
                GlStateManager.setFogStart(h * 0.75F);
                GlStateManager.setFogEnd(h);
            }

            GLX.m_07228859();
            if (this.minecraft.world.dimension.isFogThick(MathHelper.floor(camera.m_10610650().x), MathHelper.floor(camera.m_10610650().z))
                || this.minecraft.gui.getBossEventOverlay().hasFog()) {
                GlStateManager.setFogStart(h * 0.05F);
                GlStateManager.setFogEnd(Math.min(h, 192.0F) * 0.5F);
            }
        }

        GlStateManager.enableColorMaterial();
        GlStateManager.enableFog();
        GlStateManager.colorMaterial(1028, 4608);
    }

    public void resetColor(boolean bl) {
        if (bl) {
            GlStateManager.fog(2918, this.blackBuffer);
        } else {
            GlStateManager.fog(2918, this.updateColorBuffer());
        }
    }

    private FloatBuffer updateColorBuffer() {
        if (this.oldFogRed != this.fogRed || this.oldFogGreen != this.fogGreen || this.oldFogBlue != this.fogBlue) {
            ((Buffer)this.colorBuffer).clear();
            this.colorBuffer.put(this.fogRed).put(this.fogGreen).put(this.fogBlue).put(1.0F);
            ((Buffer)this.colorBuffer).flip();
            this.oldFogRed = this.fogRed;
            this.oldFogGreen = this.fogGreen;
            this.oldFogBlue = this.fogBlue;
        }

        return this.colorBuffer;
    }
}

