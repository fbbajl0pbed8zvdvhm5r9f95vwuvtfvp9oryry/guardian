package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.DontObfuscate;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
@DontObfuscate
public interface CommandEncoder {
    RenderPass createRenderPass(Supplier<String> label, GpuTextureView colorTextureView, OptionalInt colorClearValue);

    RenderPass createRenderPass(
        Supplier<String> label,
        GpuTextureView colorTextureView,
        OptionalInt colorClearValue,
        @Nullable GpuTextureView depthTextureView,
        OptionalDouble depthClearValue
    );

    void clearColorTexture(GpuTexture texture, int color);

    void clearColorAndDepthTextures(GpuTexture colorTexture, int color, GpuTexture depthTexture, double clearDepth);

    void clearColorAndDepthTextures(
        GpuTexture colorTexture, int clearColor, GpuTexture depthTexture, double clearDepth, int regionX, int regionY, int regionWidth, int regionHeight
    );

    void clearDepthTexture(GpuTexture depthTexture, double clearDepth);

    void writeToBuffer(GpuBufferSlice bufferSlice, ByteBuffer data);

    GpuBuffer.MappedView mapBuffer(GpuBuffer buffer, boolean read, boolean write);

    GpuBuffer.MappedView mapBuffer(GpuBufferSlice bufferSlice, boolean read, boolean write);

    void writeToTexture(GpuTexture texture, NativeImage image);

    void writeToTexture(
        GpuTexture texture,
        NativeImage image,
        int mipLevel,
        int depthOrLayer,
        int dstXOffset,
        int dstYOffset,
        int width,
        int height,
        int srcXOffset,
        int srcYOffset
    );

    void writeToTexture(
        GpuTexture texture, IntBuffer imageData, NativeImage.Format imageFormat, int mipLevel, int depthOrLayer, int x, int y, int width, int height
    );

    void copyTextureToBuffer(GpuTexture texture, GpuBuffer buffer, int offset, Runnable task, int mipLevel);

    void copyTextureToBuffer(GpuTexture texture, GpuBuffer buffer, int offset, Runnable task, int mipLevel, int x, int y, int width, int height);

    void copyTextureToTexture(GpuTexture source, GpuTexture destination, int mipLevel, int x, int y, int sourceX, int sourceY, int width, int height);

    void presentTexture(GpuTextureView textureView);

    GpuFence createFence();
}

