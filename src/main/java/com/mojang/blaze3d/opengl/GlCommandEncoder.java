package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuQuery;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.Collections;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL32C;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GlCommandEncoder implements CommandEncoder {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final GlDevice device;
    private final int readFbo;
    private final int drawFbo;
    private @Nullable RenderPipeline lastPipeline;
    private boolean inRenderPass;
    private @Nullable GlProgram lastProgram;
    private @Nullable GlTimerQuery activeTimerQuery;

    protected GlCommandEncoder(final GlDevice device) {
        this.device = device;
        this.readFbo = device.directStateAccess().createFrameBufferObject();
        this.drawFbo = device.directStateAccess().createFrameBufferObject();
    }

    @Override
    public RenderPass createRenderPass(final Supplier<String> label, final GpuTextureView colorTexture, final OptionalInt clearColor) {
        return this.createRenderPass(label, colorTexture, clearColor, null, OptionalDouble.empty());
    }

    @Override
    public RenderPass createRenderPass(
        final Supplier<String> label,
        final GpuTextureView colorTexture,
        final OptionalInt clearColor,
        final @Nullable GpuTextureView depthTexture,
        final OptionalDouble clearDepth
    ) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (clearDepth.isPresent() && depthTexture == null) {
            LOGGER.warn("Depth clear value was provided but no depth texture is being used");
        }

        if (colorTexture.isClosed()) {
            throw new IllegalStateException("Color texture is closed");
        }

        if ((colorTexture.texture().usage() & 8) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_RENDER_ATTACHMENT");
        }

        if (colorTexture.texture().getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported as an attachment");
        }

        if (depthTexture != null) {
            if (depthTexture.isClosed()) {
                throw new IllegalStateException("Depth texture is closed");
            }

            if ((depthTexture.texture().usage() & 8) == 0) {
                throw new IllegalStateException("Depth texture must have USAGE_RENDER_ATTACHMENT");
            }

            if (depthTexture.texture().getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported as an attachment");
            }
        }

        this.inRenderPass = true;
        this.device.debugLabels().pushDebugGroup(label);
        int fbo = ((GlTextureView)colorTexture).getFbo(this.device.directStateAccess(), depthTexture == null ? null : depthTexture.texture());
        GlStateManager._glBindFramebuffer(36160, fbo);
        int clearMask = 0;
        if (clearColor.isPresent()) {
            int argb = clearColor.getAsInt();
            GL11.glClearColor(ARGB.redFloat(argb), ARGB.greenFloat(argb), ARGB.blueFloat(argb), ARGB.alphaFloat(argb));
            clearMask |= 16384;
        }

        if (depthTexture != null && clearDepth.isPresent()) {
            GL11.glClearDepth(clearDepth.getAsDouble());
            clearMask |= 256;
        }

        if (clearMask != 0) {
            GlStateManager._disableScissorTest();
            GlStateManager._depthMask(true);
            GlStateManager._colorMask(true, true, true, true);
            GlStateManager._clear(clearMask);
        }

        GlStateManager._viewport(0, 0, colorTexture.getWidth(0), colorTexture.getHeight(0));
        this.lastPipeline = null;
        return new GlRenderPass(this, depthTexture != null);
    }

    @Override
    public void clearColorTexture(final GpuTexture colorTexture, final int clearColor) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.verifyColorTexture(colorTexture);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)colorTexture).id, 0, 0, 36160);
        GL11.glClearColor(ARGB.redFloat(clearColor), ARGB.greenFloat(clearColor), ARGB.blueFloat(clearColor), ARGB.alphaFloat(clearColor));
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16384);
        GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearColorAndDepthTextures(final GpuTexture colorTexture, final int clearColor, final GpuTexture depthTexture, final double clearDepth) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.verifyColorTexture(colorTexture);
        this.verifyDepthTexture(depthTexture);
        int fbo = ((GlTexture)colorTexture).getFbo(this.device.directStateAccess(), depthTexture);
        GlStateManager._glBindFramebuffer(36160, fbo);
        GlStateManager._disableScissorTest();
        GL11.glClearDepth(clearDepth);
        GL11.glClearColor(ARGB.redFloat(clearColor), ARGB.greenFloat(clearColor), ARGB.blueFloat(clearColor), ARGB.alphaFloat(clearColor));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearColorAndDepthTextures(
        final GpuTexture colorTexture,
        final int clearColor,
        final GpuTexture depthTexture,
        final double clearDepth,
        final int regionX,
        final int regionY,
        final int regionWidth,
        final int regionHeight
    ) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.verifyColorTexture(colorTexture);
        this.verifyDepthTexture(depthTexture);
        this.verifyRegion(colorTexture, regionX, regionY, regionWidth, regionHeight);
        int fbo = ((GlTexture)colorTexture).getFbo(this.device.directStateAccess(), depthTexture);
        GlStateManager._glBindFramebuffer(36160, fbo);
        GlStateManager._scissorBox(regionX, regionY, regionWidth, regionHeight);
        GlStateManager._enableScissorTest();
        GL11.glClearDepth(clearDepth);
        GL11.glClearColor(ARGB.redFloat(clearColor), ARGB.greenFloat(clearColor), ARGB.blueFloat(clearColor), ARGB.alphaFloat(clearColor));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    private void verifyRegion(final GpuTexture colorTexture, final int regionX, final int regionY, final int regionWidth, final int regionHeight) {
        if (regionX < 0 || regionX >= colorTexture.getWidth(0)) {
            throw new IllegalArgumentException("regionX should not be outside of the texture");
        }

        if (regionY < 0 || regionY >= colorTexture.getHeight(0)) {
            throw new IllegalArgumentException("regionY should not be outside of the texture");
        }

        if (regionWidth <= 0) {
            throw new IllegalArgumentException("regionWidth should be greater than 0");
        }

        if (regionX + regionWidth > colorTexture.getWidth(0)) {
            throw new IllegalArgumentException("regionWidth + regionX should be less than the texture width");
        }

        if (regionHeight <= 0) {
            throw new IllegalArgumentException("regionHeight should be greater than 0");
        }

        if (regionY + regionHeight > colorTexture.getHeight(0)) {
            throw new IllegalArgumentException("regionWidth + regionX should be less than the texture height");
        }
    }

    @Override
    public void clearDepthTexture(final GpuTexture depthTexture, final double clearDepth) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.verifyDepthTexture(depthTexture);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, 0, ((GlTexture)depthTexture).id, 0, 36160);
        GL11.glDrawBuffer(0);
        GL11.glClearDepth(clearDepth);
        GlStateManager._depthMask(true);
        GlStateManager._disableScissorTest();
        GlStateManager._clear(256);
        GL11.glDrawBuffer(36064);
        GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    private void verifyColorTexture(final GpuTexture colorTexture) {
        if (!colorTexture.getFormat().hasColorAspect()) {
            throw new IllegalStateException("Trying to clear a non-color texture as color");
        }

        if (colorTexture.isClosed()) {
            throw new IllegalStateException("Color texture is closed");
        }

        if ((colorTexture.usage() & 8) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_RENDER_ATTACHMENT");
        }

        if ((colorTexture.usage() & 1) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_COPY_DST");
        }

        if (colorTexture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Clearing a texture with multiple layers or depths is not yet supported");
        }
    }

    private void verifyDepthTexture(final GpuTexture depthTexture) {
        if (!depthTexture.getFormat().hasDepthAspect()) {
            throw new IllegalStateException("Trying to clear a non-depth texture as depth");
        }

        if (depthTexture.isClosed()) {
            throw new IllegalStateException("Depth texture is closed");
        }

        if ((depthTexture.usage() & 8) == 0) {
            throw new IllegalStateException("Depth texture must have USAGE_RENDER_ATTACHMENT");
        }

        if ((depthTexture.usage() & 1) == 0) {
            throw new IllegalStateException("Depth texture must have USAGE_COPY_DST");
        }

        if (depthTexture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Clearing a texture with multiple layers or depths is not yet supported");
        }
    }

    @Override
    public void writeToBuffer(final GpuBufferSlice slice, final ByteBuffer data) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlBuffer buffer = (GlBuffer)slice.buffer();
        if (buffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if ((buffer.usage() & 8) == 0) {
            throw new IllegalStateException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
        }

        int length = data.remaining();
        if (length > slice.length()) {
            throw new IllegalArgumentException(
                "Cannot write more data than the slice allows (attempting to write " + length + " bytes into a slice of length " + slice.length() + ")"
            );
        }

        if (slice.length() + slice.offset() > buffer.size()) {
            throw new IllegalArgumentException(
                "Cannot write more data than this buffer can hold (attempting to write "
                    + length
                    + " bytes at offset "
                    + slice.offset()
                    + " to "
                    + buffer.size()
                    + " size buffer)"
            );
        }

        this.device.directStateAccess().bufferSubData(buffer.handle, slice.offset(), data, buffer.usage());
    }

    @Override
    public GpuBuffer.MappedView mapBuffer(final GpuBuffer buffer, final boolean read, final boolean write) {
        return this.mapBuffer(buffer.slice(), read, write);
    }

    @Override
    public GpuBuffer.MappedView mapBuffer(final GpuBufferSlice slice, final boolean read, final boolean write) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlBuffer buffer = (GlBuffer)slice.buffer();
        if (buffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (!read && !write) {
            throw new IllegalArgumentException("At least read or write must be true");
        }

        if (read && (buffer.usage() & 1) == 0) {
            throw new IllegalStateException("Buffer is not readable");
        }

        if (write && (buffer.usage() & 2) == 0) {
            throw new IllegalStateException("Buffer is not writable");
        }

        if (slice.offset() + slice.length() > buffer.size()) {
            throw new IllegalArgumentException(
                "Cannot map more data than this buffer can hold (attempting to map "
                    + slice.length()
                    + " bytes at offset "
                    + slice.offset()
                    + " from "
                    + buffer.size()
                    + " size buffer)"
            );
        }

        int flags = 0;
        if (read) {
            flags |= 1;
        }

        if (write) {
            flags |= 34;
        }

        return this.device.getBufferStorage().mapBuffer(this.device.directStateAccess(), buffer, slice.offset(), slice.length(), flags);
    }

    @Override
    public void copyToBuffer(final GpuBufferSlice source, final GpuBufferSlice target) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlBuffer sourceBuffer = (GlBuffer)source.buffer();
        if (sourceBuffer.closed) {
            throw new IllegalStateException("Source buffer already closed");
        }

        if ((sourceBuffer.usage() & 16) == 0) {
            throw new IllegalStateException("Source buffer needs USAGE_COPY_SRC to be a source for a copy");
        }

        GlBuffer targetBuffer = (GlBuffer)target.buffer();
        if (targetBuffer.closed) {
            throw new IllegalStateException("Target buffer already closed");
        }

        if ((targetBuffer.usage() & 8) == 0) {
            throw new IllegalStateException("Target buffer needs USAGE_COPY_DST to be a destination for a copy");
        }

        if (source.length() != target.length()) {
            throw new IllegalArgumentException(
                "Cannot copy from slice of size " + source.length() + " to slice of size " + target.length() + ", they must be equal"
            );
        }

        if (source.offset() + source.length() > sourceBuffer.size()) {
            throw new IllegalArgumentException(
                "Cannot copy more data than the source buffer holds (attempting to copy "
                    + source.length()
                    + " bytes at offset "
                    + source.offset()
                    + " from "
                    + sourceBuffer.size()
                    + " size buffer)"
            );
        }

        if (target.offset() + target.length() > targetBuffer.size()) {
            throw new IllegalArgumentException(
                "Cannot copy more data than the target buffer can hold (attempting to copy "
                    + target.length()
                    + " bytes at offset "
                    + target.offset()
                    + " to "
                    + targetBuffer.size()
                    + " size buffer)"
            );
        }

        this.device.directStateAccess().copyBufferSubData(sourceBuffer.handle, targetBuffer.handle, source.offset(), target.offset(), source.length());
    }

    @Override
    public void writeToTexture(final GpuTexture destination, final NativeImage source) {
        int width = destination.getWidth(0);
        int height = destination.getHeight(0);
        if (source.getWidth() != width || source.getHeight() != height) {
            throw new IllegalArgumentException(
                "Cannot replace texture of size " + width + "x" + height + " with image of size " + source.getWidth() + "x" + source.getHeight()
            );
        }

        if (destination.isClosed()) {
            throw new IllegalStateException("Destination texture is closed");
        }

        if ((destination.usage() & 1) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
        }

        this.writeToTexture(destination, source, 0, 0, 0, 0, width, height, 0, 0);
    }

    @Override
    public void writeToTexture(
        final GpuTexture destination,
        final NativeImage source,
        final int mipLevel,
        final int depthOrLayer,
        final int destX,
        final int destY,
        final int width,
        final int height,
        final int sourceX,
        final int sourceY
    ) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < destination.getMipLevels()) {
            if (sourceX + width > source.getWidth() || sourceY + height > source.getHeight()) {
                throw new IllegalArgumentException(
                    "Copy source ("
                        + source.getWidth()
                        + "x"
                        + source.getHeight()
                        + ") is not large enough to read a rectangle of "
                        + width
                        + "x"
                        + height
                        + " from "
                        + sourceX
                        + "x"
                        + sourceY
                );
            }

            if (destX + width > destination.getWidth(mipLevel) || destY + height > destination.getHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + width
                        + "x"
                        + height
                        + ") is not large enough to write a rectangle of "
                        + width
                        + "x"
                        + height
                        + " at "
                        + destX
                        + "x"
                        + destY
                        + " (at mip level "
                        + mipLevel
                        + ")"
                );
            }

            if (destination.isClosed()) {
                throw new IllegalStateException("Destination texture is closed");
            }

            if ((destination.usage() & 1) == 0) {
                throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
            }

            if (depthOrLayer >= destination.getDepthOrLayers()) {
                throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + destination.getDepthOrLayers());
            }

            int target;
            if ((destination.usage() & 16) != 0) {
                target = GlConst.CUBEMAP_TARGETS[depthOrLayer % 6];
                GL11.glBindTexture(34067, ((GlTexture)destination).id);
            } else {
                target = 3553;
                GlStateManager._bindTexture(((GlTexture)destination).id);
            }

            GlStateManager._pixelStore(3314, source.getWidth());
            GlStateManager._pixelStore(3316, sourceX);
            GlStateManager._pixelStore(3315, sourceY);
            GlStateManager._pixelStore(3317, source.format().components());
            GlStateManager._texSubImage2D(target, mipLevel, destX, destY, width, height, GlConst.toGl(source.format()), 5121, source.getPointer());
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + destination.getMipLevels());
        }
    }

    @Override
    public void writeToTexture(
        final GpuTexture destination,
        final ByteBuffer source,
        final NativeImage.Format format,
        final int mipLevel,
        final int depthOrLayer,
        final int destX,
        final int destY,
        final int width,
        final int height
    ) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < destination.getMipLevels()) {
            if (width * height * format.components() > source.remaining()) {
                throw new IllegalArgumentException(
                    "Copy would overrun the source buffer (remaining length of "
                        + source.remaining()
                        + ", but copy is "
                        + width
                        + "x"
                        + height
                        + " of format "
                        + format
                        + ")"
                );
            }

            if (destX + width > destination.getWidth(mipLevel) || destY + height > destination.getHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + destination.getWidth(mipLevel)
                        + "x"
                        + destination.getHeight(mipLevel)
                        + ") is not large enough to write a rectangle of "
                        + width
                        + "x"
                        + height
                        + " at "
                        + destX
                        + "x"
                        + destY
                );
            }

            if (destination.isClosed()) {
                throw new IllegalStateException("Destination texture is closed");
            }

            if ((destination.usage() & 1) == 0) {
                throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
            }

            if (depthOrLayer >= destination.getDepthOrLayers()) {
                throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + destination.getDepthOrLayers());
            }

            int target;
            if ((destination.usage() & 16) != 0) {
                target = GlConst.CUBEMAP_TARGETS[depthOrLayer % 6];
                GL11.glBindTexture(34067, ((GlTexture)destination).id);
            } else {
                target = 3553;
                GlStateManager._bindTexture(((GlTexture)destination).id);
            }

            GlStateManager._pixelStore(3314, width);
            GlStateManager._pixelStore(3316, 0);
            GlStateManager._pixelStore(3315, 0);
            GlStateManager._pixelStore(3317, format.components());
            GlStateManager._texSubImage2D(target, mipLevel, destX, destY, width, height, GlConst.toGl(format), 5121, source);
        } else {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + destination.getMipLevels());
        }
    }

    @Override
    public void copyTextureToBuffer(final GpuTexture source, final GpuBuffer destination, final long offset, final Runnable callback, final int mipLevel) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        this.copyTextureToBuffer(source, destination, offset, callback, mipLevel, 0, 0, source.getWidth(mipLevel), source.getHeight(mipLevel));
    }

    @Override
    public void copyTextureToBuffer(
        final GpuTexture source,
        final GpuBuffer destination,
        final long offset,
        final Runnable callback,
        final int mipLevel,
        final int x,
        final int y,
        final int width,
        final int height
    ) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < source.getMipLevels()) {
            if (source.getWidth(mipLevel) * source.getHeight(mipLevel) * source.getFormat().pixelSize() + offset > destination.size()) {
                throw new IllegalArgumentException(
                    "Buffer of size "
                        + destination.size()
                        + " is not large enough to hold "
                        + width
                        + "x"
                        + height
                        + " pixels ("
                        + source.getFormat().pixelSize()
                        + " bytes each) starting from offset "
                        + offset
                );
            }

            if ((source.usage() & 2) == 0) {
                throw new IllegalArgumentException("Texture needs USAGE_COPY_SRC to be a source for a copy");
            }

            if ((destination.usage() & 8) == 0) {
                throw new IllegalArgumentException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
            }

            if (x + width > source.getWidth(mipLevel) || y + height > source.getHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Copy source texture ("
                        + source.getWidth(mipLevel)
                        + "x"
                        + source.getHeight(mipLevel)
                        + ") is not large enough to read a rectangle of "
                        + width
                        + "x"
                        + height
                        + " from "
                        + x
                        + ","
                        + y
                );
            }

            if (source.isClosed()) {
                throw new IllegalStateException("Source texture is closed");
            }

            if (destination.isClosed()) {
                throw new IllegalStateException("Destination buffer is closed");
            }

            if (source.getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
            }

            GlStateManager.clearGlErrors();
            this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, ((GlTexture)source).glId(), 0, mipLevel, 36008);
            GlStateManager._glBindBuffer(35051, ((GlBuffer)destination).handle);
            GlStateManager._pixelStore(3330, width);
            GlStateManager._readPixels(x, y, width, height, GlConst.toGlExternalId(source.getFormat()), GlConst.toGlType(source.getFormat()), offset);
            RenderSystem.queueFencedTask(callback);
            GlStateManager._glFramebufferTexture2D(36008, 36064, 3553, 0, mipLevel);
            GlStateManager._glBindFramebuffer(36008, 0);
            GlStateManager._glBindBuffer(35051, 0);
            int error = GlStateManager._getError();
            if (error != 0) {
                throw new IllegalStateException("Couldn't perform copyTobuffer for texture " + source.getLabel() + ": GL error " + error);
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + source.getMipLevels());
        }
    }

    @Override
    public void copyTextureToTexture(
        final GpuTexture source,
        final GpuTexture destination,
        final int mipLevel,
        final int destX,
        final int destY,
        final int sourceX,
        final int sourceY,
        final int width,
        final int height
    ) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < source.getMipLevels() && mipLevel < destination.getMipLevels()) {
            if (destX + width > destination.getWidth(mipLevel) || destY + height > destination.getHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + destination.getWidth(mipLevel)
                        + "x"
                        + destination.getHeight(mipLevel)
                        + ") is not large enough to write a rectangle of "
                        + width
                        + "x"
                        + height
                        + " at "
                        + destX
                        + "x"
                        + destY
                );
            }

            if (sourceX + width > source.getWidth(mipLevel) || sourceY + height > source.getHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Source texture ("
                        + source.getWidth(mipLevel)
                        + "x"
                        + source.getHeight(mipLevel)
                        + ") is not large enough to read a rectangle of "
                        + width
                        + "x"
                        + height
                        + " at "
                        + sourceX
                        + "x"
                        + sourceY
                );
            }

            if (source.isClosed()) {
                throw new IllegalStateException("Source texture is closed");
            }

            if (destination.isClosed()) {
                throw new IllegalStateException("Destination texture is closed");
            }

            if ((source.usage() & 2) == 0) {
                throw new IllegalArgumentException("Texture needs USAGE_COPY_SRC to be a source for a copy");
            }

            if ((destination.usage() & 1) == 0) {
                throw new IllegalArgumentException("Texture needs USAGE_COPY_DST to be a destination for a copy");
            }

            if (source.getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
            }

            if (destination.getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
            }

            GlStateManager.clearGlErrors();
            GlStateManager._disableScissorTest();
            boolean isDepth = source.getFormat().hasDepthAspect();
            int sourceId = ((GlTexture)source).glId();
            int destId = ((GlTexture)destination).glId();
            this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, isDepth ? 0 : sourceId, isDepth ? sourceId : 0, 0, 0);
            this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, isDepth ? 0 : destId, isDepth ? destId : 0, 0, 0);
            this.device
                .directStateAccess()
                .blitFrameBuffers(this.readFbo, this.drawFbo, sourceX, sourceY, width, height, destX, destY, width, height, isDepth ? 256 : 16384, 9728);
            int error = GlStateManager._getError();
            if (error != 0) {
                throw new IllegalStateException(
                    "Couldn't perform copyToTexture for texture " + source.getLabel() + " to " + destination.getLabel() + ": GL error " + error
                );
            }
        } else {
            throw new IllegalArgumentException(
                "Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + source.getMipLevels() + " and < " + destination.getMipLevels()
            );
        }
    }

    @Override
    public void presentTexture(final GpuTextureView textureView) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (!textureView.texture().getFormat().hasColorAspect()) {
            throw new IllegalStateException("Cannot present a non-color texture!");
        }

        if ((textureView.texture().usage() & 8) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_RENDER_ATTACHMENT to presented to the screen");
        }

        if (textureView.texture().getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for presentation");
        }

        GlStateManager._disableScissorTest();
        GlStateManager._viewport(0, 0, textureView.getWidth(0), textureView.getHeight(0));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)textureView.texture()).glId(), 0, 0, 0);
        this.device
            .directStateAccess()
            .blitFrameBuffers(
                this.drawFbo, 0, 0, 0, textureView.getWidth(0), textureView.getHeight(0), 0, 0, textureView.getWidth(0), textureView.getHeight(0), 16384, 9728
            );
    }

    @Override
    public GpuFence createFence() {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        } else {
            return new GlFence();
        }
    }

    protected <T> void executeDrawMultiple(
        final GlRenderPass renderPass,
        final Collection<RenderPass.Draw<T>> draws,
        final @Nullable GpuBuffer defaultIndexBuffer,
        VertexFormat.@Nullable IndexType defaultIndexType,
        final Collection<String> dynamicUniforms,
        final T uniformArgument
    ) {
        if (this.trySetup(renderPass, dynamicUniforms)) {
            if (defaultIndexType == null) {
                defaultIndexType = VertexFormat.IndexType.SHORT;
            }

            for (RenderPass.Draw<T> draw : draws) {
                VertexFormat.IndexType indexType = draw.indexType() == null ? defaultIndexType : draw.indexType();
                renderPass.setIndexBuffer(draw.indexBuffer() == null ? defaultIndexBuffer : draw.indexBuffer(), indexType);
                renderPass.setVertexBuffer(draw.slot(), draw.vertexBuffer());
                if (GlRenderPass.VALIDATION) {
                    if (renderPass.indexBuffer == null) {
                        throw new IllegalStateException("Missing index buffer");
                    }

                    if (renderPass.indexBuffer.isClosed()) {
                        throw new IllegalStateException("Index buffer has been closed!");
                    }

                    if (renderPass.vertexBuffers[0] == null) {
                        throw new IllegalStateException("Missing vertex buffer at slot 0");
                    }

                    if (renderPass.vertexBuffers[0].isClosed()) {
                        throw new IllegalStateException("Vertex buffer at slot 0 has been closed!");
                    }
                }

                BiConsumer<T, RenderPass.UniformUploader> uniformUploaderConsumer = draw.uniformUploaderConsumer();
                if (uniformUploaderConsumer != null) {
                    uniformUploaderConsumer.accept(uniformArgument, (name, buffer) -> {
                        if (renderPass.pipeline.program().getUniform(name) instanceof Uniform.Ubo(int var9x)) {
                            int patt2$temp = var9x;
                            if (true) {
                                int blockBinding = patt2$temp;
                                GL32.glBindBufferRange(35345, blockBinding, ((GlBuffer)buffer.buffer()).handle, buffer.offset(), buffer.length());
                            }
                        }
                    });
                }

                this.drawFromBuffers(renderPass, 0, draw.firstIndex(), draw.indexCount(), indexType, renderPass.pipeline, 1);
            }
        }
    }

    protected void executeDraw(
        final GlRenderPass renderPass,
        final int baseVertex,
        final int firstIndex,
        final int drawCount,
        final VertexFormat.@Nullable IndexType indexType,
        final int instanceCount
    ) {
        if (this.trySetup(renderPass, Collections.emptyList())) {
            if (GlRenderPass.VALIDATION) {
                if (indexType != null) {
                    if (renderPass.indexBuffer == null) {
                        throw new IllegalStateException("Missing index buffer");
                    }

                    if (renderPass.indexBuffer.isClosed()) {
                        throw new IllegalStateException("Index buffer has been closed!");
                    }

                    if ((renderPass.indexBuffer.usage() & 64) == 0) {
                        throw new IllegalStateException("Index buffer must have GpuBuffer.USAGE_INDEX!");
                    }
                }

                GlRenderPipeline pipeline = renderPass.pipeline;
                if (renderPass.vertexBuffers[0] == null && pipeline != null && !pipeline.info().getVertexFormat().getElements().isEmpty()) {
                    throw new IllegalStateException("Vertex format contains elements but vertex buffer at slot 0 is null");
                }

                if (renderPass.vertexBuffers[0] != null && renderPass.vertexBuffers[0].isClosed()) {
                    throw new IllegalStateException("Vertex buffer at slot 0 has been closed!");
                }

                if (renderPass.vertexBuffers[0] != null && (renderPass.vertexBuffers[0].usage() & 32) == 0) {
                    throw new IllegalStateException("Vertex buffer must have GpuBuffer.USAGE_VERTEX!");
                }
            }

            this.drawFromBuffers(renderPass, baseVertex, firstIndex, drawCount, indexType, renderPass.pipeline, instanceCount);
        }
    }

    private void drawFromBuffers(
        final GlRenderPass renderPass,
        final int baseVertex,
        final int firstIndex,
        final int drawCount,
        final VertexFormat.@Nullable IndexType indexType,
        final GlRenderPipeline pipeline,
        final int instanceCount
    ) {
        this.device.vertexArrayCache().bindVertexArray(pipeline.info().getVertexFormat(), (GlBuffer)renderPass.vertexBuffers[0]);
        if (indexType != null) {
            GlStateManager._glBindBuffer(34963, ((GlBuffer)renderPass.indexBuffer).handle);
            if (instanceCount > 1) {
                if (baseVertex > 0) {
                    GL32.glDrawElementsInstancedBaseVertex(
                        GlConst.toGl(pipeline.info().getVertexFormatMode()),
                        drawCount,
                        GlConst.toGl(indexType),
                        (long)firstIndex * indexType.bytes,
                        instanceCount,
                        baseVertex
                    );
                } else {
                    GL31.glDrawElementsInstanced(
                        GlConst.toGl(pipeline.info().getVertexFormatMode()),
                        drawCount,
                        GlConst.toGl(indexType),
                        (long)firstIndex * indexType.bytes,
                        instanceCount
                    );
                }
            } else if (baseVertex > 0) {
                GL32.glDrawElementsBaseVertex(
                    GlConst.toGl(pipeline.info().getVertexFormatMode()), drawCount, GlConst.toGl(indexType), (long)firstIndex * indexType.bytes, baseVertex
                );
            } else {
                GlStateManager._drawElements(
                    GlConst.toGl(pipeline.info().getVertexFormatMode()), drawCount, GlConst.toGl(indexType), (long)firstIndex * indexType.bytes
                );
            }
        } else if (instanceCount > 1) {
            GL31.glDrawArraysInstanced(GlConst.toGl(pipeline.info().getVertexFormatMode()), baseVertex, drawCount, instanceCount);
        } else {
            GlStateManager._drawArrays(GlConst.toGl(pipeline.info().getVertexFormatMode()), baseVertex, drawCount);
        }
    }

    private boolean trySetup(final GlRenderPass renderPass, final Collection<String> dynamicUniforms) {
        // $VF: Couldn't be decompiled
        // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
        // java.lang.NullPointerException: Cannot invoke "org.jetbrains.java.decompiler.struct.gen.VarType.higherEqualInLatticeThan(org.jetbrains.java.decompiler.struct.gen.VarType)" because "t1" is null
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.mergeVars
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarDefinitionHelper.setVarDefinitions
        //   at org.jetbrains.java.decompiler.modules.decompiler.vars.VarProcessor.setVarDefinitions
        //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava
        //
        // Bytecode:
        // 000: getstatic com/mojang/blaze3d/opengl/GlRenderPass.VALIDATION Z
        // 003: ifeq 22b
        // 006: aload 1
        // 007: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 00a: ifnonnull 018
        // 00d: new java/lang/IllegalStateException
        // 010: dup
        // 011: ldc_w "Can't draw without a render pipeline"
        // 014: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 017: athrow
        // 018: aload 1
        // 019: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 01c: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 01f: getstatic com/mojang/blaze3d/opengl/GlProgram.INVALID_PROGRAM Lcom/mojang/blaze3d/opengl/GlProgram;
        // 022: if_acmpne 030
        // 025: new java/lang/IllegalStateException
        // 028: dup
        // 029: ldc_w "Pipeline contains invalid shader program"
        // 02c: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 02f: athrow
        // 030: aload 1
        // 031: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 034: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 037: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline.getUniforms ()Ljava/util/List;
        // 03a: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
        // 03f: astore 3
        // 040: aload 3
        // 041: invokeinterface java/util/Iterator.hasNext ()Z 1
        // 046: ifeq 12c
        // 049: aload 3
        // 04a: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
        // 04f: checkcast com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription
        // 052: astore 4
        // 054: aload 1
        // 055: getfield com/mojang/blaze3d/opengl/GlRenderPass.uniforms Ljava/util/HashMap;
        // 058: aload 4
        // 05a: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.name ()Ljava/lang/String;
        // 05d: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 060: checkcast com/mojang/blaze3d/buffers/GpuBufferSlice
        // 063: astore 5
        // 065: aload 2
        // 066: aload 4
        // 068: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.name ()Ljava/lang/String;
        // 06b: invokeinterface java/util/Collection.contains (Ljava/lang/Object;)Z 2
        // 070: ifeq 076
        // 073: goto 040
        // 076: aload 5
        // 078: ifnonnull 095
        // 07b: new java/lang/IllegalStateException
        // 07e: dup
        // 07f: aload 4
        // 081: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.name ()Ljava/lang/String;
        // 084: aload 4
        // 086: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.type ()Lcom/mojang/blaze3d/shaders/UniformType;
        // 089: invokestatic java/lang/String.valueOf (Ljava/lang/Object;)Ljava/lang/String;
        // 08c: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Missing uniform \u0001 (should be \u0001)" ]
        // 091: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 094: athrow
        // 095: aload 4
        // 097: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.type ()Lcom/mojang/blaze3d/shaders/UniformType;
        // 09a: getstatic com/mojang/blaze3d/shaders/UniformType.UNIFORM_BUFFER Lcom/mojang/blaze3d/shaders/UniformType;
        // 09d: if_acmpne 0de
        // 0a0: aload 5
        // 0a2: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 0a5: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.isClosed ()Z
        // 0a8: ifeq 0bd
        // 0ab: new java/lang/IllegalStateException
        // 0ae: dup
        // 0af: aload 4
        // 0b1: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.name ()Ljava/lang/String;
        // 0b4: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Uniform buffer \u0001 is already closed" ]
        // 0b9: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 0bc: athrow
        // 0bd: aload 5
        // 0bf: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 0c2: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.usage ()I
        // 0c5: sipush 128
        // 0c8: iand
        // 0c9: ifne 0de
        // 0cc: new java/lang/IllegalStateException
        // 0cf: dup
        // 0d0: aload 4
        // 0d2: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.name ()Ljava/lang/String;
        // 0d5: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Uniform buffer \u0001 must have GpuBuffer.USAGE_UNIFORM" ]
        // 0da: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 0dd: athrow
        // 0de: aload 4
        // 0e0: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.type ()Lcom/mojang/blaze3d/shaders/UniformType;
        // 0e3: getstatic com/mojang/blaze3d/shaders/UniformType.TEXEL_BUFFER Lcom/mojang/blaze3d/shaders/UniformType;
        // 0e6: if_acmpne 129
        // 0e9: aload 5
        // 0eb: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.offset ()J
        // 0ee: lconst_0
        // 0ef: lcmp
        // 0f0: ifne 104
        // 0f3: aload 5
        // 0f5: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.length ()J
        // 0f8: aload 5
        // 0fa: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 0fd: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.size ()J
        // 100: lcmp
        // 101: ifeq 10f
        // 104: new java/lang/IllegalStateException
        // 107: dup
        // 108: ldc_w "Uniform texel buffers do not support a slice of a buffer, must be entire buffer"
        // 10b: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 10e: athrow
        // 10f: aload 4
        // 111: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.textureFormat ()Lcom/mojang/blaze3d/textures/TextureFormat;
        // 114: ifnonnull 129
        // 117: new java/lang/IllegalStateException
        // 11a: dup
        // 11b: aload 4
        // 11d: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline$UniformDescription.name ()Ljava/lang/String;
        // 120: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Invalid uniform texel buffer \u0001 (missing a texture format)" ]
        // 125: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 128: athrow
        // 129: goto 040
        // 12c: aload 1
        // 12d: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 130: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 133: invokevirtual com/mojang/blaze3d/opengl/GlProgram.getUniforms ()Ljava/util/Map;
        // 136: invokeinterface java/util/Map.entrySet ()Ljava/util/Set; 1
        // 13b: invokeinterface java/util/Set.iterator ()Ljava/util/Iterator; 1
        // 140: astore 3
        // 141: aload 3
        // 142: invokeinterface java/util/Iterator.hasNext ()Z 1
        // 147: ifeq 1ff
        // 14a: aload 3
        // 14b: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
        // 150: checkcast java/util/Map$Entry
        // 153: astore 4
        // 155: aload 4
        // 157: invokeinterface java/util/Map$Entry.getValue ()Ljava/lang/Object; 1
        // 15c: instanceof com/mojang/blaze3d/opengl/Uniform$Sampler
        // 15f: ifeq 1fc
        // 162: aload 4
        // 164: invokeinterface java/util/Map$Entry.getKey ()Ljava/lang/Object; 1
        // 169: checkcast java/lang/String
        // 16c: astore 5
        // 16e: aload 1
        // 16f: getfield com/mojang/blaze3d/opengl/GlRenderPass.samplers Ljava/util/HashMap;
        // 172: aload 5
        // 174: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 177: checkcast com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler
        // 17a: astore 6
        // 17c: aload 6
        // 17e: ifnonnull 190
        // 181: new java/lang/IllegalStateException
        // 184: dup
        // 185: aload 5
        // 187: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Missing sampler \u0001" ]
        // 18c: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 18f: athrow
        // 190: aload 6
        // 192: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.view ()Lcom/mojang/blaze3d/opengl/GlTextureView;
        // 195: astore 7
        // 197: aload 7
        // 199: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.isClosed ()Z
        // 19c: ifeq 1b6
        // 19f: new java/lang/IllegalStateException
        // 1a2: dup
        // 1a3: aload 5
        // 1a5: aload 7
        // 1a7: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1aa: invokevirtual com/mojang/blaze3d/opengl/GlTexture.getLabel ()Ljava/lang/String;
        // 1ad: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Texture view \u0001 (\u0001) has been closed!" ]
        // 1b2: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 1b5: athrow
        // 1b6: aload 7
        // 1b8: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1bb: invokevirtual com/mojang/blaze3d/opengl/GlTexture.usage ()I
        // 1be: bipush 4
        // 1bf: iand
        // 1c0: ifne 1da
        // 1c3: new java/lang/IllegalStateException
        // 1c6: dup
        // 1c7: aload 5
        // 1c9: aload 7
        // 1cb: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1ce: invokevirtual com/mojang/blaze3d/opengl/GlTexture.getLabel ()Ljava/lang/String;
        // 1d1: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Texture view \u0001 (\u0001) must have USAGE_TEXTURE_BINDING!" ]
        // 1d6: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 1d9: athrow
        // 1da: aload 6
        // 1dc: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.sampler ()Lcom/mojang/blaze3d/opengl/GlSampler;
        // 1df: invokevirtual com/mojang/blaze3d/opengl/GlSampler.isClosed ()Z
        // 1e2: ifeq 1fc
        // 1e5: new java/lang/IllegalStateException
        // 1e8: dup
        // 1e9: aload 5
        // 1eb: aload 7
        // 1ed: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1f0: invokevirtual com/mojang/blaze3d/opengl/GlTexture.getLabel ()Ljava/lang/String;
        // 1f3: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Sampler for \u0001 (\u0001) has been closed!" ]
        // 1f8: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 1fb: athrow
        // 1fc: goto 141
        // 1ff: aload 1
        // 200: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 203: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 206: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline.wantsDepthTexture ()Z
        // 209: ifeq 241
        // 20c: aload 1
        // 20d: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.hasDepthTexture ()Z
        // 210: ifne 241
        // 213: getstatic com/mojang/blaze3d/opengl/GlCommandEncoder.LOGGER Lorg/slf4j/Logger;
        // 216: ldc_w "Render pipeline {} wants a depth texture but none was provided - this is probably a bug"
        // 219: aload 1
        // 21a: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 21d: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 220: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline.getLocation ()Lnet/minecraft/resources/Identifier;
        // 223: invokeinterface org/slf4j/Logger.warn (Ljava/lang/String;Ljava/lang/Object;)V 3
        // 228: goto 241
        // 22b: aload 1
        // 22c: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 22f: ifnull 23f
        // 232: aload 1
        // 233: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 236: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 239: getstatic com/mojang/blaze3d/opengl/GlProgram.INVALID_PROGRAM Lcom/mojang/blaze3d/opengl/GlProgram;
        // 23c: if_acmpne 241
        // 23f: bipush 0
        // 240: ireturn
        // 241: aload 1
        // 242: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 245: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 248: astore 3
        // 249: aload 1
        // 24a: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 24d: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 250: astore 4
        // 252: aload 0
        // 253: aload 3
        // 254: invokevirtual com/mojang/blaze3d/opengl/GlCommandEncoder.applyPipelineState (Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V
        // 257: aload 0
        // 258: getfield com/mojang/blaze3d/opengl/GlCommandEncoder.lastProgram Lcom/mojang/blaze3d/opengl/GlProgram;
        // 25b: aload 4
        // 25d: if_acmpeq 264
        // 260: bipush 1
        // 261: goto 265
        // 264: bipush 0
        // 265: istore 5
        // 267: iload 5
        // 269: ifeq 27a
        // 26c: aload 4
        // 26e: invokevirtual com/mojang/blaze3d/opengl/GlProgram.getProgramId ()I
        // 271: invokestatic com/mojang/blaze3d/opengl/GlStateManager._glUseProgram (I)V
        // 274: aload 0
        // 275: aload 4
        // 277: putfield com/mojang/blaze3d/opengl/GlCommandEncoder.lastProgram Lcom/mojang/blaze3d/opengl/GlProgram;
        // 27a: aload 4
        // 27c: invokevirtual com/mojang/blaze3d/opengl/GlProgram.getUniforms ()Ljava/util/Map;
        // 27f: invokeinterface java/util/Map.entrySet ()Ljava/util/Set; 1
        // 284: invokeinterface java/util/Set.iterator ()Ljava/util/Iterator; 1
        // 289: astore 6
        // 28b: aload 6
        // 28d: invokeinterface java/util/Iterator.hasNext ()Z 1
        // 292: ifeq 4c9
        // 295: aload 6
        // 297: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
        // 29c: checkcast java/util/Map$Entry
        // 29f: astore 7
        // 2a1: aload 7
        // 2a3: invokeinterface java/util/Map$Entry.getKey ()Ljava/lang/Object; 1
        // 2a8: checkcast java/lang/String
        // 2ab: astore 8
        // 2ad: aload 1
        // 2ae: getfield com/mojang/blaze3d/opengl/GlRenderPass.dirtyUniforms Ljava/util/Set;
        // 2b1: aload 8
        // 2b3: invokeinterface java/util/Set.contains (Ljava/lang/Object;)Z 2
        // 2b8: istore 9
        // 2ba: aload 7
        // 2bc: invokeinterface java/util/Map$Entry.getValue ()Ljava/lang/Object; 1
        // 2c1: checkcast com/mojang/blaze3d/opengl/Uniform
        // 2c4: dup
        // 2c5: invokestatic java/util/Objects.requireNonNull (Ljava/lang/Object;)Ljava/lang/Object;
        // 2c8: pop
        // 2c9: astore 10
        // 2cb: bipush 0
        // 2cc: istore 11
        // 2ce: aload 10
        // 2d0: iload 11
        // 2d2: invokedynamic typeSwitch (Lcom/mojang/blaze3d/opengl/Uniform;I)I bsm=java/lang/runtime/SwitchBootstraps.typeSwitch (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ com/mojang/blaze3d/opengl/Uniform$Ubo, com/mojang/blaze3d/opengl/Uniform$Utb, com/mojang/blaze3d/opengl/Uniform$Sampler ]
        // 2d7: tableswitch 25 0 2 35 124 286
        // 2f0: new java/lang/MatchException
        // 2f3: dup
        // 2f4: aconst_null
        // 2f5: aconst_null
        // 2f6: invokespecial java/lang/MatchException.<init> (Ljava/lang/String;Ljava/lang/Throwable;)V
        // 2f9: athrow
        // 2fa: aload 10
        // 2fc: checkcast com/mojang/blaze3d/opengl/Uniform$Ubo
        // 2ff: astore 12
        // 301: aload 12
        // 303: invokevirtual com/mojang/blaze3d/opengl/Uniform$Ubo.blockBinding ()I
        // 306: istore 14
        // 308: iload 14
        // 30a: istore 15
        // 30c: bipush 1
        // 30d: ifeq 317
        // 310: iload 14
        // 312: istore 13
        // 314: goto 31d
        // 317: bipush 1
        // 318: istore 11
        // 31a: goto 2ce
        // 31d: iload 9
        // 31f: ifne 325
        // 322: goto 28b
        // 325: aload 1
        // 326: getfield com/mojang/blaze3d/opengl/GlRenderPass.uniforms Ljava/util/HashMap;
        // 329: aload 8
        // 32b: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 32e: checkcast com/mojang/blaze3d/buffers/GpuBufferSlice
        // 331: astore 14
        // 333: ldc_w 35345
        // 336: iload 13
        // 338: aload 14
        // 33a: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 33d: checkcast com/mojang/blaze3d/opengl/GlBuffer
        // 340: getfield com/mojang/blaze3d/opengl/GlBuffer.handle I
        // 343: aload 14
        // 345: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.offset ()J
        // 348: aload 14
        // 34a: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.length ()J
        // 34d: invokestatic org/lwjgl/opengl/GL32.glBindBufferRange (IIIJJ)V
        // 350: goto 4c6
        // 353: aload 10
        // 355: checkcast com/mojang/blaze3d/opengl/Uniform$Utb
        // 358: astore 14
        // 35a: aload 14
        // 35c: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.location ()I
        // 35f: istore 19
        // 361: iload 19
        // 363: istore 20
        // 365: bipush 1
        // 366: ifeq 3a1
        // 369: iload 19
        // 36b: istore 15
        // 36d: aload 14
        // 36f: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.samplerIndex ()I
        // 372: istore 19
        // 374: iload 19
        // 376: istore 20
        // 378: bipush 1
        // 379: ifeq 3a1
        // 37c: iload 19
        // 37e: istore 16
        // 380: aload 14
        // 382: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.format ()Lcom/mojang/blaze3d/textures/TextureFormat;
        // 385: astore 19
        // 387: aload 19
        // 389: astore 17
        // 38b: aload 14
        // 38d: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.texture ()I
        // 390: istore 19
        // 392: iload 19
        // 394: istore 20
        // 396: bipush 1
        // 397: ifeq 3a1
        // 39a: iload 19
        // 39c: istore 18
        // 39e: goto 3a7
        // 3a1: bipush 2
        // 3a2: istore 11
        // 3a4: goto 2ce
        // 3a7: iload 5
        // 3a9: ifne 3b1
        // 3ac: iload 9
        // 3ae: ifeq 3b8
        // 3b1: iload 15
        // 3b3: iload 16
        // 3b5: invokestatic com/mojang/blaze3d/opengl/GlStateManager._glUniform1i (II)V
        // 3b8: ldc_w 33984
        // 3bb: iload 16
        // 3bd: iadd
        // 3be: invokestatic com/mojang/blaze3d/opengl/GlStateManager._activeTexture (I)V
        // 3c1: ldc_w 35882
        // 3c4: iload 18
        // 3c6: invokestatic org/lwjgl/opengl/GL11C.glBindTexture (II)V
        // 3c9: iload 9
        // 3cb: ifeq 4c6
        // 3ce: aload 1
        // 3cf: getfield com/mojang/blaze3d/opengl/GlRenderPass.uniforms Ljava/util/HashMap;
        // 3d2: aload 8
        // 3d4: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 3d7: checkcast com/mojang/blaze3d/buffers/GpuBufferSlice
        // 3da: astore 19
        // 3dc: ldc_w 35882
        // 3df: aload 17
        // 3e1: invokestatic com/mojang/blaze3d/opengl/GlConst.toGlInternalId (Lcom/mojang/blaze3d/textures/TextureFormat;)I
        // 3e4: aload 19
        // 3e6: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 3e9: checkcast com/mojang/blaze3d/opengl/GlBuffer
        // 3ec: getfield com/mojang/blaze3d/opengl/GlBuffer.handle I
        // 3ef: invokestatic org/lwjgl/opengl/GL31.glTexBuffer (III)V
        // 3f2: goto 4c6
        // 3f5: aload 10
        // 3f7: checkcast com/mojang/blaze3d/opengl/Uniform$Sampler
        // 3fa: astore 19
        // 3fc: aload 19
        // 3fe: invokevirtual com/mojang/blaze3d/opengl/Uniform$Sampler.location ()I
        // 401: istore 22
        // 403: iload 22
        // 405: istore 23
        // 407: bipush 1
        // 408: ifeq 425
        // 40b: iload 22
        // 40d: istore 20
        // 40f: aload 19
        // 411: invokevirtual com/mojang/blaze3d/opengl/Uniform$Sampler.samplerIndex ()I
        // 414: istore 22
        // 416: iload 22
        // 418: istore 23
        // 41a: bipush 1
        // 41b: ifeq 425
        // 41e: iload 22
        // 420: istore 21
        // 422: goto 42b
        // 425: bipush 3
        // 426: istore 11
        // 428: goto 2ce
        // 42b: aload 1
        // 42c: getfield com/mojang/blaze3d/opengl/GlRenderPass.samplers Ljava/util/HashMap;
        // 42f: aload 8
        // 431: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 434: checkcast com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler
        // 437: astore 22
        // 439: aload 22
        // 43b: ifnonnull 441
        // 43e: goto 28b
        // 441: aload 22
        // 443: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.view ()Lcom/mojang/blaze3d/opengl/GlTextureView;
        // 446: astore 23
        // 448: iload 5
        // 44a: ifne 452
        // 44d: iload 9
        // 44f: ifeq 459
        // 452: iload 20
        // 454: iload 21
        // 456: invokestatic com/mojang/blaze3d/opengl/GlStateManager._glUniform1i (II)V
        // 459: ldc_w 33984
        // 45c: iload 21
        // 45e: iadd
        // 45f: invokestatic com/mojang/blaze3d/opengl/GlStateManager._activeTexture (I)V
        // 462: aload 23
        // 464: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 467: astore 24
        // 469: aload 24
        // 46b: invokevirtual com/mojang/blaze3d/opengl/GlTexture.usage ()I
        // 46e: bipush 16
        // 470: iand
        // 471: ifeq 487
        // 474: ldc_w 34067
        // 477: istore 25
        // 479: ldc_w 34067
        // 47c: aload 24
        // 47e: getfield com/mojang/blaze3d/opengl/GlTexture.id I
        // 481: invokestatic org/lwjgl/opengl/GL11.glBindTexture (II)V
        // 484: goto 494
        // 487: sipush 3553
        // 48a: istore 25
        // 48c: aload 24
        // 48e: getfield com/mojang/blaze3d/opengl/GlTexture.id I
        // 491: invokestatic com/mojang/blaze3d/opengl/GlStateManager._bindTexture (I)V
        // 494: iload 21
        // 496: aload 22
        // 498: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.sampler ()Lcom/mojang/blaze3d/opengl/GlSampler;
        // 49b: invokevirtual com/mojang/blaze3d/opengl/GlSampler.getId ()I
        // 49e: invokestatic org/lwjgl/opengl/GL33C.glBindSampler (II)V
        // 4a1: iload 25
        // 4a3: ldc_w 33084
        // 4a6: aload 23
        // 4a8: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.baseMipLevel ()I
        // 4ab: invokestatic com/mojang/blaze3d/opengl/GlStateManager._texParameter (III)V
        // 4ae: iload 25
        // 4b0: ldc_w 33085
        // 4b3: aload 23
        // 4b5: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.baseMipLevel ()I
        // 4b8: aload 23
        // 4ba: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.mipLevels ()I
        // 4bd: iadd
        // 4be: bipush 1
        // 4bf: isub
        // 4c0: invokestatic com/mojang/blaze3d/opengl/GlStateManager._texParameter (III)V
        // 4c3: goto 4c6
        // 4c6: goto 28b
        // 4c9: aload 1
        // 4ca: getfield com/mojang/blaze3d/opengl/GlRenderPass.dirtyUniforms Ljava/util/Set;
        // 4cd: invokeinterface java/util/Set.clear ()V 1
        // 4d2: aload 1
        // 4d3: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.isScissorEnabled ()Z
        // 4d6: ifeq 4f2
        // 4d9: invokestatic com/mojang/blaze3d/opengl/GlStateManager._enableScissorTest ()V
        // 4dc: aload 1
        // 4dd: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorX ()I
        // 4e0: aload 1
        // 4e1: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorY ()I
        // 4e4: aload 1
        // 4e5: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorWidth ()I
        // 4e8: aload 1
        // 4e9: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorHeight ()I
        // 4ec: invokestatic com/mojang/blaze3d/opengl/GlStateManager._scissorBox (IIII)V
        // 4ef: goto 4f5
        // 4f2: invokestatic com/mojang/blaze3d/opengl/GlStateManager._disableScissorTest ()V
        // 4f5: bipush 1
        // 4f6: ireturn
        // 4f7: astore 6
        // 4f9: new java/lang/MatchException
        // 4fc: dup
        // 4fd: aload 6
        // 4ff: invokevirtual java/lang/Throwable.toString ()Ljava/lang/String;
        // 502: aload 6
        // 504: invokespecial java/lang/MatchException.<init> (Ljava/lang/String;Ljava/lang/Throwable;)V
        // 507: athrow
        // try (295 -> 296): 508 java/lang/Throwable
        // try (332 -> 333): 508 java/lang/Throwable
        // try (341 -> 342): 508 java/lang/Throwable
        // try (350 -> 351): 508 java/lang/Throwable
        // try (355 -> 356): 508 java/lang/Throwable
        // try (402 -> 403): 508 java/lang/Throwable
        // try (411 -> 412): 508 java/lang/Throwable
    }

    private void applyPipelineState(final RenderPipeline pipeline) {
        if (this.lastPipeline != pipeline) {
            this.lastPipeline = pipeline;
            if (pipeline.getDepthTestFunction() != DepthTestFunction.NO_DEPTH_TEST) {
                GlStateManager._enableDepthTest();
                GlStateManager._depthFunc(GlConst.toGl(pipeline.getDepthTestFunction()));
            } else {
                GlStateManager._disableDepthTest();
            }

            if (pipeline.isCull()) {
                GlStateManager._enableCull();
            } else {
                GlStateManager._disableCull();
            }

            if (pipeline.getBlendFunction().isPresent()) {
                GlStateManager._enableBlend();
                BlendFunction blendFunction = pipeline.getBlendFunction().get();
                GlStateManager._blendFuncSeparate(
                    GlConst.toGl(blendFunction.sourceColor()),
                    GlConst.toGl(blendFunction.destColor()),
                    GlConst.toGl(blendFunction.sourceAlpha()),
                    GlConst.toGl(blendFunction.destAlpha())
                );
            } else {
                GlStateManager._disableBlend();
            }

            GlStateManager._polygonMode(1032, GlConst.toGl(pipeline.getPolygonMode()));
            GlStateManager._depthMask(pipeline.isWriteDepth());
            GlStateManager._colorMask(pipeline.isWriteColor(), pipeline.isWriteColor(), pipeline.isWriteColor(), pipeline.isWriteAlpha());
            if (pipeline.getDepthBiasConstant() == 0.0F && pipeline.getDepthBiasScaleFactor() == 0.0F) {
                GlStateManager._disablePolygonOffset();
            } else {
                GlStateManager._polygonOffset(pipeline.getDepthBiasScaleFactor(), pipeline.getDepthBiasConstant());
                GlStateManager._enablePolygonOffset();
            }

            switch (pipeline.getColorLogic()) {
                case NONE:
                    GlStateManager._disableColorLogicOp();
                    break;
                case OR_REVERSE:
                    GlStateManager._enableColorLogicOp();
                    GlStateManager._logicOp(5387);
            }
        }
    }

    public void finishRenderPass() {
        this.inRenderPass = false;
        GlStateManager._glBindFramebuffer(36160, 0);
        this.device.debugLabels().popDebugGroup();
    }

    protected GlDevice getDevice() {
        return this.device;
    }

    @Override
    public GpuQuery timerQueryBegin() {
        RenderSystem.assertOnRenderThread();
        if (this.activeTimerQuery != null) {
            throw new IllegalStateException("A GL_TIME_ELAPSED query is already active");
        }

        int queryId = GL32C.glGenQueries();
        GL32C.glBeginQuery(35007, queryId);
        this.activeTimerQuery = new GlTimerQuery(queryId);
        return this.activeTimerQuery;
    }

    @Override
    public void timerQueryEnd(final GpuQuery query) {
        RenderSystem.assertOnRenderThread();
        if (query != this.activeTimerQuery) {
            throw new IllegalStateException("Mismatched or duplicate GpuQuery when ending timerQuery");
        }

        GL32C.glEndQuery(35007);
        this.activeTimerQuery = null;
    }
}

