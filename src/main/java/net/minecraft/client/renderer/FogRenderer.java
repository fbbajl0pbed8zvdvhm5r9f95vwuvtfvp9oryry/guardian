package net.minecraft.client.renderer;

import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.MemoryTracker;
import java.nio.FloatBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

@Environment(EnvType.CLIENT)
public class FogRenderer {
    private final FloatBuffer blackBuffer = MemoryTracker.createFloatBuffer(16);
    private final FloatBuffer colorBuffer = MemoryTracker.createFloatBuffer(16);
    private float fogRed;
    private float fogGreen;
    private float fogBlue;
    private float oldRed = -1.0F;
    private float oldGreen = -1.0F;
    private float oldBlue = -1.0F;
    private int targetBiomeFog = -1;
    private int previousBiomeFog = -1;
    private long biomeChangedTime = -1L;
    private final GameRenderer renderer;
    private final Minecraft minecraft;

    public FogRenderer(GameRenderer gameRenderer) {
        this.renderer = gameRenderer;
        this.minecraft = gameRenderer.getMinecraft();
        this.blackBuffer.put(0.0F).put(0.0F).put(0.0F).put(1.0F).flip();
    }

    public void setupClearColor(Camera camera, float f) {
        Level level = this.minecraft.level;
        FluidState fluidState = camera.getFluidInCamera();
        if (fluidState.is(FluidTags.WATER)) {
            this.setWaterFogColor(camera, level);
        } else if (fluidState.is(FluidTags.LAVA)) {
            this.fogRed = 0.6F;
            this.fogGreen = 0.1F;
            this.fogBlue = 0.0F;
            this.biomeChangedTime = -1L;
        } else {
            this.setLandFogColor(camera, level, f);
            this.biomeChangedTime = -1L;
        }

        double d = camera.getPosition().y * level.dimension.getClearColorScale();
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            int i = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (i < 20) {
                d *= (double)(1.0F - (float)i / 20.0F);
            } else {
                d = 0.0;
            }
        }

        if (d < 1.0) {
            if (d < 0.0) {
                d = 0.0;
            }

            d *= d;
            this.fogRed = (float)((double)this.fogRed * d);
            this.fogGreen = (float)((double)this.fogGreen * d);
            this.fogBlue = (float)((double)this.fogBlue * d);
        }

        float h;
        if (this.renderer.getDarkenWorldAmount(f) > 0.0F) {
            h = this.renderer.getDarkenWorldAmount(f);
            this.fogRed = this.fogRed * (1.0F - h) + this.fogRed * 0.7F * h;
            this.fogGreen = this.fogGreen * (1.0F - h) + this.fogGreen * 0.6F * h;
            this.fogBlue = this.fogBlue * (1.0F - h) + this.fogBlue * 0.6F * h;
        }

