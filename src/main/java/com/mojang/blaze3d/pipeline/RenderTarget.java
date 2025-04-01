package com.mojang.blaze3d.pipeline;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderPipelines;

@Environment(EnvType.CLIENT)
public abstract class RenderTarget {
    private static int UNNAMED_RENDER_TARGETS = 0;
    public int width;
    public int height;
    public int viewWidth;
    public int viewHeight;
    protected final String label;
    public final boolean useDepth;
    @Nullable
    protected GpuTexture colorTexture;
    @Nullable
    protected GpuTexture depthTexture;
    public FilterMode filterMode;

    public RenderTarget(@Nullable String string, boolean bl) {
        this.label = string == null ? "FBO " + UNNAMED_RENDER_TARGETS++ : string;
        this.useDepth = bl;
    }

    public void resize(int i, int j) {
        RenderSystem.assertOnRenderThread();
        this.destroyBuffers();
        this.createBuffers(i, j);
    }

    public void destroyBuffers() {
        RenderSystem.assertOnRenderThread();
        if (this.depthTexture != null) {
            this.depthTexture.close();
            this.depthTexture = null;
        }

        if (this.colorTexture != null) {
            this.colorTexture.close();
            this.colorTexture = null;
        }
    }

    public void copyDepthFrom(RenderTarget renderTarget) {
        RenderSystem.assertOnRenderThread();
        if (this.depthTexture == null) {
            throw new IllegalStateException("Trying to copy depth texture to a RenderTarget without a depth texture");
        }

        if (renderTarget.depthTexture == null) {
            throw new IllegalStateException("Trying to copy depth texture from a RenderTarget without a depth texture");
        }

        RenderSystem.getDevice()
            .createCommandEncoder()
            .copyTextureToTexture(renderTarget.depthTexture, this.depthTexture, 0, 0, 0, 0, 0, this.width, this.height);
    }

    public void copyColorAndDepthFrom(RenderTarget renderTarget) {
        RenderSystem.assertOnRenderThread();
        if (this.depthTexture == null || this.colorTexture == null) {
            throw new IllegalStateException("Trying to copy depth texture to a RenderTarget without a depth texture");
        }

        if (renderTarget.depthTexture != null && renderTarget.colorTexture != null) {
            RenderSystem.getDevice()
                .createCommandEncoder()
                .copyTextureToTexture(renderTarget.colorTexture, this.colorTexture, 0, 0, 0, 0, 0, this.width, this.height);
        } else {
            throw new IllegalStateException("Trying to copy depth texture from a RenderTarget without a depth texture");
        }
    }

    public void createBuffers(int i, int j) {
        RenderSystem.assertOnRenderThread();
        int k = RenderSystem.getDevice().getMaxTextureSize();
        if (i > 0 && i <= k && j > 0 && j <= k) {
            this.viewWidth = i;
            this.viewHeight = j;
            this.width = i;
            this.height = j;
            if (this.useDepth) {
                this.depthTexture = RenderSystem.getDevice().createTexture(() -> this.label + " / Depth", TextureFormat.DEPTH32, i, j, 1);
                this.depthTexture.setTextureFilter(FilterMode.NEAREST, false);
                this.depthTexture.setAddressMode(AddressMode.CLAMP_TO_EDGE);
            }

            this.colorTexture = RenderSystem.getDevice().createTexture(() -> this.label + " / Color", TextureFormat.RGBA8, i, j, 1);
            this.colorTexture.setAddressMode(AddressMode.CLAMP_TO_EDGE);
            this.setFilterMode(FilterMode.NEAREST, true);
        } else {
            throw new IllegalArgumentException("Window " + i + "x" + j + " size out of bounds (max. size: " + k + ")");
        }
    }

    public void setFilterMode(FilterMode filterMode) {
        this.setFilterMode(filterMode, false);
    }

    private void setFilterMode(FilterMode filterMode, boolean bl) {
        if (this.colorTexture == null) {
            throw new IllegalStateException("Can't change filter mode, color texture doesn't exist yet");
        }

        if (bl || filterMode != this.filterMode) {
            this.filterMode = filterMode;
            this.colorTexture.setTextureFilter(filterMode, false);
        }
    }

    public void blitToScreen() {
        if (this.colorTexture == null) {
            throw new IllegalStateException("Can't blit to screen, color texture doesn't exist yet");
        }

        RenderSystem.getDevice().createCommandEncoder().presentTexture(this.colorTexture);
    }

    public void blitAndBlendToTexture(GpuTexture gpuTexture) {
        RenderSystem.assertOnRenderThread();
        RenderSystem.AutoStorageIndexBuffer autoStorageIndexBuffer = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer gpuBuffer = autoStorageIndexBuffer.getBuffer(6);
        GpuBuffer gpuBuffer2 = RenderSystem.getQuadVertexBuffer();

        try (RenderPass renderPass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(gpuTexture, OptionalInt.empty())) {
            renderPass.setPipeline(RenderPipelines.ENTITY_OUTLINE_BLIT);
            renderPass.setVertexBuffer(0, gpuBuffer2);
            renderPass.setIndexBuffer(gpuBuffer, autoStorageIndexBuffer.type());
            renderPass.bindSampler("InSampler", this.colorTexture);
            renderPass.drawIndexed(0, 6);
        }
    }

    @Nullable
    public GpuTexture getColorTexture() {
        return this.colorTexture;
    }

    @Nullable
    public GpuTexture getDepthTexture() {
        return this.depthTexture;
    }
}

