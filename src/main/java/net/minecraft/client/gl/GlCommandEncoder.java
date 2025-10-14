package net.minecraft.client.gl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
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
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.GlTextureView;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.util.math.ColorHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GL33C;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GlCommandEncoder implements CommandEncoder {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final GlBackend backend;
    private final int temporaryFb1;
    private final int temporaryFb2;
    @Nullable
    private RenderPipeline currentPipeline;
    private boolean renderPassOpen;
    @Nullable
    private ShaderProgram currentProgram;
    @Nullable
    private GlTimerQuery timerQuery;

    protected GlCommandEncoder(GlBackend backend) {
        this.backend = backend;
        this.temporaryFb1 = backend.getBufferManager().createFramebuffer();
        this.temporaryFb2 = backend.getBufferManager().createFramebuffer();
    }

    @Override
    public RenderPass createRenderPass(Supplier<String> labelGetter, GpuTextureView colorAttachment, OptionalInt clearColor) {
        return this.createRenderPass(labelGetter, colorAttachment, clearColor, null, OptionalDouble.empty());
    }

    @Override
    public RenderPass createRenderPass(
        Supplier<String> labelGetter,
        GpuTextureView colorAttachment,
        OptionalInt clearColor,
        @Nullable GpuTextureView depthAttachment,
        OptionalDouble clearDepth
    ) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (clearDepth.isPresent() && depthAttachment == null) {
            LOGGER.warn("Depth clear value was provided but no depth texture is being used");
        }

        if (colorAttachment.isClosed()) {
            throw new IllegalStateException("Color texture is closed");
        }

        if ((colorAttachment.texture().usage() & 8) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_RENDER_ATTACHMENT");
        }

        if (colorAttachment.texture().getDepthOrLayers() > 1) {
            throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported as an attachment");
        }

        if (depthAttachment != null) {
            if (depthAttachment.isClosed()) {
                throw new IllegalStateException("Depth texture is closed");
            }

            if ((depthAttachment.texture().usage() & 8) == 0) {
                throw new IllegalStateException("Depth texture must have USAGE_RENDER_ATTACHMENT");
            }

            if (depthAttachment.texture().getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported as an attachment");
            }
        }

        this.renderPassOpen = true;
        this.backend.getDebugLabelManager().pushDebugGroup(labelGetter);
        int i = ((GlTexture)colorAttachment.texture())
            .getOrCreateFramebuffer(this.backend.getBufferManager(), depthAttachment == null ? null : depthAttachment.texture());
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, i);
        int j = 0;
        if (clearColor.isPresent()) {
            int k = clearColor.getAsInt();
            GL11.glClearColor(ColorHelper.getRedFloat(k), ColorHelper.getGreenFloat(k), ColorHelper.getBlueFloat(k), ColorHelper.getAlphaFloat(k));
            j |= 16384;
        }

        if (depthAttachment != null && clearDepth.isPresent()) {
            GL11.glClearDepth(clearDepth.getAsDouble());
            j |= 256;
        }

        if (j != 0) {
            GlStateManager._disableScissorTest();
            GlStateManager._depthMask(true);
            GlStateManager._colorMask(true, true, true, true);
            GlStateManager._clear(j);
        }

        GlStateManager._viewport(0, 0, colorAttachment.getWidth(0), colorAttachment.getHeight(0));
        this.currentPipeline = null;
        return new RenderPassImpl(this, depthAttachment != null);
    }

    @Override
    public void clearColorTexture(GpuTexture texture, int color) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.validateColorAttachment(texture);
        this.backend.getBufferManager().setupFramebuffer(this.temporaryFb2, ((GlTexture)texture).glId, 0, 0, GlConst.GL_FRAMEBUFFER);
        GL11.glClearColor(ColorHelper.getRedFloat(color), ColorHelper.getGreenFloat(color), ColorHelper.getBlueFloat(color), ColorHelper.getAlphaFloat(color));
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16384);
        GlStateManager._glFramebufferTexture2D(GlConst.GL_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, 0, 0);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void clearColorAndDepthTextures(GpuTexture colorAttachment, int color, GpuTexture depthAttachment, double depth) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.validateColorAttachment(colorAttachment);
        this.validateDepthAttachment(depthAttachment);
        int i = ((GlTexture)colorAttachment).getOrCreateFramebuffer(this.backend.getBufferManager(), depthAttachment);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, i);
        GlStateManager._disableScissorTest();
        GL11.glClearDepth(depth);
        GL11.glClearColor(ColorHelper.getRedFloat(color), ColorHelper.getGreenFloat(color), ColorHelper.getBlueFloat(color), ColorHelper.getAlphaFloat(color));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void clearColorAndDepthTextures(
        GpuTexture colorAttachment, int color, GpuTexture depthAttachment, double depth, int scissorX, int scissorY, int scissorWidth, int scissorHeight
    ) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.validateColorAttachment(colorAttachment);
        this.validateDepthAttachment(depthAttachment);
        this.validate(colorAttachment, scissorX, scissorY, scissorWidth, scissorHeight);
        int i = ((GlTexture)colorAttachment).getOrCreateFramebuffer(this.backend.getBufferManager(), depthAttachment);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, i);
        GlStateManager._scissorBox(scissorX, scissorY, scissorWidth, scissorHeight);
        GlStateManager._enableScissorTest();
        GL11.glClearDepth(depth);
        GL11.glClearColor(ColorHelper.getRedFloat(color), ColorHelper.getGreenFloat(color), ColorHelper.getBlueFloat(color), ColorHelper.getAlphaFloat(color));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    private void validate(GpuTexture texture, int regionX, int regionY, int regionWidth, int regionHeight) {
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
    public void clearDepthTexture(GpuTexture texture, double depth) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        this.validateDepthAttachment(texture);
        this.backend.getBufferManager().setupFramebuffer(this.temporaryFb2, 0, ((GlTexture)texture).glId, 0, GlConst.GL_FRAMEBUFFER);
        GL11.glDrawBuffer(0);
        GL11.glClearDepth(depth);
        GlStateManager._depthMask(true);
        GlStateManager._disableScissorTest();
        GlStateManager._clear(256);
        GL11.glDrawBuffer(GlConst.GL_COLOR_ATTACHMENT0);
        GlStateManager._glFramebufferTexture2D(GlConst.GL_FRAMEBUFFER, GlConst.GL_DEPTH_ATTACHMENT, GlConst.GL_TEXTURE_2D, 0, 0);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    private void validateColorAttachment(GpuTexture texture) {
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

    private void validateDepthAttachment(GpuTexture texture) {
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
    public void writeToBuffer(GpuBufferSlice slice, ByteBuffer source) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlGpuBuffer glGpuBuffer = (GlGpuBuffer)slice.buffer();
        if (glGpuBuffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if ((glGpuBuffer.usage() & GpuBuffer.USAGE_COPY_DST) == 0) {
            throw new IllegalStateException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
        }

        int i = source.remaining();
        if (i > slice.length()) {
            throw new IllegalArgumentException(
                "Cannot write more data than the slice allows (attempting to write " + i + " bytes into a slice of length " + slice.length() + ")"
            );
        }

        if (slice.length() + slice.offset() > glGpuBuffer.size()) {
            throw new IllegalArgumentException(
                "Cannot write more data than this buffer can hold (attempting to write "
                    + i
                    + " bytes at offset "
                    + slice.offset()
                    + " to "
                    + glGpuBuffer.size()
                    + " size buffer)"
            );
        }

        this.backend.getBufferManager().setBufferSubData(glGpuBuffer.id, slice.offset(), source, glGpuBuffer.usage());
    }

    @Override
    public GpuBuffer.MappedView mapBuffer(GpuBuffer buffer, boolean read, boolean write) {
        return this.mapBuffer(buffer.slice(), read, write);
    }

    @Override
    public GpuBuffer.MappedView mapBuffer(GpuBufferSlice slice, boolean read, boolean write) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlGpuBuffer glGpuBuffer = (GlGpuBuffer)slice.buffer();
        if (glGpuBuffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (!read && !write) {
            throw new IllegalArgumentException("At least read or write must be true");
        }

        if (read && (glGpuBuffer.usage() & GpuBuffer.USAGE_MAP_READ) == 0) {
            throw new IllegalStateException("Buffer is not readable");
        }

        if (write && (glGpuBuffer.usage() & GpuBuffer.USAGE_MAP_WRITE) == 0) {
            throw new IllegalStateException("Buffer is not writable");
        }

        if (slice.offset() + slice.length() > glGpuBuffer.size()) {
            throw new IllegalArgumentException(
                "Cannot map more data than this buffer can hold (attempting to map "
                    + slice.length()
                    + " bytes at offset "
                    + slice.offset()
                    + " from "
                    + glGpuBuffer.size()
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

        return this.backend.getGpuBufferManager().mapBufferRange(this.backend.getBufferManager(), glGpuBuffer, slice.offset(), slice.length(), i);
    }

    @Override
    public void copyToBuffer(GpuBufferSlice from, GpuBufferSlice to) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlGpuBuffer glGpuBuffer = (GlGpuBuffer)from.buffer();
        if (glGpuBuffer.closed) {
            throw new IllegalStateException("Source buffer already closed");
        }

        if ((glGpuBuffer.usage() & GpuBuffer.USAGE_COPY_SRC) == 0) {
            throw new IllegalStateException("Source buffer needs USAGE_COPY_SRC to be a source for a copy");
        }

        GlGpuBuffer glGpuBuffer2 = (GlGpuBuffer)to.buffer();
        if (glGpuBuffer2.closed) {
            throw new IllegalStateException("Target buffer already closed");
        }

        if ((glGpuBuffer2.usage() & GpuBuffer.USAGE_COPY_DST) == 0) {
            throw new IllegalStateException("Target buffer needs USAGE_COPY_DST to be a destination for a copy");
        }

        if (from.length() != to.length()) {
            throw new IllegalArgumentException("Cannot copy from slice of size " + from.length() + " to slice of size " + to.length() + ", they must be equal");
        }

        if (from.offset() + from.length() > glGpuBuffer.size()) {
            throw new IllegalArgumentException(
                "Cannot copy more data than the source buffer holds (attempting to copy "
                    + from.length()
                    + " bytes at offset "
                    + from.offset()
                    + " from "
                    + glGpuBuffer.size()
                    + " size buffer)"
            );
        }

        if (to.offset() + to.length() > glGpuBuffer2.size()) {
            throw new IllegalArgumentException(
                "Cannot copy more data than the target buffer can hold (attempting to copy "
                    + to.length()
                    + " bytes at offset "
                    + to.offset()
                    + " to "
                    + glGpuBuffer2.size()
                    + " size buffer)"
            );
        }

        this.backend.getBufferManager().copyBufferSubData(glGpuBuffer.id, glGpuBuffer2.id, from.offset(), to.offset(), from.length());
    }

    @Override
    public void writeToTexture(GpuTexture target, NativeImage source) {
        int i = target.getWidth(0);
        int j = target.getHeight(0);
        if (source.getWidth() != i || source.getHeight() != j) {
            throw new IllegalArgumentException(
                "Cannot replace texture of size " + i + "x" + j + " with image of size " + source.getWidth() + "x" + source.getHeight()
            );
        }

        if (target.isClosed()) {
            throw new IllegalStateException("Destination texture is closed");
        }

        if ((target.usage() & 1) == 0) {
            throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
        }

        this.writeToTexture(target, source, 0, 0, 0, 0, i, j, 0, 0);
    }

    @Override
    public void writeToTexture(
        GpuTexture target, NativeImage source, int mipLevel, int depth, int offsetX, int offsetY, int width, int height, int skipPixels, int skipRows
    ) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < target.getMipLevels()) {
            if (skipPixels + width > source.getWidth() || skipRows + height > source.getHeight()) {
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
                        + skipPixels
                        + "x"
                        + skipRows
                );
            }

            if (offsetX + width > target.getWidth(mipLevel) || offsetY + height > target.getHeight(mipLevel)) {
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
                        + offsetX
                        + "x"
                        + offsetY
                        + " (at mip level "
                        + mipLevel
                        + ")"
                );
            }

            if (target.isClosed()) {
                throw new IllegalStateException("Destination texture is closed");
            }

            if ((target.usage() & 1) == 0) {
                throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
            }

            if (depth >= target.getDepthOrLayers()) {
                throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + target.getDepthOrLayers());
            }

            int i;
            if ((target.usage() & 16) != 0) {
                i = GlConst.CUBEMAP_TARGETS[depth % 6];
                GL11.glBindTexture(34067, ((GlTexture)target).glId);
            } else {
                i = GlConst.GL_TEXTURE_2D;
                GlStateManager._bindTexture(((GlTexture)target).glId);
            }

            GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, source.getWidth());
            GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, skipPixels);
            GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, skipRows);
            GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, source.getFormat().getChannelCount());
            GlStateManager._texSubImage2D(
                i, mipLevel, offsetX, offsetY, width, height, GlConst.toGl(source.getFormat()), GlConst.GL_UNSIGNED_BYTE, source.imageId()
            );
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + target.getMipLevels());
        }
    }

    @Override
    public void writeToTexture(
        GpuTexture target, ByteBuffer buf, NativeImage.Format format, int mipLevel, int depth, int offsetX, int offsetY, int width, int height
    ) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < target.getMipLevels()) {
            if (width * height * format.getChannelCount() > buf.remaining()) {
                throw new IllegalArgumentException(
                    "Copy would overrun the source buffer (remaining length of "
                        + buf.remaining()
                        + ", but copy is "
                        + width
                        + "x"
                        + height
                        + " of format "
                        + format
                        + ")"
                );
            }

            if (offsetX + width > target.getWidth(mipLevel) || offsetY + height > target.getHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + target.getWidth(mipLevel)
                        + "x"
                        + target.getHeight(mipLevel)
                        + ") is not large enough to write a rectangle of "
                        + width
                        + "x"
                        + height
                        + " at "
                        + offsetX
                        + "x"
                        + offsetY
                );
            }

            if (target.isClosed()) {
                throw new IllegalStateException("Destination texture is closed");
            }

            if ((target.usage() & 1) == 0) {
                throw new IllegalStateException("Color texture must have USAGE_COPY_DST to be a destination for a write");
            }

            if (depth >= target.getDepthOrLayers()) {
                throw new UnsupportedOperationException("Depth or layer is out of range, must be >= 0 and < " + target.getDepthOrLayers());
            }

            int i;
            if ((target.usage() & 16) != 0) {
                i = GlConst.CUBEMAP_TARGETS[depth % 6];
                GL11.glBindTexture(34067, ((GlTexture)target).glId);
            } else {
                i = GlConst.GL_TEXTURE_2D;
                GlStateManager._bindTexture(((GlTexture)target).glId);
            }

            GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, width);
            GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, 0);
            GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, 0);
            GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, format.getChannelCount());
            GlStateManager._texSubImage2D(i, mipLevel, offsetX, offsetY, width, height, GlConst.toGl(format), GlConst.GL_UNSIGNED_BYTE, buf);
        } else {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + target.getMipLevels());
        }
    }

    @Override
    public void copyTextureToBuffer(GpuTexture source, GpuBuffer target, int offset, Runnable dataUploadedCallback, int mipLevel) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        this.copyTextureToBuffer(source, target, offset, dataUploadedCallback, mipLevel, 0, 0, source.getWidth(mipLevel), source.getHeight(mipLevel));
    }

    @Override
    public void copyTextureToBuffer(
        GpuTexture source, GpuBuffer target, int offset, Runnable dataUploadedCallback, int mipLevel, int intoX, int intoY, int width, int height
    ) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < source.getMipLevels()) {
            if (source.getWidth(mipLevel) * source.getHeight(mipLevel) * source.getFormat().pixelSize() + offset > target.size()) {
                throw new IllegalArgumentException(
                    "Buffer of size "
                        + target.size()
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

            if ((target.usage() & GpuBuffer.USAGE_COPY_DST) == 0) {
                throw new IllegalArgumentException("Buffer needs USAGE_COPY_DST to be a destination for a copy");
            }

            if (intoX + width > source.getWidth(mipLevel) || intoY + height > source.getHeight(mipLevel)) {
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
                        + intoX
                        + ","
                        + intoY
                );
            }

            if (source.isClosed()) {
                throw new IllegalStateException("Source texture is closed");
            }

            if (target.isClosed()) {
                throw new IllegalStateException("Destination buffer is closed");
            }

            if (source.getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
            }

            GlStateManager.clearGlErrors();
            this.backend.getBufferManager().setupFramebuffer(this.temporaryFb1, ((GlTexture)source).getGlId(), 0, mipLevel, GlConst.GL_READ_FRAMEBUFFER);
            GlStateManager._glBindBuffer(GlConst.GL_PIXEL_PACK_BUFFER, ((GlGpuBuffer)target).id);
            GlStateManager._pixelStore(GlConst.GL_PACK_ROW_LENGTH, width);
            GlStateManager._readPixels(intoX, intoY, width, height, GlConst.toGlExternalId(source.getFormat()), GlConst.toGlType(source.getFormat()), offset);
            RenderSystem.queueFencedTask(dataUploadedCallback);
            GlStateManager._glFramebufferTexture2D(GlConst.GL_READ_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, 0, mipLevel);
            GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
            GlStateManager._glBindBuffer(GlConst.GL_PIXEL_PACK_BUFFER, 0);
            int i = GlStateManager._getError();
            if (i != 0) {
                throw new IllegalStateException("Couldn't perform copyTobuffer for texture " + source.getLabel() + ": GL error " + i);
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + source.getMipLevels());
        }
    }

    @Override
    public void copyTextureToTexture(GpuTexture source, GpuTexture target, int mipLevel, int intoX, int intoY, int sourceX, int sourceY, int width, int height) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < source.getMipLevels() && mipLevel < target.getMipLevels()) {
            if (intoX + width > target.getWidth(mipLevel) || intoY + height > target.getHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + target.getWidth(mipLevel)
                        + "x"
                        + target.getHeight(mipLevel)
                        + ") is not large enough to write a rectangle of "
                        + width
                        + "x"
                        + height
                        + " at "
                        + intoX
                        + "x"
                        + intoY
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

            if (target.isClosed()) {
                throw new IllegalStateException("Destination texture is closed");
            }

            if ((source.usage() & 2) == 0) {
                throw new IllegalArgumentException("Texture needs USAGE_COPY_SRC to be a source for a copy");
            }

            if ((target.usage() & 1) == 0) {
                throw new IllegalArgumentException("Texture needs USAGE_COPY_DST to be a destination for a copy");
            }

            if (source.getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
            }

            if (target.getDepthOrLayers() > 1) {
                throw new UnsupportedOperationException("Textures with multiple depths or layers are not yet supported for copying");
            }

            GlStateManager.clearGlErrors();
            GlStateManager._disableScissorTest();
            boolean bl = source.getFormat().hasDepthAspect();
            int i = ((GlTexture)source).getGlId();
            int j = ((GlTexture)target).getGlId();
            this.backend.getBufferManager().setupFramebuffer(this.temporaryFb1, bl ? 0 : i, bl ? i : 0, 0, 0);
            this.backend.getBufferManager().setupFramebuffer(this.temporaryFb2, bl ? 0 : j, bl ? j : 0, 0, 0);
            this.backend
                .getBufferManager()
                .setupBlitFramebuffer(
                    this.temporaryFb1,
                    this.temporaryFb2,
                    sourceX,
                    sourceY,
                    width,
                    height,
                    intoX,
                    intoY,
                    width,
                    height,
                    bl ? GlConst.GL_DEPTH_BUFFER_BIT : GlConst.GL_COLOR_BUFFER_BIT,
                    GlConst.GL_NEAREST
                );
            int k = GlStateManager._getError();
            if (k != 0) {
                throw new IllegalStateException(
                    "Couldn't perform copyToTexture for texture " + source.getLabel() + " to " + target.getLabel() + ": GL error " + k
                );
            }
        } else {
            throw new IllegalArgumentException(
                "Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + source.getMipLevels() + " and < " + target.getMipLevels()
            );
        }
    }

    @Override
    public void presentTexture(GpuTextureView texture) {
        if (this.renderPassOpen) {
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
        this.backend.getBufferManager().setupFramebuffer(this.temporaryFb2, ((GlTexture)texture.texture()).getGlId(), 0, 0, 0);
        this.backend
            .getBufferManager()
            .setupBlitFramebuffer(
                this.temporaryFb2,
                0,
                0,
                0,
                texture.getWidth(0),
                texture.getHeight(0),
                0,
                0,
                texture.getWidth(0),
                texture.getHeight(0),
                GlConst.GL_COLOR_BUFFER_BIT,
                GlConst.GL_NEAREST
            );
    }

    @Override
    public GpuFence createFence() {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        } else {
            return new GlGpuFence();
        }
    }

    protected <T> void drawObjectsWithRenderPass(
        RenderPassImpl pass,
        Collection<RenderPass.RenderObject<T>> objects,
        @Nullable GpuBuffer indexBuffer,
        @Nullable VertexFormat.IndexType indexType,
        Collection<String> validationSkippedUniforms,
        T object
    ) {
        if (this.setupRenderPass(pass, validationSkippedUniforms)) {
            if (indexType == null) {
                indexType = VertexFormat.IndexType.SHORT;
            }

            for (RenderPass.RenderObject<T> renderObject : objects) {
                VertexFormat.IndexType indexType2 = renderObject.indexType() == null ? indexType : renderObject.indexType();
                pass.setIndexBuffer(renderObject.indexBuffer() == null ? indexBuffer : renderObject.indexBuffer(), indexType2);
                pass.setVertexBuffer(renderObject.slot(), renderObject.vertexBuffer());
                if (RenderPassImpl.IS_DEVELOPMENT) {
                    if (pass.indexBuffer == null) {
                        throw new IllegalStateException("Missing index buffer");
                    }

                    if (pass.indexBuffer.isClosed()) {
                        throw new IllegalStateException("Index buffer has been closed!");
                    }

                    if (pass.vertexBuffers[0] == null) {
                        throw new IllegalStateException("Missing vertex buffer at slot 0");
                    }

                    if (pass.vertexBuffers[0].isClosed()) {
                        throw new IllegalStateException("Vertex buffer at slot 0 has been closed!");
                    }
                }

                BiConsumer<T, RenderPass.UniformUploader> biConsumer = renderObject.uniformUploaderConsumer();
                if (biConsumer != null) {
                    biConsumer.accept(
                        object,
                        (name, gpuBufferSlice) -> {
                            if (pass.pipeline.program().getUniform(name) instanceof GlUniform.UniformBuffer(int j)) {
                                GL32.glBindBufferRange(
                                    GlConst.GL_UNIFORM_BUFFER, j, ((GlGpuBuffer)gpuBufferSlice.buffer()).id, gpuBufferSlice.offset(), gpuBufferSlice.length()
                                );
                            }
                        }
                    );
                }

                this.drawObjectWithRenderPass(pass, 0, renderObject.firstIndex(), renderObject.indexCount(), indexType2, pass.pipeline, 1);
            }
        }
    }

    protected void drawBoundObjectWithRenderPass(
        RenderPassImpl pass, int baseVertex, int firstIndex, int count, @Nullable VertexFormat.IndexType indexType, int instanceCount
    ) {
        if (this.setupRenderPass(pass, Collections.emptyList())) {
            if (RenderPassImpl.IS_DEVELOPMENT) {
                if (indexType != null) {
                    if (pass.indexBuffer == null) {
                        throw new IllegalStateException("Missing index buffer");
                    }

                    if (pass.indexBuffer.isClosed()) {
                        throw new IllegalStateException("Index buffer has been closed!");
                    }

                    if ((pass.indexBuffer.usage() & GpuBuffer.USAGE_INDEX) == 0) {
                        throw new IllegalStateException("Index buffer must have GpuBuffer.USAGE_INDEX!");
                    }
                }

                CompiledShaderPipeline compiledShaderPipeline = pass.pipeline;
                if (pass.vertexBuffers[0] == null && compiledShaderPipeline != null && !compiledShaderPipeline.info().getVertexFormat().getElements().isEmpty()
                    )
                 {
                    throw new IllegalStateException("Vertex format contains elements but vertex buffer at slot 0 is null");
                }

                if (pass.vertexBuffers[0] != null && pass.vertexBuffers[0].isClosed()) {
                    throw new IllegalStateException("Vertex buffer at slot 0 has been closed!");
                }

                if (pass.vertexBuffers[0] != null && (pass.vertexBuffers[0].usage() & GpuBuffer.USAGE_VERTEX) == 0) {
                    throw new IllegalStateException("Vertex buffer must have GpuBuffer.USAGE_VERTEX!");
                }
            }

            this.drawObjectWithRenderPass(pass, baseVertex, firstIndex, count, indexType, pass.pipeline, instanceCount);
        }
    }

    private void drawObjectWithRenderPass(
        RenderPassImpl pass,
        int baseVertex,
        int firstIndex,
        int count,
        @Nullable VertexFormat.IndexType indexType,
        CompiledShaderPipeline pipeline,
        int instanceCount
    ) {
        this.backend.getVertexBufferManager().setupBuffer(pipeline.info().getVertexFormat(), (GlGpuBuffer)pass.vertexBuffers[0]);
        if (indexType != null) {
            GlStateManager._glBindBuffer(GlConst.GL_ELEMENT_ARRAY_BUFFER, ((GlGpuBuffer)pass.indexBuffer).id);
            if (instanceCount > 1) {
                if (baseVertex > 0) {
                    GL32.glDrawElementsInstancedBaseVertex(
                        GlConst.toGl(pipeline.info().getVertexFormatMode()),
                        count,
                        GlConst.toGl(indexType),
                        (long)firstIndex * indexType.size,
                        instanceCount,
                        baseVertex
                    );
                } else {
                    GL31.glDrawElementsInstanced(
                        GlConst.toGl(pipeline.info().getVertexFormatMode()), count, GlConst.toGl(indexType), (long)firstIndex * indexType.size, instanceCount
                    );
                }
            } else if (baseVertex > 0) {
                GL32.glDrawElementsBaseVertex(
                    GlConst.toGl(pipeline.info().getVertexFormatMode()), count, GlConst.toGl(indexType), (long)firstIndex * indexType.size, baseVertex
                );
            } else {
                GlStateManager._drawElements(
                    GlConst.toGl(pipeline.info().getVertexFormatMode()), count, GlConst.toGl(indexType), (long)firstIndex * indexType.size
                );
            }
        } else if (instanceCount > 1) {
            GL31.glDrawArraysInstanced(GlConst.toGl(pipeline.info().getVertexFormatMode()), baseVertex, count, instanceCount);
        } else {
            GlStateManager._drawArrays(GlConst.toGl(pipeline.info().getVertexFormatMode()), baseVertex, count);
        }
    }

    private boolean setupRenderPass(RenderPassImpl pass, Collection<String> validationSkippedUniforms) {
        if (RenderPassImpl.IS_DEVELOPMENT) {
            if (pass.pipeline == null) {
                throw new IllegalStateException("Can't draw without a render pipeline");
            }

            if (pass.pipeline.program() == ShaderProgram.INVALID) {
                throw new IllegalStateException("Pipeline contains invalid shader program");
            }

            for (RenderPipeline.UniformDescription uniformDescription : pass.pipeline.info().getUniforms()) {
                GpuBufferSlice gpuBufferSlice = pass.simpleUniforms.get(uniformDescription.name());
                if (!validationSkippedUniforms.contains(uniformDescription.name())) {
                    if (gpuBufferSlice == null) {
                        throw new IllegalStateException("Missing uniform " + uniformDescription.name() + " (should be " + uniformDescription.type() + ")");
                    }

                    if (uniformDescription.type() == UniformType.UNIFORM_BUFFER) {
                        if (gpuBufferSlice.buffer().isClosed()) {
                            throw new IllegalStateException("Uniform buffer " + uniformDescription.name() + " is already closed");
                        }

                        if ((gpuBufferSlice.buffer().usage() & GpuBuffer.USAGE_UNIFORM) == 0) {
                            throw new IllegalStateException("Uniform buffer " + uniformDescription.name() + " must have GpuBuffer.USAGE_UNIFORM");
                        }
                    }

                    if (uniformDescription.type() == UniformType.TEXEL_BUFFER) {
                        if (gpuBufferSlice.offset() != 0 || gpuBufferSlice.length() != gpuBufferSlice.buffer().size()) {
                            throw new IllegalStateException("Uniform texel buffers do not support a slice of a buffer, must be entire buffer");
                        }

                        if (uniformDescription.textureFormat() == null) {
                            throw new IllegalStateException("Invalid uniform texel buffer " + uniformDescription.name() + " (missing a texture format)");
                        }
                    }
                }
            }

            for (Entry<String, GlUniform> entry : pass.pipeline.program().getUniforms().entrySet()) {
                if (entry.getValue() instanceof GlUniform.Sampler) {
                    String string = entry.getKey();
                    RenderPassImpl.SamplerUniform samplerUniform = pass.samplerUniforms.get(string);
                    if (samplerUniform == null) {
                        throw new IllegalStateException("Missing sampler " + string);
                    }

                    GlTextureView glTextureView = samplerUniform.view();
                    if (glTextureView.isClosed()) {
                        throw new IllegalStateException("Texture view " + string + " (" + glTextureView.texture().getLabel() + ") has been closed!");
                    }

                    if ((glTextureView.texture().usage() & 4) == 0) {
                        throw new IllegalStateException(
                            "Texture view " + string + " (" + glTextureView.texture().getLabel() + ") must have USAGE_TEXTURE_BINDING!"
                        );
                    }

                    if (samplerUniform.sampler().isClosed()) {
                        throw new IllegalStateException("Sampler for " + string + " (" + glTextureView.texture().getLabel() + ") has been closed!");
                    }
                }
            }

            if (pass.pipeline.info().wantsDepthTexture() && !pass.hasDepth()) {
                LOGGER.warn("Render pipeline {} wants a depth texture but none was provided - this is probably a bug", pass.pipeline.info().getLocation());
            }
        } else if (pass.pipeline == null || pass.pipeline.program() == ShaderProgram.INVALID) {
            return false;
        }

        RenderPipeline renderPipeline = pass.pipeline.info();
        ShaderProgram shaderProgram = pass.pipeline.program();
        this.setPipelineAndApplyState(renderPipeline);
        boolean bl = this.currentProgram != shaderProgram;
        if (bl) {
            GlStateManager._glUseProgram(shaderProgram.getGlRef());
            this.currentProgram = shaderProgram;
        }

        for (Entry<String, GlUniform> entry2 : shaderProgram.getUniforms().entrySet()) {
            String string2 = entry2.getKey();
            boolean bl2 = pass.setSimpleUniforms.contains(string2);
            switch ((GlUniform)entry2.getValue()) {
                case GlUniform.UniformBuffer(int i):
                    if (bl2) {
                        GpuBufferSlice gpuBufferSlice2 = pass.simpleUniforms.get(string2);
                        GL32.glBindBufferRange(
                            GlConst.GL_UNIFORM_BUFFER, i, ((GlGpuBuffer)gpuBufferSlice2.buffer()).id, gpuBufferSlice2.offset(), gpuBufferSlice2.length()
                        );
                    }
                    break;
                case GlUniform.TexelBuffer(int j, int k, TextureFormat textureFormat, int l):
                    if (bl || bl2) {
                        GlStateManager._glUniform1i(j, k);
                    }

                    GlStateManager._activeTexture(33984 + k);
                    GL11C.glBindTexture(35882, l);
                    if (bl2) {
                        GpuBufferSlice gpuBufferSlice3 = pass.simpleUniforms.get(string2);
                        GL31.glTexBuffer(35882, GlConst.toGlInternalId(textureFormat), ((GlGpuBuffer)gpuBufferSlice3.buffer()).id);
                    }
                    break;
                case GlUniform.Sampler(int m, int n):
                    RenderPassImpl.SamplerUniform samplerUniform2 = pass.samplerUniforms.get(string2);
                    if (samplerUniform2 == null) {
                        break;
                    }

                    GlTextureView glTextureView2 = samplerUniform2.view();
                    if (bl || bl2) {
                        GlStateManager._glUniform1i(m, n);
                    }

                    GlStateManager._activeTexture(33984 + n);
                    GlTexture glTexture = glTextureView2.texture();
                    int o;
                    if ((glTexture.usage() & 16) != 0) {
                        o = 34067;
                        GL11.glBindTexture(34067, glTexture.glId);
                    } else {
                        o = GlConst.GL_TEXTURE_2D;
                        GlStateManager._bindTexture(glTexture.glId);
                    }

                    GL33C.glBindSampler(n, samplerUniform2.sampler().getSamplerId());
                    GlStateManager._texParameter(o, 33084, glTextureView2.baseMipLevel());
                    GlStateManager._texParameter(o, GL12.GL_TEXTURE_MAX_LEVEL, glTextureView2.baseMipLevel() + glTextureView2.mipLevels() - 1);
                    break;
                default:
                    throw new MatchException(null, null);
            }
        }

        pass.setSimpleUniforms.clear();
        if (pass.isScissorEnabled()) {
            GlStateManager._enableScissorTest();
            GlStateManager._scissorBox(pass.getScissorX(), pass.getScissorY(), pass.getScissorWidth(), pass.getScissorHeight());
        } else {
            GlStateManager._disableScissorTest();
        }

        return true;
    }

    private void setPipelineAndApplyState(RenderPipeline pipeline) {
        if (this.currentPipeline != pipeline) {
            this.currentPipeline = pipeline;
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

            GlStateManager._polygonMode(GlConst.GL_FRONT_AND_BACK, GlConst.toGl(pipeline.getPolygonMode()));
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
                    GlStateManager._logicOp(GL11.GL_OR_REVERSE);
            }
        }
    }

    public void closePass() {
        this.renderPassOpen = false;
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
        this.backend.getDebugLabelManager().popDebugGroup();
    }

    protected GlBackend getBackend() {
        return this.backend;
    }

    @Override
    public GpuQuery timerQueryBegin() {
        RenderSystem.assertOnRenderThread();
        if (this.timerQuery != null) {
            throw new IllegalStateException("A GL_TIME_ELAPSED query is already active");
        }

        int i = GL32C.glGenQueries();
        GL32C.glBeginQuery(GL33.GL_TIME_ELAPSED, i);
        this.timerQuery = new GlTimerQuery(i);
        return this.timerQuery;
    }

    @Override
    public void timerQueryEnd(GpuQuery gpuQuery) {
        RenderSystem.assertOnRenderThread();
        if (gpuQuery != this.timerQuery) {
            throw new IllegalStateException("Mismatched or duplicate GpuQuery when ending timerQuery");
        }

        GL32C.glEndQuery(GL33.GL_TIME_ELAPSED);
        this.timerQuery = null;
    }
}

