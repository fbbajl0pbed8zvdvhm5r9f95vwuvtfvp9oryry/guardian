package net.minecraft.client.renderer;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.buffers.Std140SizeCalculator;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.OptionalInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.dimension.DimensionType;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class LightTexture implements AutoCloseable {
    public static final int FULL_BRIGHT = 15728880;
    public static final int FULL_SKY = 15728640;
    public static final int FULL_BLOCK = 240;
    private static final int TEXTURE_SIZE = 16;
    private static final int LIGHTMAP_UBO_SIZE = new Std140SizeCalculator()
        .putFloat()
        .putFloat()
        .putFloat()
        .putFloat()
        .putFloat()
        .putFloat()
        .putFloat()
        .putVec3()
        .putVec3()
        .get();
    private static final Vector3f END_FLASH_SKY_LIGHT_COLOR = new Vector3f(0.9F, 0.5F, 1.0F);
    private final GpuTexture texture;
    private final GpuTextureView textureView;
    private boolean updateLightTexture;
    private float blockLightRedFlicker;
    private final GameRenderer renderer;
    private final Minecraft minecraft;
    private final MappableRingBuffer ubo;

    public LightTexture(GameRenderer gameRenderer, Minecraft minecraft) {
        this.renderer = gameRenderer;
        this.minecraft = minecraft;
        GpuDevice gpuDevice = RenderSystem.getDevice();
        this.texture = gpuDevice.createTexture("Light Texture", 12, TextureFormat.RGBA8, 16, 16, 1, 1);
        this.textureView = gpuDevice.createTextureView(this.texture);
        gpuDevice.createCommandEncoder().clearColorTexture(this.texture, -1);
        this.ubo = new MappableRingBuffer(() -> "Lightmap UBO", 130, LIGHTMAP_UBO_SIZE);
    }

    public GpuTextureView getTextureView() {
        return this.textureView;
    }

    @Override
    public void close() {
        this.texture.close();
        this.textureView.close();
        this.ubo.close();
    }

    public void tick() {
        this.blockLightRedFlicker = this.blockLightRedFlicker + (float)((Math.random() - Math.random()) * Math.random() * Math.random() * 0.1);
        this.blockLightRedFlicker *= 0.9F;
        this.updateLightTexture = true;
    }

    public void turnOffLightLayer() {
        RenderSystem.setShaderTexture(2, null, null);
    }

    public void turnOnLightLayer() {
        RenderSystem.setShaderTexture(2, this.textureView, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));
    }

    private float calculateDarknessScale(LivingEntity livingEntity, float f, float g) {
        float h = 0.45F * f;
        return Math.max(0.0F, Mth.cos((livingEntity.tickCount - g) * (float) Math.PI * 0.025F) * h);
    }

    public void updateLightTexture(float f) {
        if (this.updateLightTexture) {
            this.updateLightTexture = false;
            ProfilerFiller profilerFiller = Profiler.get();
            profilerFiller.push("lightTex");
            ClientLevel clientLevel = this.minecraft.level;
            if (clientLevel != null) {
                float g = clientLevel.getSkyDarken(1.0F);
                float i;
                Vector3f vector3f;
                if (clientLevel.effects().hasEndFlashes()) {
                    vector3f = new Vector3f(0.99F, 1.12F, 1.0F);
                    EndFlashState endFlashState = clientLevel.endFlashState();
                    if (endFlashState != null && !this.minecraft.options.hideLightningFlash().get()) {
                        float h = endFlashState.getIntensity(f);
                        if (this.minecraft.gui.getBossOverlay().shouldCreateWorldFog()) {
                            i = h / 3.0F;
                        } else {
                            i = h;
                        }
                    } else {
                        i = 0.0F;
                    }
                } else {
                    vector3f = new Vector3f(1.0F, 1.0F, 1.0F);
                    if (clientLevel.getSkyFlashTime() > 0) {
                        i = 1.0F;
                    } else {
                        i = g * 0.95F + 0.05F;
                    }
                }

                float n = this.minecraft.options.darknessEffectScale().get().floatValue();
                float o = this.minecraft.player.getEffectBlendFactor(MobEffects.DARKNESS, f) * n;
                float p = this.calculateDarknessScale(this.minecraft.player, o, f) * n;
                float q = this.minecraft.player.getWaterVision();
                float r;
                if (this.minecraft.player.hasEffect(MobEffects.NIGHT_VISION)) {
                    r = GameRenderer.getNightVisionScale(this.minecraft.player, f);
                } else if (q > 0.0F && this.minecraft.player.hasEffect(MobEffects.CONDUIT_POWER)) {
                    r = q;
                } else {
                    r = 0.0F;
                }

                Vector3f vector3f3;
                if (clientLevel.effects().hasEndFlashes()) {
                    vector3f3 = END_FLASH_SKY_LIGHT_COLOR;
                } else {
                    vector3f3 = new Vector3f(g, g, 1.0F).lerp(new Vector3f(1.0F, 1.0F, 1.0F), 0.35F);
                }

                float u = this.blockLightRedFlicker + 1.5F;
                float v = clientLevel.dimensionType().ambientLight();
                float w = this.minecraft.options.gamma().get().floatValue();
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

                try (GpuBuffer.MappedView mappedView = commandEncoder.mapBuffer(this.ubo.currentBuffer(), false, true)) {
                    Std140Builder.intoBuffer(mappedView.data())
                        .putFloat(v)
                        .putFloat(i)
                        .putFloat(u)
                        .putFloat(r)
                        .putFloat(p)
                        .putFloat(this.renderer.getDarkenWorldAmount(f))
                        .putFloat(Math.max(0.0F, w - o))
                        .putVec3(vector3f3)
                        .putVec3(vector3f);
                }

                try (RenderPass renderPass = commandEncoder.createRenderPass(() -> "Update light", this.textureView, OptionalInt.empty())) {
                    renderPass.setPipeline(RenderPipelines.LIGHTMAP);
                    RenderSystem.bindDefaultUniforms(renderPass);
                    renderPass.setUniform("LightmapInfo", this.ubo.currentBuffer());
                    renderPass.draw(0, 3);
                }

                this.ubo.rotate();
                profilerFiller.pop();
            }
        }
    }

    public static float getBrightness(DimensionType dimensionType, int i) {
        return getBrightness(dimensionType.ambientLight(), i);
    }

    public static float getBrightness(float f, int i) {
        float g = i / 15.0F;
        float h = g / (4.0F - 3.0F * g);
        return Mth.lerp(f, h, 1.0F);
    }

    public static int pack(int i, int j) {
        return i << 4 | j << 20;
    }

    public static int block(int i) {
        return i >>> 4 & 15;
    }

    public static int sky(int i) {
        return i >>> 20 & 15;
    }

    public static int lightCoordsWithEmission(int i, int j) {
        if (j == 0) {
            return i;
        }

        int k = Math.max(sky(i), j);
        int l = Math.max(block(i), j);
        return pack(l, k);
    }
}