        float j;
        if (fluidState.is(FluidTags.WATER)) {
            h = 0.0F;
            if (camera.getEntity() instanceof LocalPlayer) {
                LocalPlayer localPlayer = (LocalPlayer)camera.getEntity();
                h = localPlayer.getWaterVision();
            }

            j = 1.0F / this.fogRed;
            if (j > 1.0F / this.fogGreen) {
                j = 1.0F / this.fogGreen;
            }

            if (j > 1.0F / this.fogBlue) {
                j = 1.0F / this.fogBlue;
            }

            this.fogRed = this.fogRed * (1.0F - h) + this.fogRed * j * h;
            this.fogGreen = this.fogGreen * (1.0F - h) + this.fogGreen * j * h;
            this.fogBlue = this.fogBlue * (1.0F - h) + this.fogBlue * j * h;
        } else if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.NIGHT_VISION)) {
            h = this.renderer.getNightVisionScale((LivingEntity)camera.getEntity(), f);
            j = 1.0F / this.fogRed;
            if (j > 1.0F / this.fogGreen) {
                j = 1.0F / this.fogGreen;
            }

            if (j > 1.0F / this.fogBlue) {
                j = 1.0F / this.fogBlue;
            }

            this.fogRed = this.fogRed * (1.0F - h) + this.fogRed * j * h;
            this.fogGreen = this.fogGreen * (1.0F - h) + this.fogGreen * j * h;
            this.fogBlue = this.fogBlue * (1.0F - h) + this.fogBlue * j * h;
        }

        GlStateManager.clearColor(this.fogRed, this.fogGreen, this.fogBlue, 0.0F);
    }

    private void setLandFogColor(Camera camera, Level level, float f) {
        float g = 0.25F + 0.75F * (float)this.minecraft.options.renderDistance / 32.0F;
        g = 1.0F - (float)Math.pow((double)g, 0.25);
        Vec3 vec3 = level.getSkyColor(camera.getBlockPosition(), f);
        float h = (float)vec3.x;
        float i = (float)vec3.y;
        float j = (float)vec3.z;
        Vec3 vec32 = level.getFogColor(f);
        this.fogRed = (float)vec32.x;
        this.fogGreen = (float)vec32.y;
        this.fogBlue = (float)vec32.z;
        if (this.minecraft.options.renderDistance >= 4) {
            double d = Mth.sin(level.getSunAngle(f)) > 0.0F ? -1.0 : 1.0;
            Vec3 vec33 = new Vec3(d, 0.0, 0.0);
            float k = (float)camera.getLookVector().dot(vec33);
            if (k < 0.0F) {
                k = 0.0F;
            }

            if (k > 0.0F) {
                float[] fs = level.dimension.getSunriseColor(level.getTimeOfDay(f), f);
                if (fs != null) {
                    k *= fs[3];
                    this.fogRed = this.fogRed * (1.0F - k) + fs[0] * k;
                    this.fogGreen = this.fogGreen * (1.0F - k) + fs[1] * k;
                    this.fogBlue = this.fogBlue * (1.0F - k) + fs[2] * k;
                }
            }
        }

        this.fogRed += (h - this.fogRed) * g;
        this.fogGreen += (i - this.fogGreen) * g;
        this.fogBlue += (j - this.fogBlue) * g;
        float l = level.getRainLevel(f);
        float o;
        float p;
        if (l > 0.0F) {
            o = 1.0F - l * 0.5F;
            p = 1.0F - l * 0.4F;
            this.fogRed *= o;
            this.fogGreen *= o;
            this.fogBlue *= p;
        }

        o = level.getThunderLevel(f);
        if (o > 0.0F) {
            p = 1.0F - o * 0.5F;
            this.fogRed *= p;
            this.fogGreen *= p;
            this.fogBlue *= p;
        }

    }

    private void setWaterFogColor(Camera camera, LevelReader levelReader) {
        long l = Util.getMillis();
        int i = levelReader.getBiome(new BlockPos(camera.getPosition())).getWaterFogColor();
        if (this.biomeChangedTime < 0L) {
            this.targetBiomeFog = i;
            this.previousBiomeFog = i;
            this.biomeChangedTime = l;
        }

        int j = this.targetBiomeFog >> 16 & 255;
        int k = this.targetBiomeFog >> 8 & 255;
        int m = this.targetBiomeFog & 255;
        int n = this.previousBiomeFog >> 16 & 255;
        int o = this.previousBiomeFog >> 8 & 255;
        int p = this.previousBiomeFog & 255;
        float f = Mth.clamp((float)(l - this.biomeChangedTime) / 5000.0F, 0.0F, 1.0F);
        float g = Mth.lerp(f, (float)n, (float)j);
        float h = Mth.lerp(f, (float)o, (float)k);
        float q = Mth.lerp(f, (float)p, (float)m);
        this.fogRed = g / 255.0F;
        this.fogGreen = h / 255.0F;
        this.fogBlue = q / 255.0F;
        if (this.targetBiomeFog != i) {
            this.targetBiomeFog = i;
            this.previousBiomeFog = Mth.floor(g) << 16 | Mth.floor(h) << 8 | Mth.floor(q);
            this.biomeChangedTime = l;
        }

    }

    public void setupFog(Camera camera, int i) {
        this.resetFogColor(false);
        GlStateManager.normal3f(0.0F, -1.0F, 0.0F);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        FluidState fluidState = camera.getFluidInCamera();
        float h;
        if (camera.getEntity() instanceof LivingEntity && ((LivingEntity)camera.getEntity()).hasEffect(MobEffects.BLINDNESS)) {
            h = 5.0F;
            int j = ((LivingEntity)camera.getEntity()).getEffect(MobEffects.BLINDNESS).getDuration();
            if (j < 20) {
                h = Mth.lerp(1.0F - (float)j / 20.0F, 5.0F, this.renderer.getRenderDistance());
            }

            GlStateManager.fogMode(GlStateManager.FogMode.LINEAR);
            if (i == -1) {
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(h * 0.8F);
            } else {
                GlStateManager.fogStart(h * 0.25F);
                GlStateManager.fogEnd(h);
            }

            GLX.setupNvFogDistance();
        } else if (fluidState.is(FluidTags.WATER)) {
            GlStateManager.fogMode(GlStateManager.FogMode.EXP2);
            if (camera.getEntity() instanceof LivingEntity) {
                if (camera.getEntity() instanceof LocalPlayer) {
                    LocalPlayer localPlayer = (LocalPlayer)camera.getEntity();
                    float g = 0.05F - localPlayer.getWaterVision() * localPlayer.getWaterVision() * 0.03F;
                    Biome biome = localPlayer.level.getBiome(new BlockPos(localPlayer));
                    if (biome == Biomes.SWAMP || biome == Biomes.SWAMP_HILLS) {
                        g += 0.005F;
                    }

                    GlStateManager.fogDensity(g);
                } else {
                    GlStateManager.fogDensity(0.05F);
                }
            } else {
                GlStateManager.fogDensity(0.1F);
            }
        } else if (fluidState.is(FluidTags.LAVA)) {
            GlStateManager.fogMode(GlStateManager.FogMode.EXP);
            GlStateManager.fogDensity(2.0F);
        } else {
            h = this.renderer.getRenderDistance();
            GlStateManager.fogMode(GlStateManager.FogMode.LINEAR);
            if (i == -1) {
                GlStateManager.fogStart(0.0F);
                GlStateManager.fogEnd(h);
            } else {
                GlStateManager.fogStart(h * 0.75F);
                GlStateManager.fogEnd(h);
            }

            GLX.setupNvFogDistance();
            if (this.minecraft.level.dimension.isFoggyAt(Mth.floor(camera.getPosition().x), Mth.floor(camera.getPosition().z)) || this.minecraft.gui.getBossOverlay().shouldCreateWorldFog()) {
                GlStateManager.fogStart(h * 0.05F);
                GlStateManager.fogEnd(Math.min(h, 192.0F) * 0.5F);
            }
        }

        GlStateManager.enableColorMaterial();
        GlStateManager.enableFog();
        GlStateManager.colorMaterial(1028, 4608);
    }

    public void resetFogColor(boolean bl) {
        if (bl) {
            GlStateManager.fog(2918, this.blackBuffer);
        } else {
            GlStateManager.fog(2918, this.updateColorBuffer());
        }

    }

    private FloatBuffer updateColorBuffer() {
        if (this.oldRed != this.fogRed || this.oldGreen != this.fogGreen || this.oldBlue != this.fogBlue) {
            this.colorBuffer.clear();
            this.colorBuffer.put(this.fogRed).put(this.fogGreen).put(this.fogBlue).put(1.0F);
            this.colorBuffer.flip();
            this.oldRed = this.fogRed;
            this.oldGreen = this.fogGreen;
            this.oldBlue = this.fogBlue;
        }

        return this.colorBuffer;
    }
}

