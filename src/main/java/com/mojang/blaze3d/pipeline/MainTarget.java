package com.mojang.blaze3d.pipeline;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.GpuOutOfMemoryException;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MainTarget extends RenderTarget {
    public static final int DEFAULT_WIDTH = 854;
    public static final int DEFAULT_HEIGHT = 480;
    static final MainTarget.Dimension DEFAULT_DIMENSIONS = new MainTarget.Dimension(854, 480);

    public MainTarget(int i, int j) {
        super("Main", true);
        this.createFrameBuffer(i, j);
    }

    private void createFrameBuffer(int i, int j) {
        MainTarget.Dimension dimension = this.allocateAttachments(i, j);
        if (this.colorTexture != null && this.depthTexture != null) {
            this.frameBufferId = GlStateManager.glGenFramebuffers();
            GlStateManager._glBindFramebuffer(36160, this.frameBufferId);
            this.colorTexture.setTextureFilter(FilterMode.NEAREST, false);
            this.colorTexture.setAddressMode(AddressMode.CLAMP_TO_EDGE);
            GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, this.colorTexture.glId(), 0);
            this.colorTexture.setTextureFilter(FilterMode.NEAREST, false);
            this.colorTexture.setAddressMode(AddressMode.CLAMP_TO_EDGE);
            GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, this.depthTexture.glId(), 0);
            GlStateManager._bindTexture(0);
            this.viewWidth = dimension.width;
            this.viewHeight = dimension.height;
            this.width = dimension.width;
            this.height = dimension.height;
            this.checkStatus();
            GlStateManager._glBindFramebuffer(36160, 0);
        } else {
            throw new IllegalStateException("Missing color and/or depth textures");
        }
    }

    private MainTarget.Dimension allocateAttachments(int i, int j) {
        RenderSystem.assertOnRenderThread();

        for (MainTarget.Dimension dimension : MainTarget.Dimension.listWithFallback(i, j)) {
            if (this.colorTexture != null) {
                this.colorTexture.close();
                this.colorTexture = null;
            }

            if (this.depthTexture != null) {
                this.depthTexture.close();
                this.depthTexture = null;
            }

            this.colorTexture = this.allocateColorAttachment(dimension);
            this.depthTexture = this.allocateDepthAttachment(dimension);
            if (this.colorTexture != null && this.depthTexture != null) {
                return dimension;
            }
        }

        throw new RuntimeException(
            "Unrecoverable GL_OUT_OF_MEMORY ("
                + (this.colorTexture == null ? "missing color" : "have color")
                + ", "
                + (this.depthTexture == null ? "missing depth" : "have depth")
                + ")"
        );
    }

    @Nullable
    private GpuTexture allocateColorAttachment(MainTarget.Dimension dimension) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._getError();

        try {
            return new GpuTexture(() -> this.label + " / Color", TextureFormat.RGBA8, dimension.width, dimension.height, 1);
        } catch (GpuOutOfMemoryException gpuOutOfMemoryException) {
            return null;
        }
    }

    @Nullable
    private GpuTexture allocateDepthAttachment(MainTarget.Dimension dimension) {
        RenderSystem.assertOnRenderThread();
        GlStateManager._getError();

        try {
            return new GpuTexture(() -> this.label + " / Depth", TextureFormat.DEPTH32, dimension.width, dimension.height, 1);
        } catch (GpuOutOfMemoryException gpuOutOfMemoryException) {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    static class Dimension {
        public final int width;
        public final int height;

        Dimension(int i, int j) {
            this.width = i;
            this.height = j;
        }

        static List<MainTarget.Dimension> listWithFallback(int i, int j) {
            RenderSystem.assertOnRenderThread();
            int k = RenderSystem.maxSupportedTextureSize();
            return i > 0 && i <= k && j > 0 && j <= k
                ? ImmutableList.of(new MainTarget.Dimension(i, j), MainTarget.DEFAULT_DIMENSIONS)
                : ImmutableList.of(MainTarget.DEFAULT_DIMENSIONS);
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object != null && this.getClass() == object.getClass()) {
                MainTarget.Dimension dimension = (MainTarget.Dimension)object;
                return this.width == dimension.width && this.height == dimension.height;
            } else {
                return false;
            }
        }

        @Override
        public int hashCode() {
            return Objects.hash(this.width, this.height);
        }

        @Override
        public String toString() {
            return this.width + "x" + this.height;
        }
    }
}

