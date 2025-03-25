package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.IntList;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Collection;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ARGB;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GlCommandEncoder implements CommandEncoder {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final GlDevice device;
    private final int readFbo;
    private final int drawFbo;
    @Nullable
    private RenderPipeline lastPipeline;
    private boolean inRenderPass;
    @Nullable
    private GlProgram lastProgram;

    protected GlCommandEncoder(GlDevice device) {
        this.device = device;
        this.readFbo = device.directStateAccess().createFrameBufferObject();
        this.drawFbo = device.directStateAccess().createFrameBufferObject();
    }

    @Override
    public RenderPass createRenderPass(GpuTexture texture, OptionalInt color) {
        return this.createRenderPass(texture, color, null, OptionalDouble.empty());
    }

    @Override
    public RenderPass createRenderPass(GpuTexture colorTexture, OptionalInt color, @Nullable GpuTexture depthTexture, OptionalDouble clearDepth) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (clearDepth.isPresent() && depthTexture == null) {
            LOGGER.warn("Depth clear value was provided but no depth texture is being used");
        }

        if (colorTexture.isClosed()) {
            throw new IllegalStateException("Color texture is closed");
        }

        if (depthTexture != null && depthTexture.isClosed()) {
            throw new IllegalStateException("Depth texture is closed");
        }

        this.inRenderPass = true;
        int i = ((GlTexture)colorTexture).getFbo(this.device.directStateAccess(), depthTexture);
        GlStateManager._glBindFramebuffer(36160, i);
        int j = 0;
        if (color.isPresent()) {
            int k = color.getAsInt();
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

        if (!texture.getFormat().hasColorAspect()) {
            throw new IllegalStateException("Trying to clear a non-color texture as color");
        }

        if (texture.isClosed()) {
            throw new IllegalStateException("Color texture is closed");
        }

        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)texture).id, 0, 0, 36160);
        GL11.glClearColor(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color));
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16384);
        GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearColorAndDepthTextures(GpuTexture colorTexture, int color, GpuTexture depthTexture, double clearDepth) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (!colorTexture.getFormat().hasColorAspect()) {
            throw new IllegalStateException("Trying to clear a non-color texture as color");
        }

        if (!depthTexture.getFormat().hasDepthAspect()) {
            throw new IllegalStateException("Trying to clear a non-depth texture as depth");
        }

        if (colorTexture.isClosed()) {
            throw new IllegalStateException("Color texture is closed");
        }

        if (depthTexture.isClosed()) {
            throw new IllegalStateException("Depth texture is closed");
        }

        int i = ((GlTexture)colorTexture).getFbo(this.device.directStateAccess(), depthTexture);
        GlStateManager._glBindFramebuffer(36160, i);
        GlStateManager._disableScissorTest();
        GL11.glClearDepth(clearDepth);
        GL11.glClearColor(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearDepthTexture(GpuTexture depthTexture, double clearDepth) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (!depthTexture.getFormat().hasDepthAspect()) {
            throw new IllegalStateException("Trying to clear a non-depth texture as depth");
        }

        if (depthTexture.isClosed()) {
            throw new IllegalStateException("Depth texture is closed");
        }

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

    @Override
    public void writeToBuffer(GpuBuffer buffer, ByteBuffer source, int offset) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlBuffer glBuffer = (GlBuffer)buffer;
        if (glBuffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (!glBuffer.usage().isWritable()) {
            throw new IllegalStateException("Buffer is not writable");
        }

        int i = source.remaining();
        if (i + offset > glBuffer.size) {
            throw new IllegalArgumentException(
                "Cannot write more data than this buffer can hold (attempting to write "
                    + i
                    + " bytes at offset "
                    + offset
                    + " to "
                    + glBuffer.size
                    + " size buffer)"
            );
        }

        GlStateManager._glBindBuffer(GlConst.toGl(glBuffer.type()), glBuffer.handle);
        if (glBuffer.initialized) {
            GlStateManager._glBufferSubData(GlConst.toGl(glBuffer.type()), offset, source);
        } else if (offset == 0 && i == glBuffer.size) {
            GlStateManager._glBufferData(GlConst.toGl(glBuffer.type()), source, GlConst.toGl(glBuffer.usage()));
            GlBuffer.MEMORY_POOl.malloc(glBuffer.handle, glBuffer.size);
            glBuffer.initialized = true;
            this.device.debugLabels().applyLabel(glBuffer);
        } else {
            GlStateManager._glBufferData(GlConst.toGl(glBuffer.type()), glBuffer.size, GlConst.toGl(glBuffer.usage()));
            GlStateManager._glBufferSubData(GlConst.toGl(glBuffer.type()), offset, source);
            GlBuffer.MEMORY_POOl.malloc(glBuffer.handle, glBuffer.size);
            glBuffer.initialized = true;
            this.device.debugLabels().applyLabel(glBuffer);
        }
    }

    @Override
    public GpuBuffer.ReadView readBuffer(GpuBuffer buffer) {
        return this.readBuffer(buffer, 0, buffer.size());
    }

    @Override
    public GpuBuffer.ReadView readBuffer(GpuBuffer buffer, int offset, int length) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        } else {
            GlBuffer glBuffer = (GlBuffer)buffer;
            if (glBuffer.closed) {
                throw new IllegalStateException("Buffer already closed");
            } else if (!glBuffer.usage().isReadable()) {
                throw new IllegalStateException("Buffer is not readable");
            } else if (offset + length > glBuffer.size) {
                throw new IllegalArgumentException(
                    "Cannot read more data than this buffer can hold (attempting to read "
                        + length
                        + " bytes at offset "
                        + offset
                        + " from "
                        + glBuffer.size
                        + " size buffer)"
                );
            } else {
                GlStateManager.clearGlErrors();
                GlStateManager._glBindBuffer(GlConst.toGl(glBuffer.type()), glBuffer.handle);
                ByteBuffer byteBuffer = GlStateManager._glMapBufferRange(GlConst.toGl(glBuffer.type()), offset, length, 1);
                if (byteBuffer == null) {
                    throw new IllegalStateException("Can't read buffer, opengl error " + GlStateManager._getError());
                } else {
                    return new GlBuffer.ReadView(GlConst.toGl(glBuffer.type()), byteBuffer);
                }
            }
        }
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

        this.writeToTexture(texture, image, 0, 0, 0, i, j, 0, 0);
    }

    @Override
    public void writeToTexture(GpuTexture texture, NativeImage image, int mipLevel, int x, int y, int width, int height, int sourceX, int sourceY) {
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

            GlStateManager._bindTexture(((GlTexture)texture).id);
            GlStateManager._pixelStore(3314, image.getWidth());
            GlStateManager._pixelStore(3316, sourceX);
            GlStateManager._pixelStore(3315, sourceY);
            GlStateManager._pixelStore(3317, image.format().components());
            GlStateManager._texSubImage2D(3553, mipLevel, x, y, width, height, GlConst.toGl(image.format()), 5121, image.getPointer());
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + texture.getMipLevels());
        }
    }

    @Override
    public void writeToTexture(GpuTexture texture, IntBuffer buffer, NativeImage.Format format, int mipLevel, int x, int y, int width, int height) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < texture.getMipLevels()) {
            if (width * height > buffer.remaining()) {
                throw new IllegalArgumentException(
                    "Copy would overrun the source buffer (remaining length of " + buffer.remaining() + ", but copy is " + width + "x" + height + ")"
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

            GlStateManager._bindTexture(((GlTexture)texture).id);
            GlStateManager._pixelStore(3314, width);
            GlStateManager._pixelStore(3316, 0);
            GlStateManager._pixelStore(3315, 0);
            GlStateManager._pixelStore(3317, format.components());
            GlStateManager._texSubImage2D(3553, mipLevel, x, y, width, height, GlConst.toGl(format), 5121, buffer);
        } else {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + texture.getMipLevels());
        }
    }

    @Override
    public void copyTextureToBuffer(GpuTexture texture, GpuBuffer buffer, int offset, Runnable task, int mipLevel) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        this.copyTextureToBuffer(texture, buffer, offset, task, mipLevel, 0, 0, texture.getWidth(mipLevel), texture.getHeight(mipLevel));
    }

    @Override
    public void copyTextureToBuffer(GpuTexture texture, GpuBuffer buffer, int offset, Runnable task, int mipLevel, int x, int y, int width, int height) {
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

            if (buffer.type() != BufferType.PIXEL_PACK) {
                throw new IllegalArgumentException("Buffer of type " + buffer.type() + " cannot be used to retrieve a texture");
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

            GlStateManager.clearGlErrors();
            this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, ((GlTexture)texture).glId(), 0, mipLevel, 36008);
            GlStateManager._glBindBuffer(GlConst.toGl(buffer.type()), ((GlBuffer)buffer).handle);
            GlStateManager._pixelStore(3330, width);
            GlStateManager._readPixels(x, y, width, height, GlConst.toGlExternalId(texture.getFormat()), GlConst.toGlType(texture.getFormat()), offset);
            RenderSystem.queueFencedTask(task);
            GlStateManager._glFramebufferTexture2D(36008, 36064, 3553, 0, mipLevel);
            GlStateManager._glBindFramebuffer(36008, 0);
            GlStateManager._glBindBuffer(GlConst.toGl(buffer.type()), 0);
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
    public void presentTexture(GpuTexture texture) {
        if (this.inRenderPass) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (!texture.getFormat().hasColorAspect()) {
            throw new IllegalStateException("Cannot present a non-color texture!");
        }

        GlStateManager._disableScissorTest();
        GlStateManager._viewport(0, 0, texture.getWidth(0), texture.getHeight(0));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)texture).glId(), 0, 0, 0);
        this.device
            .directStateAccess()
            .blitFrameBuffers(this.drawFbo, 0, 0, 0, texture.getWidth(0), texture.getHeight(0), 0, 0, texture.getWidth(0), texture.getHeight(0), 16384, 9728);
    }

    protected void executeDrawMultiple(
        GlRenderPass renderPass, Collection<RenderPass.Draw> draws, @Nullable GpuBuffer buffer, @Nullable VertexFormat.IndexType indexType
    ) {
        if (this.trySetup(renderPass)) {
            if (indexType == null) {
                indexType = VertexFormat.IndexType.SHORT;
            }

            for (RenderPass.Draw draw : draws) {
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

                Consumer<RenderPass.UniformUploader> consumer = draw.uniformUploaderConsumer();
                if (consumer != null) {
                    consumer.accept((string, fs) -> {
                        Uniform uniform = renderPass.pipeline.program().getUniform(string);
                        if (uniform != null) {
                            uniform.set(fs);
                            uniform.upload();
                        }
                    });
                }

                this.drawFromBuffers(renderPass, draw.firstIndex(), draw.indexCount(), indexType2, renderPass.pipeline);
            }
        }
    }

    protected void executeDraw(GlRenderPass renderPass, int firstIndex, int indexCount, @Nullable VertexFormat.IndexType indexType) {
        if (this.trySetup(renderPass)) {
            if (GlRenderPass.VALIDATION) {
                if (indexType != null) {
                    if (renderPass.indexBuffer == null) {
                        throw new IllegalStateException("Missing index buffer");
                    }

                    if (renderPass.indexBuffer.isClosed()) {
                        throw new IllegalStateException("Index buffer has been closed!");
                    }
                }

                if (renderPass.vertexBuffers[0] == null) {
                    throw new IllegalStateException("Missing vertex buffer at slot 0");
                }

                if (renderPass.vertexBuffers[0].isClosed()) {
                    throw new IllegalStateException("Vertex buffer at slot 0 has been closed!");
                }
            }

            this.drawFromBuffers(renderPass, firstIndex, indexCount, indexType, renderPass.pipeline);
        }
    }

    private void drawFromBuffers(GlRenderPass renderPass, int firstIndex, int indexCount, @Nullable VertexFormat.IndexType indexType, GlRenderPipeline pipeline) {
        this.device.vertexArrayCache().bindVertexArray(pipeline.info().getVertexFormat(), (GlBuffer)renderPass.vertexBuffers[0]);
        if (indexType != null) {
            GlStateManager._glBindBuffer(34963, ((GlBuffer)renderPass.indexBuffer).handle);
            GlStateManager._drawElements(
                GlConst.toGl(pipeline.info().getVertexFormatMode()), indexCount, GlConst.toGl(indexType), (long)firstIndex * indexType.bytes
            );
        } else {
            GlStateManager._drawArrays(GlConst.toGl(pipeline.info().getVertexFormatMode()), firstIndex, indexCount);
        }
    }

    private boolean trySetup(GlRenderPass renderPass) {
        if (GlRenderPass.VALIDATION) {
            if (renderPass.pipeline == null) {
                throw new IllegalStateException("Can't draw without a render pipeline");
            }

            if (renderPass.pipeline.program() == GlProgram.INVALID_PROGRAM) {
                throw new IllegalStateException("Pipeline contains invalid shader program");
            }

            for (RenderPipeline.UniformDescription uniformDescription : renderPass.pipeline.info().getUniforms()) {
                Object object = renderPass.uniforms.get(uniformDescription.name());
                if (object == null && !GlProgram.BUILT_IN_UNIFORMS.contains(uniformDescription.name())) {
                    throw new IllegalStateException("Missing uniform " + uniformDescription.name() + " (should be " + uniformDescription.type() + ")");
                }
            }

            for (String string : renderPass.pipeline.program().getSamplers()) {
                if (!renderPass.samplers.containsKey(string)) {
                    throw new IllegalStateException("Missing sampler " + string);
                }

                if (renderPass.samplers.get(string).isClosed()) {
                    throw new IllegalStateException("Sampler " + string + " has been closed!");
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

        for (Uniform uniform : glProgram.getUniforms()) {
            if (renderPass.dirtyUniforms.contains(uniform.getName())) {
                Object object2 = renderPass.uniforms.get(uniform.getName());
                if (object2 instanceof int[]) {
                    glProgram.safeGetUniform(uniform.getName()).set((int[])object2);
                } else if (object2 instanceof float[]) {
                    glProgram.safeGetUniform(uniform.getName()).set((float[])object2);
                } else if (object2 != null) {
                    throw new IllegalStateException("Unknown uniform type - expected " + uniform.getType() + ", found " + object2);
                }
            }
        }

        renderPass.dirtyUniforms.clear();
        this.applyPipelineState(renderPipeline);
        boolean bl = this.lastProgram != glProgram;
        if (bl) {
            GlStateManager._glUseProgram(glProgram.getProgramId());
            this.lastProgram = glProgram;
        }

        IntList intList = glProgram.getSamplerLocations();

        for (int i = 0; i < glProgram.getSamplers().size(); i++) {
            String string2 = glProgram.getSamplers().get(i);
            GlTexture glTexture = (GlTexture)renderPass.samplers.get(string2);
            if (glTexture != null) {
                if (bl || renderPass.dirtySamplers.contains(string2)) {
                    int j = intList.getInt(i);
                    Uniform.uploadInteger(j, i);
                    GlStateManager._activeTexture(33984 + i);
                }

                GlStateManager._bindTexture(glTexture.glId());
                glTexture.flushModeChanges();
            }
        }

        Window window = Minecraft.getInstance() == null ? null : Minecraft.getInstance().getWindow();
        glProgram.setDefaultUniforms(
            renderPipeline.getVertexFormatMode(),
            RenderSystem.getModelViewMatrix(),
            RenderSystem.getProjectionMatrix(),
            window == null ? 0.0F : window.getWidth(),
            window == null ? 0.0F : window.getHeight()
        );

        for (Uniform uniform2 : glProgram.getUniforms()) {
            uniform2.upload();
        }

        if (renderPass.scissorState.isEnabled()) {
            GlStateManager._enableScissorTest();
            GlStateManager._scissorBox(
                renderPass.scissorState.getX(), renderPass.scissorState.getY(), renderPass.scissorState.getWidth(), renderPass.scissorState.getHeight()
            );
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
    }

    protected GlDevice getDevice() {
        return this.device;
    }
}

