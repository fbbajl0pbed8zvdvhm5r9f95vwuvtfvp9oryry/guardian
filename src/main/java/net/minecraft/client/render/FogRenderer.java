package net.minecraft.client.render;

import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import org.lwjgl.opengl.GL;

@Environment(EnvType.CLIENT)
public class FogRenderer {
    private final FloatBuffer blackBuffer = MemoryTracker.createFloatBuffer(16);
    private final FloatBuffer colorBuffer = MemoryTracker.createFloatBuffer(16);
    private float fogRed;
    private float fogGreen;
    private float fogBlue;
    private float fogBrightness;
    private float oldFogBrightness;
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

    public void tick() {
        this.fogBrightness = this.oldFogBrightness;
        float f = this.minecraft.world.getBrightness(new BlockPos(this.minecraft.getCamera()));
        float g = this.minecraft.options.viewDistance / 32.0F;
        float h = f * (1.0F - g) + g;
        this.oldFogBrightness = this.oldFogBrightness + (h - this.oldFogBrightness) * 0.1F;
    }

    public void setupClearColor(float f) {
        World world = this.minecraft.world;
        Entity entity = this.minecraft.getCamera();
        BlockState blockState = Camera.getBlockInside(this.minecraft.world, entity, f);
        FluidState fluidState = blockState.getFluidState();
        if (fluidState.getFluid() == Fluids.EMPTY) {
            this.updateColorForWater(entity, world, f);
        } else if (fluidState.getFluid() == Fluids.WATER) {
            this.fogRed = 0.6F;
            this.fogGreen = 0.1F;
            this.fogBlue = 0.0F;
            this.biomeChangedTime = -1L;
        } else {
            this.updateColorForLand(entity, world, f);
            this.biomeChangedTime = -1L;
        }

        float g = this.fogBrightness + (this.oldFogBrightness - this.fogBrightness) * f;
        this.fogRed *= g;
        this.fogGreen *= g;
        this.fogBlue *= g;
        double d = (entity.prevY + (entity.y - entity.prevY) * f) * world.dimension.getFogSize();
        if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.BLINDNESS)) {
            int i = ((LivingEntity)entity).getEffectInstance(StatusEffects.BLINDNESS).getDuration();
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
            float h = this.gameRenderer.getSkyDarkness(f);
            this.fogRed = this.fogRed * (1.0F - h) + this.fogRed * 0.7F * h;
            this.fogGreen = this.fogGreen * (1.0F - h) + this.fogGreen * 0.6F * h;
            this.fogBlue = this.fogBlue * (1.0F - h) + this.fogBlue * 0.6F * h;
        }

        if (blockState.getFluidState().getFluid() == Fluids.EMPTY) {
            float j = 0.0F;
            if (entity instanceof LocalClientPlayerEntity) {
                LocalClientPlayerEntity localClientPlayerEntity = (LocalClientPlayerEntity)entity;
                j = localClientPlayerEntity.getUnderwaterVisibility();
            }

            float k = 1.0F / this.fogRed;
            if (k > 1.0F / this.fogGreen) {
                k = 1.0F / this.fogGreen;
            }

            if (k > 1.0F / this.fogBlue) {
                k = 1.0F / this.fogBlue;
            }

            this.fogRed = this.fogRed * (1.0F - j) + this.fogRed * k * j;
            this.fogGreen = this.fogGreen * (1.0F - j) + this.fogGreen * k * j;
            this.fogBlue = this.fogBlue * (1.0F - j) + this.fogBlue * k * j;
        } else if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            float l = this.gameRenderer.getNightVisionScale((LivingEntity)entity, f);
            float m = 1.0F / this.fogRed;
            if (m > 1.0F / this.fogGreen) {
                m = 1.0F / this.fogGreen;
            }

            if (m > 1.0F / this.fogBlue) {
                m = 1.0F / this.fogBlue;
            }

            this.fogRed = this.fogRed * (1.0F - l) + this.fogRed * m * l;
            this.fogGreen = this.fogGreen * (1.0F - l) + this.fogGreen * m * l;
            this.fogBlue = this.fogBlue * (1.0F - l) + this.fogBlue * m * l;
        }

        GlStateManager.clearColor(this.fogRed, this.fogGreen, this.fogBlue, 0.0F);
    }

    private void updateColorForLand(Entity entity, World world, float f) {
        float g = 0.25F + 0.75F * this.minecraft.options.viewDistance / 32.0F;
        g = 1.0F - (float)Math.pow(g, 0.25);
        Vec3d vec3d = world.getSkyColor(this.minecraft.getCamera(), f);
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
            float k = (float)entity.getRotationVec(f).dot(vec3d3);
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

    private void updateColorForWater(Entity entity, WorldView worldView, float f) {
        long l = Minecraft.getTime();
        int i = worldView.getBiome(new BlockPos(Camera.getPos(entity, f))).getWaterFogColor();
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
        float g = MathHelper.clamp((float)(l - this.biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
        float h = n + (j - n) * g;
        float q = o + (k - o) * g;
        float r = p + (m - p) * g;
        this.fogRed = h / 255.0F;
        this.fogGreen = q / 255.0F;
        this.fogBlue = r / 255.0F;
        if (this.biomeFogColor != i) {
            this.biomeFogColor = i;
            this.oldBiomeFogColor = MathHelper.floor(h) << 16 | MathHelper.floor(q) << 8 | MathHelper.floor(r);
            this.biomeChangedTime = l;
        }
    }

    public void setupFog(int i, float f) {
        Entity entity = this.minecraft.getCamera();
        this.resetColor(false);
        GlStateManager.normal3f(0.0F, -1.0F, 0.0F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        FluidState fluidState = Camera.getBlockInside(this.minecraft.world, entity, f).getFluidState();
        if (entity instanceof LivingEntity && ((LivingEntity)entity).hasStatusEffect(StatusEffects.BLINDNESS)) {
            float g = 5.0F;
            int j = ((LivingEntity)entity).getEffectInstance(StatusEffects.BLINDNESS).getDuration();
            if (j < 20) {
                g = 5.0F + (this.gameRenderer.getRenderDistance() - 5.0F) * (1.0F - j / 20.0F);
            }

            GlStateManager.fogMode(GlStateManager.FogMode.LINEAR);
            if (i == -1) {
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(g * 0.8F);
            } else {
                GlStateManager.fogStart(g * 0.25F);
                GlStateManager.fogEnd(g);
            }

            if (GL.getCapabilities().GL_NV_fog_distance) {
                GlStateManager.fog(34138, 34139);
            }
        } else if (fluidState.getFluid() == Fluids.EMPTY) {
            GlStateManager.fogMode(GlStateManager.FogMode.EXP2);
            if (entity instanceof LivingEntity) {
                if (entity instanceof LocalClientPlayerEntity) {
                    LocalClientPlayerEntity localClientPlayerEntity = (LocalClientPlayerEntity)entity;
                    float h = 0.05F - localClientPlayerEntity.getUnderwaterVisibility() * localClientPlayerEntity.getUnderwaterVisibility() * 0.03F;
                    Biome biome = localClientPlayerEntity.world.getBiome(new BlockPos(localClientPlayerEntity));
                    if (biome == Biomes.SWAMPLAND || biome == Biomes.MUTATED_SWAMPLAND) {
                        h += 0.005F;
                    }

                    GlStateManager.fogDensity(h);
                } else {
                    GlStateManager.fogDensity(0.05F);
                }
            } else {
                GlStateManager.fogDensity(0.1F);
            }
        } else if (fluidState.getFluid() == Fluids.WATER) {
            GlStateManager.fogMode(GlStateManager.FogMode.EXP);
            GlStateManager.fogDensity(2.0F);
        } else {
            float k = this.gameRenderer.getRenderDistance();
            GlStateManager.fogMode(GlStateManager.FogMode.LINEAR);
            if (i == -1) {
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(k);
            } else {
                GlStateManager.fogStart(k * 0.75F);
                GlStateManager.fogEnd(k);
            }

            if (GL.getCapabilities().GL_NV_fog_distance) {
                GlStateManager.fog(34138, 34139);
            }

            if (this.minecraft.world.dimension.isFogThick((int)entity.x, (int)entity.z) || this.minecraft.gui.getBossEventOverlay().hasFog()) {
                GlStateManager.fogStart(k * 0.05F);
                GlStateManager.fogEnd(Math.min(k, 192.0F) * 0.5F);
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

