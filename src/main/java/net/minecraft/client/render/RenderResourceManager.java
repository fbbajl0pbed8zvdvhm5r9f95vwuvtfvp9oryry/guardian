package net.minecraft.client.render;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.RenderPass;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.NativeImage;

@Environment(EnvType.CLIENT)
public interface RenderResourceManager {
    RenderPass createRenderPassNoDepth(DrawableTexture color, OptionalInt clearColor);

    RenderPass createRenderPass(DrawableTexture colorAttachment, OptionalInt clearColor, @Nullable DrawableTexture depthAttachment, OptionalDouble clearDepth);

    void clearTexture(DrawableTexture texture, int clearColor);

    void clearFramebuffer(DrawableTexture colorAttachment, int clearColor, DrawableTexture depthAttachment, double clearDepth);

    void setDepth(DrawableTexture texture, double depth);

    void copyDataInto(GpuBuffer target, ByteBuffer source, int offset);

    GpuBuffer.ReadResult readBuffer(GpuBuffer source);

    GpuBuffer.ReadResult readBuffer(GpuBuffer source, int offset, int count);

    void copyImage(DrawableTexture target, NativeImage source);

    void copyImageRegion(DrawableTexture target, NativeImage source, int mipLevel, int intoX, int intoY, int width, int height, int x, int y);

    void copyImageRegion(DrawableTexture target, IntBuffer source, NativeImage.Format format, int mipLevel, int intoX, int intoY, int width, int height);

    void copyToBuffer(DrawableTexture target, GpuBuffer source, int offset, Runnable dataUploadedCallback, int mipLevel);

    void copyToBuffer(
        DrawableTexture target, GpuBuffer source, int offset, Runnable dataUploadedCallback, int mipLevel, int intoX, int intoY, int width, int height
    );

    void copyImageRegion(DrawableTexture target, DrawableTexture source, int mipLevel, int intoX, int intoY, int sourceX, int sourceY, int width, int height);

    void blit(DrawableTexture texture);
}

