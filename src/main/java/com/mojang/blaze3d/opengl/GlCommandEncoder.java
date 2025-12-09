package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuQuery;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.Collections;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ARGB;
import org.jspecify.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.opengl.GL33C;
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

    protected GlCommandEncoder(GlDevice device) {
        this.device = device;
        this.readFbo = device.directStateAccess().createFrameBufferObject();
        this.drawFbo = device.directStateAccess().createFrameBufferObject();
    }

    @Override
    public RenderPass createRenderPass(Supplier<String> debugGroup, GpuTextureView colorTexture, OptionalInt clearColor) {
        return this.createRenderPass(debugGroup, colorTexture, clearColor, null, OptionalDouble.empty());
    }

    @Override
    public RenderPass createRenderPass(
        Supplier<String> debugGroup, GpuTextureView colorTexture, OptionalInt clearColor, @Nullable GpuTextureView depthTexture, OptionalDouble clearDepth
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
        this.device.debugLabels().pushDebugGroup(debugGroup);
        int i = ((GlTextureView)colorTexture).getFbo(this.device.directStateAccess(), depthTexture == null ? null : depthTexture.texture());
        GlStateManager._glBindFramebuffer(36160, i);
        int j = 0;
        if (clearColor.isPresent()) {
            int k = clearColor.getAsInt();
            GL11.glClearColor(ARGB.redFloat(k), ARGB.greenFloat(k), ARGB.blueFloat(k), ARGB.alphaFloat(k));
            j |= 16384;
        }

        if (depthTexture != null && clearDepth.isPresent()) {
            GL11.glClearDepth(clearDepth.getAsDouble());
            j |= 256;
        }

        if (j != 0) {
            GlStateManager._disableScissorTest();
            GlStateManager._depthMask(true);
            GlStateManager._colorMask(true, true, true, true);
            GlStateManager._clear(j);
        }

        GlStateManager._viewport(0, 0, colorTexture.getWidth(0), colorTexture.getHeight(0));
        this.lastPipeline = null;
        return new GlRenderPass(this, depthTexture != null);
    }

    @Override
    public void clearColorTexture(GpuTexture texture, int color) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.verifyColorTexture(texture);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)texture).id, 0, 0, 36160);
        GL11.glClearColor(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color));
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16384);
        GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearColorAndDepthTextures(GpuTexture colorTexture, int clearColor, GpuTexture depthTexture, double clearDepth) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.verifyColorTexture(colorTexture);
        this.verifyDepthTexture(depthTexture);
        int i = ((GlTexture)colorTexture).getFbo(this.device.directStateAccess(), depthTexture);
        GlStateManager._glBindFramebuffer(36160, i);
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
        GpuTexture colorTexture, int clearColor, GpuTexture depthTexture, double clearDepth, int scissorX, int scissorY, int scissorWidth, int scissorHeight
    ) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.verifyColorTexture(colorTexture);
        this.verifyDepthTexture(depthTexture);
        this.verifyRegion(colorTexture, scissorX, scissorY, scissorWidth, scissorHeight);
        int i = ((GlTexture)colorTexture).getFbo(this.device.directStateAccess(), depthTexture);
        GlStateManager._glBindFramebuffer(36160, i);
        GlStateManager._scissorBox(scissorX, scissorY, scissorWidth, scissorHeight);
        GlStateManager._enableScissorTest();
        GL11.glClearDepth(clearDepth);
        GL11.glClearColor(ARGB.redFloat(clearColor), ARGB.greenFloat(clearColor), ARGB.blueFloat(clearColor), ARGB.alphaFloat(clearColor));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    private void verifyRegion(GpuTexture texture, int regionX, int regionY, int regionWidth, int regionHeight) {
        if (regionX < 0 || regionX >= texture.getWidth(0)) {
            throw new IllegalArgumentException("regionX should not be outside of the texture");
        }

        if (regionY < 0 || regionY >= texture.getHeight(0)) {
            throw new IllegalArgumentException("regionY should not be outside of the texture");
        }

        if (regionWidth <= 0) {
            throw new IllegalArgumentException("regionWidth should be greater than 0");
        }

        if (regionX + regionWidth > texture.getWidth(0)) {
            throw new IllegalArgumentException("regionWidth + regionX should be less than the texture width");
        }

        if (regionHeight <= 0) {
            throw new IllegalArgumentException("regionHeight should be greater than 0");
        }

        if (regionY + regionHeight > texture.getHeight(0)) {
            throw new IllegalArgumentException("regionWidth + regionX should be less than the texture height");
        }
    }

    @Override
    public void clearDepthTexture(GpuTexture depthTexture, double clearDepth) {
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

    private void verifyColorTexture(GpuTexture texture) {
        if (!texture.getFormat().hasColorAspect()) {
            throw new IllegalStateException("Trying to clear a non-color texture as color");
        }

        if (texture.isClosed()) {
            throw new IllegalStateException("Color texture is closed");
        }

        if ((texture.usage() & 8) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_RENDER_ATTACHMENT");
        }

        if (texture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Clearing a texture with multiple layers or depths is not yet supported");
        }
    }

    private void verifyDepthTexture(GpuTexture texture) {
        if (!texture.getFormat().hasDepthAspect()) {
            throw new IllegalStateException("Trying to clear a non-depth texture as depth");
        }

        if (texture.isClosed()) {
            throw new IllegalStateException("Depth texture is closed");
        }

        if ((texture.usage() & 8) == 0) {
            throw new IllegalStateException("Depth texture must have USAGE_RENDER_ATTACHMENT");
        }

        if (texture.getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Clearing a texture with multiple layers or depths is not yet supported");
        }
    }

    @Override
    public void writeToBuffer(GpuBufferSlice slice, ByteBuffer buffer) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlBuffer glBuffer = (GlBuffer)slice.buffer();
        if (glBuffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if ((glBuffer.usage() & 8) == 0) {
            throw new IllegalStateException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
        }

        int i = buffer.remaining();
        if (i > slice.length()) {
            throw new IllegalArgumentException(
                "Cannot write more data than the slice allows (attempting to write " + i + " bytes into a slice of length " + slice.length() + ")"
            );
        }

        if (slice.length() + slice.offset() > glBuffer.size()) {
            throw new IllegalArgumentException(
                "Cannot write more data than this buffer can hold (attempting to write "
                    + i
                    + " bytes at offset "
                    + slice.offset()
                    + " to "
                    + glBuffer.size()
                    + " size buffer)"
            );
        }

        this.device.directStateAccess().bufferSubData(glBuffer.handle, slice.offset(), buffer, glBuffer.usage());
    }

    @Override
    public GpuBuffer.MappedView mapBuffer(GpuBuffer buffer, boolean read, boolean write) {
        return this.mapBuffer(buffer.slice(), read, write);
    }

    @Override
    public GpuBuffer.MappedView mapBuffer(GpuBufferSlice slice, boolean read, boolean write) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlBuffer glBuffer = (GlBuffer)slice.buffer();
        if (glBuffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (!read && !write) {
            throw new IllegalArgumentException("At least read or write must be true");
        }

        if (read && (glBuffer.usage() & 1) == 0) {
            throw new IllegalStateException("Buffer is not readable");
        }

        if (write && (glBuffer.usage() & 2) == 0) {
            throw new IllegalStateException("Buffer is not writable");
        }

        if (slice.offset() + slice.length() > glBuffer.size()) {
            throw new IllegalArgumentException(
                "Cannot map more data than this buffer can hold (attempting to map "
                    + slice.length()
                    + " bytes at offset "
                    + slice.offset()
                    + " from "
                    + glBuffer.size()
                    + " size buffer)"
            );
        }

        int i = 0;
        if (read) {
            i |= 1;
        }

        if (write) {
            i |= 34;
        }

        return this.device.getBufferStorage().mapBuffer(this.device.directStateAccess(), glBuffer, slice.offset(), slice.length(), i);
    }

    @Override
    public void copyToBuffer(GpuBufferSlice source, GpuBufferSlice target) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlBuffer glBuffer = (GlBuffer)source.buffer();
        if (glBuffer.closed) {
            throw new IllegalStateException("Source buffer already closed");
        }

        if ((glBuffer.usage() & 16) == 0) {
            throw new IllegalStateException("Source buffer needs USAGE_COPY_SRC to be a source for a copy");
        }

        GlBuffer glBuffer2 = (GlBuffer)target.buffer();
        if (glBuffer2.closed) {
            throw new IllegalStateException("Target buffer already closed");
        }

        if ((glBuffer2.usage() & 8) == 0) {
            throw new IllegalStateException("Target buffer needs USAGE_COPY_DST to be a destination for a copy");
        }

        if (source.length() != target.length()) {
            throw new IllegalArgumentException(
                "Cannot copy from slice of size " + source.length() + " to slice of size " + target.length() + ", they must be equal"
            );
        }

        if (source.offset() + source.length() > glBuffer.size()) {
            throw new IllegalArgumentException(
                "Cannot copy more data than the source buffer holds (attempting to copy "
                    + source.length()
                    + " bytes at offset "
                    + source.offset()
                    + " from "
                    + glBuffer.size()
                    + " size buffer)"
            );
        }

        if (target.offset() + target.length() > glBuffer2.size()) {
            throw new IllegalArgumentException(
                "Cannot copy more data than the target buffer can hold (attempting to copy "
                    + target.length()
                    + " bytes at offset "
                    + target.offset()
                    + " to "
                    + glBuffer2.size()
                    + " size buffer)"
            );
        }

        this.device.directStateAccess().copyBufferSubData(glBuffer.handle, glBuffer2.handle, source.offset(), target.offset(), source.length());
    }

    @Override
    public void writeToTexture(GpuTexture texture, NativeImage image) {
        int i = texture.getWidth(0);
        int j = texture.getHeight(0);
        if (image.getWidth() != i || image.getHeight() != j) {
            throw new IllegalArgumentException(
                "Cannot replace texture of size " + i + "x" + j + " with image of size " + image.getWidth() + "x" + image.getHeight()
            );
        }

        if (texture.isClosed()) {
            throw new IllegalStateException("Destination texture is closed");
        }

        if ((texture.usage() & 1) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
        }

        this.writeToTexture(texture, image, 0, 0, 0, 0, i, j, 0, 0);
    }

    @Override
    public void writeToTexture(
        GpuTexture texture, NativeImage image, int mipLevel, int depthOrLayer, int x, int y, int width, int height, int sourceX, int sourceY
    ) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < texture.getMipLevels()) {
            if (sourceX + width > image.getWidth() || sourceY + height > image.getHeight()) {
                throw new IllegalArgumentException(
                    "Copy source ("
                        + image.getWidth()
                        + "x"
                        + image.getHeight()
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

            if (x + width > texture.getWidth(mipLevel) || y + height > texture.getHeight(mipLevel)) {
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
                        + x
                        + "x"
                        + y
                        + " (at mip level "
                        + mipLevel
                        + ")"
                );
            }

            if (texture.isClosed()) {
                throw new IllegalStateException("Destination texture is closed");
            }

            if ((texture.usage() & 1) == 0) {
                throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
            }

            if (depthOrLayer >= texture.getDepthOrLayers()) {
                throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + texture.getDepthOrLayers());
            }

            int i;
            if ((texture.usage() & 16) != 0) {
                i = GlConst.CUBEMAP_TARGETS[depthOrLayer % 6];
                GL11.glBindTexture(34067, ((GlTexture)texture).id);
            } else {
                i = 3553;
                GlStateManager._bindTexture(((GlTexture)texture).id);
            }

            GlStateManager._pixelStore(3314, image.getWidth());
            GlStateManager._pixelStore(3316, sourceX);
            GlStateManager._pixelStore(3315, sourceY);
            GlStateManager._pixelStore(3317, image.format().components());
            GlStateManager._texSubImage2D(i, mipLevel, x, y, width, height, GlConst.toGl(image.format()), 5121, image.getPointer());
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + texture.getMipLevels());
        }
    }

    @Override
    public void writeToTexture(
        GpuTexture texture, ByteBuffer buffer, NativeImage.Format format, int mipLevel, int depthOrLayer, int x, int y, int width, int height
    ) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < texture.getMipLevels()) {
            if (width * height * format.components() > buffer.remaining()) {
                throw new IllegalArgumentException(
                    "Copy would overrun the source buffer (remaining length of "
                        + buffer.remaining()
                        + ", but copy is "
                        + width
                        + "x"
                        + height
                        + " of format "
                        + format
                        + ")"
                );
            }

            if (x + width > texture.getWidth(mipLevel) || y + height > texture.getHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + texture.getWidth(mipLevel)
                        + "x"
                        + texture.getHeight(mipLevel)
                        + ") is not large enough to write a rectangle of "
                        + width
                        + "x"
                        + height
                        + " at "
                        + x
                        + "x"
                        + y
                );
            }

            if (texture.isClosed()) {
                throw new IllegalStateException("Destination texture is closed");
            }

            if ((texture.usage() & 1) == 0) {
                throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
            }

            if (depthOrLayer >= texture.getDepthOrLayers()) {
                throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + texture.getDepthOrLayers());
            }

            int i;
            if ((texture.usage() & 16) != 0) {
                i = GlConst.CUBEMAP_TARGETS[depthOrLayer % 6];
                GL11.glBindTexture(34067, ((GlTexture)texture).id);
            } else {
                i = 3553;
                GlStateManager._bindTexture(((GlTexture)texture).id);
            }

            GlStateManager._pixelStore(3314, width);
            GlStateManager._pixelStore(3316, 0);
            GlStateManager._pixelStore(3315, 0);
            GlStateManager._pixelStore(3317, format.components());
            GlStateManager._texSubImage2D(i, mipLevel, x, y, width, height, GlConst.toGl(format), 5121, buffer);
        } else {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + texture.getMipLevels());
        }
    }

    @Override
    public void copyTextureToBuffer(GpuTexture texture, GpuBuffer buffer, long offset, Runnable task, int mipLevel) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        this.copyTextureToBuffer(texture, buffer, offset, task, mipLevel, 0, 0, texture.getWidth(mipLevel), texture.getHeight(mipLevel));
    }

    @Override
    public void copyTextureToBuffer(GpuTexture texture, GpuBuffer buffer, long offset, Runnable task, int mipLevel, int x, int y, int width, int height) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < texture.getMipLevels()) {
            if (texture.getWidth(mipLevel) * texture.getHeight(mipLevel) * texture.getFormat().pixelSize() + offset > buffer.size()) {
                throw new IllegalArgumentException(
                    "Buffer of size "
                        + buffer.size()
                        + " is not large enough to hold "
                        + width
                        + "x"
                        + height
                        + " pixels ("
                        + texture.getFormat().pixelSize()
                        + " bytes each) starting from offset "
                        + offset
                );
            }

            if ((texture.usage() & 2) == 0) {
                throw new IllegalArgumentException("Texture needs USAGE_COPY_SRC to be a source for a copy");
            }

            if ((buffer.usage() & 8) == 0) {
                throw new IllegalArgumentException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
            }

            if (x + width > texture.getWidth(mipLevel) || y + height > texture.getHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Copy source texture ("
                        + texture.getWidth(mipLevel)
                        + "x"
                        + texture.getHeight(mipLevel)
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

            if (texture.isClosed()) {
                throw new IllegalStateException("Source texture is closed");
            }

            if (buffer.isClosed()) {
                throw new IllegalStateException("Destination buffer is closed");
            }

            if (texture.getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
            }

            GlStateManager.clearGlErrors();
            this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, ((GlTexture)texture).glId(), 0, mipLevel, 36008);
            GlStateManager._glBindBuffer(35051, ((GlBuffer)buffer).handle);
            GlStateManager._pixelStore(3330, width);
            GlStateManager._readPixels(x, y, width, height, GlConst.toGlExternalId(texture.getFormat()), GlConst.toGlType(texture.getFormat()), offset);
            RenderSystem.queueFencedTask(task);
            GlStateManager._glFramebufferTexture2D(36008, 36064, 3553, 0, mipLevel);
            GlStateManager._glBindFramebuffer(36008, 0);
            GlStateManager._glBindBuffer(35051, 0);
            int i = GlStateManager._getError();
            if (i != 0) {
                throw new IllegalStateException("Couldn't perform copyTobuffer for texture " + texture.getLabel() + ": GL error " + i);
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + texture.getMipLevels());
        }
    }

    @Override
    public void copyTextureToTexture(GpuTexture source, GpuTexture destination, int mipLevel, int x, int y, int sourceX, int sourceY, int width, int height) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < source.getMipLevels() && mipLevel < destination.getMipLevels()) {
            if (x + width > destination.getWidth(mipLevel) || y + height > destination.getHeight(mipLevel)) {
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
                        + x
                        + "x"
                        + y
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
            boolean bl = source.getFormat().hasDepthAspect();
            int i = ((GlTexture)source).glId();
            int j = ((GlTexture)destination).glId();
            this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, bl ? 0 : i, bl ? i : 0, 0, 0);
            this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, bl ? 0 : j, bl ? j : 0, 0, 0);
            this.device
                .directStateAccess()
                .blitFrameBuffers(this.readFbo, this.drawFbo, sourceX, sourceY, width, height, x, y, width, height, bl ? 256 : 16384, 9728);
            int k = GlStateManager._getError();
            if (k != 0) {
                throw new IllegalStateException(
                    "Couldn't perform copyToTexture for texture " + source.getLabel() + " to " + destination.getLabel() + ": GL error " + k
                );
            }
        } else {
            throw new IllegalArgumentException(
                "Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + source.getMipLevels() + " and < " + destination.getMipLevels()
            );
        }
    }

    @Override
    public void presentTexture(GpuTextureView texture) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (!texture.texture().getFormat().hasColorAspect()) {
            throw new IllegalStateException("Cannot present a non-color texture!");
        }

        if ((texture.texture().usage() & 8) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_RENDER_ATTACHMENT to presented to the screen");
        }

        if (texture.texture().getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for presentation");
        }

        GlStateManager._disableScissorTest();
        GlStateManager._viewport(0, 0, texture.getWidth(0), texture.getHeight(0));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)texture.texture()).glId(), 0, 0, 0);
        this.device
            .directStateAccess()
            .blitFrameBuffers(this.drawFbo, 0, 0, 0, texture.getWidth(0), texture.getHeight(0), 0, 0, texture.getWidth(0), texture.getHeight(0), 16384, 9728);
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
        GlRenderPass renderPass,
        Collection<RenderPass.Draw<T>> draws,
        @Nullable GpuBuffer buffer,
        VertexFormat.@Nullable IndexType indexType,
        Collection<String> uniforms,
        T data
    ) {
        if (this.trySetup(renderPass, uniforms)) {
            if (indexType == null) {
                indexType = VertexFormat.IndexType.SHORT;
            }

            for (RenderPass.Draw<T> draw : draws) {
                VertexFormat.IndexType indexType2 = draw.indexType() == null ? indexType : draw.indexType();
                renderPass.setIndexBuffer(draw.indexBuffer() == null ? buffer : draw.indexBuffer(), indexType2);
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

                BiConsumer<T, RenderPass.UniformUploader> biConsumer = draw.uniformUploaderConsumer();
                if (biConsumer != null) {
                    biConsumer.accept(data, (string, gpuBufferSlice) -> {
                        if (renderPass.pipeline.program().getUniform(string) instanceof Uniform.Ubo(int j)) {
                            GL32.glBindBufferRange(35345, j, ((GlBuffer)gpuBufferSlice.buffer()).handle, gpuBufferSlice.offset(), gpuBufferSlice.length());
                        }
                    });
                }

                this.drawFromBuffers(renderPass, 0, draw.firstIndex(), draw.indexCount(), indexType2, renderPass.pipeline, 1);
            }
        }
    }

    protected void executeDraw(GlRenderPass renderPass, int firstIndex, int index, int indexCount, VertexFormat.@Nullable IndexType indexType, int primCount) {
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

                GlRenderPipeline glRenderPipeline = renderPass.pipeline;
                if (renderPass.vertexBuffers[0] == null && glRenderPipeline != null && !glRenderPipeline.info().getVertexFormat().getElements().isEmpty()) {
                    throw new IllegalStateException("Vertex format contains elements but vertex buffer at slot 0 is null");
                }

                if (renderPass.vertexBuffers[0] != null && renderPass.vertexBuffers[0].isClosed()) {
                    throw new IllegalStateException("Vertex buffer at slot 0 has been closed!");
                }

                if (renderPass.vertexBuffers[0] != null && (renderPass.vertexBuffers[0].usage() & 32) == 0) {
                    throw new IllegalStateException("Vertex buffer must have GpuBuffer.USAGE_VERTEX!");
                }
            }

            this.drawFromBuffers(renderPass, firstIndex, index, indexCount, indexType, renderPass.pipeline, primCount);
        }
    }

    private void drawFromBuffers(
        GlRenderPass renderPass,
        int firstIndex,
        int index,
        int indexCount,
        VertexFormat.@Nullable IndexType indexType,
        GlRenderPipeline pipeline,
        int primCount
    ) {
        this.device.vertexArrayCache().bindVertexArray(pipeline.info().getVertexFormat(), (GlBuffer)renderPass.vertexBuffers[0]);
        if (indexType != null) {
            GlStateManager._glBindBuffer(34963, ((GlBuffer)renderPass.indexBuffer).handle);
            if (primCount > 1) {
                if (firstIndex > 0) {
                    GL32.glDrawElementsInstancedBaseVertex(
                        GlConst.toGl(pipeline.info().getVertexFormatMode()),
                        indexCount,
                        GlConst.toGl(indexType),
                        (long)index * indexType.bytes,
                        primCount,
                        firstIndex
                    );
                } else {
                    GL31.glDrawElementsInstanced(
                        GlConst.toGl(pipeline.info().getVertexFormatMode()), indexCount, GlConst.toGl(indexType), (long)index * indexType.bytes, primCount
                    );
                }
            } else if (firstIndex > 0) {
                GL32.glDrawElementsBaseVertex(
                    GlConst.toGl(pipeline.info().getVertexFormatMode()), indexCount, GlConst.toGl(indexType), (long)index * indexType.bytes, firstIndex
                );
            } else {
                GlStateManager._drawElements(
                    GlConst.toGl(pipeline.info().getVertexFormatMode()), indexCount, GlConst.toGl(indexType), (long)index * indexType.bytes
                );
            }
        } else if (primCount > 1) {
            GL31.glDrawArraysInstanced(GlConst.toGl(pipeline.info().getVertexFormatMode()), firstIndex, indexCount, primCount);
        } else {
            GlStateManager._drawArrays(GlConst.toGl(pipeline.info().getVertexFormatMode()), firstIndex, indexCount);
        }
    }

    private boolean trySetup(GlRenderPass renderPass, Collection<String> uniforms) {
        if (GlRenderPass.VALIDATION) {
            if (renderPass.pipeline == null) {
                throw new IllegalStateException("Can't draw without a render pipeline");
            }

            if (renderPass.pipeline.program() == GlProgram.INVALID_PROGRAM) {
                throw new IllegalStateException("Pipeline contains invalid shader program");
            }

            for (RenderPipeline.UniformDescription uniformDescription : renderPass.pipeline.info().getUniforms()) {
                GpuBufferSlice gpuBufferSlice = renderPass.uniforms.get(uniformDescription.name());
                if (!uniforms.contains(uniformDescription.name())) {
                    if (gpuBufferSlice == null) {
                        throw new IllegalStateException("Missing uniform " + uniformDescription.name() + " (should be " + uniformDescription.type() + ")");
                    }

                    if (uniformDescription.type() == UniformType.UNIFORM_BUFFER) {
                        if (gpuBufferSlice.buffer().isClosed()) {
                            throw new IllegalStateException("Uniform buffer " + uniformDescription.name() + " is already closed");
                        }

                        if ((gpuBufferSlice.buffer().usage() & 128) == 0) {
                            throw new IllegalStateException("Uniform buffer " + uniformDescription.name() + " must have GpuBuffer.USAGE_UNIFORM");
                        }
                    }

                    if (uniformDescription.type() == UniformType.TEXEL_BUFFER) {
                        if (gpuBufferSlice.offset() != 0L || gpuBufferSlice.length() != gpuBufferSlice.buffer().size()) {
                            throw new IllegalStateException("Uniform texel buffers do not support a slice of a buffer, must be entire buffer");
                        }

                        if (uniformDescription.textureFormat() == null) {
                            throw new IllegalStateException("Invalid uniform texel buffer " + uniformDescription.name() + " (missing a texture format)");
                        }
                    }
                }
            }

            for (Entry<String, Uniform> entry : renderPass.pipeline.program().getUniforms().entrySet()) {
                if (entry.getValue() instanceof Uniform.Sampler) {
                    String string = entry.getKey();
                    GlRenderPass.TextureViewAndSampler textureViewAndSampler = renderPass.samplers.get(string);
                    if (textureViewAndSampler == null) {
                        throw new IllegalStateException("Missing sampler " + string);
                    }

                    GlTextureView glTextureView = textureViewAndSampler.view();
                    if (glTextureView.isClosed()) {
                        throw new IllegalStateException("Texture view " + string + " (" + glTextureView.texture().getLabel() + ") has been closed!");
                    }

                    if ((glTextureView.texture().usage() & 4) == 0) {
                        throw new IllegalStateException(
                            "Texture view " + string + " (" + glTextureView.texture().getLabel() + ") must have USAGE_TEXTURE_BINDING!"
                        );
                    }

                    if (textureViewAndSampler.sampler().isClosed()) {
                        throw new IllegalStateException("Sampler for " + string + " (" + glTextureView.texture().getLabel() + ") has been closed!");
                    }
                }
            }

            if (renderPass.pipeline.info().wantsDepthTexture() && !renderPass.hasDepthTexture()) {
                LOGGER.warn("Render pipeline {} wants a depth texture but none was provided - this is probably a bug", renderPass.pipeline.info().getLocation());
            }
        } else if (renderPass.pipeline == null || renderPass.pipeline.program() == GlProgram.INVALID_PROGRAM) {
            return false;
        }

        RenderPipeline renderPipeline = renderPass.pipeline.info();
        GlProgram glProgram = renderPass.pipeline.program();
        this.applyPipelineState(renderPipeline);
        boolean bl = this.lastProgram != glProgram;
        if (bl) {
            GlStateManager._glUseProgram(glProgram.getProgramId());
            this.lastProgram = glProgram;
        }

        for (Entry<String, Uniform> entry2 : glProgram.getUniforms().entrySet()) {
            String string2 = entry2.getKey();
            boolean bl2 = renderPass.dirtyUniforms.contains(string2);
            switch ((Uniform)entry2.getValue()) {
                case Uniform.Ubo(int i):
                    if (bl2) {
                        GpuBufferSlice gpuBufferSlice2 = renderPass.uniforms.get(string2);
                        GL32.glBindBufferRange(35345, i, ((GlBuffer)gpuBufferSlice2.buffer()).handle, gpuBufferSlice2.offset(), gpuBufferSlice2.length());
                    }
                    break;
                case Uniform.Utb(int j, int k, TextureFormat textureFormat, int l):
                    if (bl || bl2) {
                        GlStateManager._glUniform1i(j, k);
                    }

                    GlStateManager._activeTexture(33984 + k);
                    GL11C.glBindTexture(35882, l);
                    if (bl2) {
                        GpuBufferSlice gpuBufferSlice3 = renderPass.uniforms.get(string2);
                        GL31.glTexBuffer(35882, GlConst.toGlInternalId(textureFormat), ((GlBuffer)gpuBufferSlice3.buffer()).handle);
                    }
                    break;
                case Uniform.Sampler(int m, int n):
                    GlRenderPass.TextureViewAndSampler textureViewAndSampler2 = renderPass.samplers.get(string2);
                    if (textureViewAndSampler2 == null) {
                        break;
                    }

                    GlTextureView glTextureView2 = textureViewAndSampler2.view();
                    if (bl || bl2) {
                        GlStateManager._glUniform1i(m, n);
                    }

                    GlStateManager._activeTexture(33984 + n);
                    GlTexture glTexture = glTextureView2.texture();
                    int o;
                    if ((glTexture.usage() & 16) != 0) {
                        o = 34067;
                        GL11.glBindTexture(34067, glTexture.id);
                    } else {
                        o = 3553;
                        GlStateManager._bindTexture(glTexture.id);
                    }

                    GL33C.glBindSampler(n, textureViewAndSampler2.sampler().getId());
                    GlStateManager._texParameter(o, 33084, glTextureView2.baseMipLevel());
                    GlStateManager._texParameter(o, 33085, glTextureView2.baseMipLevel() + glTextureView2.mipLevels() - 1);
                    break;
                default:
                    throw new MatchException(null, null);
            }
        }

        renderPass.dirtyUniforms.clear();
        if (renderPass.isScissorEnabled()) {
            GlStateManager._enableScissorTest();
            GlStateManager._scissorBox(renderPass.getScissorX(), renderPass.getScissorY(), renderPass.getScissorWidth(), renderPass.getScissorHeight());
        } else {
            GlStateManager._disableScissorTest();
        }

        return true;
    }

    private void applyPipelineState(RenderPipeline pipeline) {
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

        int i = GL32C.glGenQueries();
        GL32C.glBeginQuery(35007, i);
        this.activeTimerQuery = new GlTimerQuery(i);
        return this.activeTimerQuery;
    }

    @Override
    public void timerQueryEnd(GpuQuery query) {
        RenderSystem.assertOnRenderThread();
        if (query != this.activeTimerQuery) {
            throw new IllegalStateException("Mismatched or duplicate GpuQuery when ending timerQuery");
        }

        GL32C.glEndQuery(35007);
        this.activeTimerQuery = null;
    }
}

