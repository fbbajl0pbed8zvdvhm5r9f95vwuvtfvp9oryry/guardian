package net.minecraft.client.gl;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DepthTestState;
import net.minecraft.client.render.RenderPass;
import net.minecraft.client.render.RenderResourceManager;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.TextureType;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.ColorHelper;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GlResourceManager implements RenderResourceManager {
    private static final Logger LOG = LogUtils.getLogger();
    private final GlBackend backend;
    private final int temporaryFb1;
    private final int temporaryFb2;
    @Nullable
    private ShaderPipeline currentPipeline;
    private boolean renderPassOpen;
    @Nullable
    private ShaderProgram currentProgram;

    protected GlResourceManager(GlBackend backend) {
        this.backend = backend;
        this.temporaryFb1 = backend.getFramebufferManager().makeFramebuffer();
        this.temporaryFb2 = backend.getFramebufferManager().makeFramebuffer();
    }

    @Override
    public RenderPass newRenderPassNoDepth(DrawableTexture color, OptionalInt clearColor) {
        return this.newRenderPass(color, clearColor, null, OptionalDouble.empty());
    }

    @Override
    public RenderPass newRenderPass(
        DrawableTexture colorAttachment, OptionalInt clearColor, @Nullable DrawableTexture depthAttachment, OptionalDouble clearDepth
    ) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (clearDepth.isPresent() && depthAttachment == null) {
            LOG.warn("Depth clear value was provided but no depth texture is being used");
        }

        this.renderPassOpen = true;
        int i = ((GlTexture)colorAttachment).getOrCreateFramebuffer(this.backend.getFramebufferManager(), depthAttachment);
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
            GlStateManager._depthMask(true);
            GlStateManager._colorMask(true, true, true, true);
            GlStateManager._clear(j);
        }

        GlStateManager._viewport(0, 0, colorAttachment.getMippedWidth(0), colorAttachment.getMippedHeight(0));
        return new RenderPassImpl(this, depthAttachment != null);
    }

    @Override
    public void clearTexture(DrawableTexture texture, int clearColor) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (texture.getType() == TextureType.DEPTH32) {
            throw new IllegalStateException("Trying to clear a depth texture as a color texture!");
        }

        this.backend.getFramebufferManager().setupFramebuffer(this.temporaryFb2, ((GlTexture)texture).glId, 0, 0, true);
        GL11.glClearColor(
            ColorHelper.getRedFloat(clearColor),
            ColorHelper.getGreenFloat(clearColor),
            ColorHelper.getBlueFloat(clearColor),
            ColorHelper.getAlphaFloat(clearColor)
        );
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16384);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void clearFramebuffer(DrawableTexture colorAttachment, int clearColor, DrawableTexture depthAttachment, double clearDepth) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (colorAttachment.getType() == TextureType.DEPTH32) {
            throw new IllegalStateException("Trying to clear a depth texture as a color texture!");
        }

        if (depthAttachment.getType() != TextureType.DEPTH32) {
            throw new IllegalStateException("Trying to clear a color texture as a depth texture!");
        }

        int i = ((GlTexture)colorAttachment).getOrCreateFramebuffer(this.backend.getFramebufferManager(), depthAttachment);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, i);
        GL11.glClearDepth(clearDepth);
        GL11.glClearColor(
            ColorHelper.getRedFloat(clearColor),
            ColorHelper.getGreenFloat(clearColor),
            ColorHelper.getBlueFloat(clearColor),
            ColorHelper.getAlphaFloat(clearColor)
        );
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void method_68358(DrawableTexture drawableTexture, double d) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (drawableTexture.getType() != TextureType.DEPTH32) {
            throw new IllegalStateException("Trying to clear a color texture as a depth texture!");
        }

        this.backend.getFramebufferManager().setupFramebuffer(this.temporaryFb2, 0, ((GlTexture)drawableTexture).glId, 0, true);
        GL11.glDrawBuffer(0);
        GL11.glClearDepth(d);
        GlStateManager._depthMask(true);
        GlStateManager._clear(256);
        GL11.glDrawBuffer(36064);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void copyDataInto(GpuBuffer target, ByteBuffer source, int offset) {
        GlGpuBuffer glGpuBuffer = (GlGpuBuffer)target;
        if (glGpuBuffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (!glGpuBuffer.getUsage().isWritable()) {
            throw new IllegalStateException("Buffer is not writable");
        }

        int i = source.remaining();
        if (i + offset > glGpuBuffer.size) {
            throw new IllegalArgumentException(
                "Cannot write more data than this buffer can hold (attempting to write "
                    + i
                    + " bytes at offset "
                    + offset
                    + " to "
                    + glGpuBuffer.size
                    + " size buffer)"
            );
        }

        GlStateManager._glBindBuffer(GlConst.toGl(glGpuBuffer.getTarget()), glGpuBuffer.id);
        if (glGpuBuffer.hasData) {
            GlStateManager._glBufferSubData(GlConst.toGl(glGpuBuffer.getTarget()), offset, source);
        } else if (offset == 0 && i == glGpuBuffer.size) {
            GlStateManager._glBufferData(GlConst.toGl(glGpuBuffer.getTarget()), source, GlConst.toGl(glGpuBuffer.getUsage()));
            GlGpuBuffer.POOL.malloc(glGpuBuffer.id, glGpuBuffer.size);
            glGpuBuffer.hasData = true;
            this.backend.getDebugLabelManager().labelGlGpuBuffer(glGpuBuffer);
        } else {
            GlStateManager._glBufferData(GlConst.toGl(glGpuBuffer.getTarget()), glGpuBuffer.size, GlConst.toGl(glGpuBuffer.getUsage()));
            GlStateManager._glBufferSubData(GlConst.toGl(glGpuBuffer.getTarget()), offset, source);
            GlGpuBuffer.POOL.malloc(glGpuBuffer.id, glGpuBuffer.size);
            glGpuBuffer.hasData = true;
            this.backend.getDebugLabelManager().labelGlGpuBuffer(glGpuBuffer);
        }
    }

    @Override
    public void clearAndResizeBuffer(GpuBuffer target, int size) {
        GlGpuBuffer glGpuBuffer = (GlGpuBuffer)target;
        if (glGpuBuffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (glGpuBuffer.hasData) {
            GlGpuBuffer.POOL.free(glGpuBuffer.id);
        }

        glGpuBuffer.size = size;
        if (glGpuBuffer.getUsage().isWritable()) {
            glGpuBuffer.hasData = false;
        } else {
            GlStateManager._glBindBuffer(GlConst.toGl(glGpuBuffer.getTarget()), glGpuBuffer.id);
            GlStateManager._glBufferData(GlConst.toGl(glGpuBuffer.getTarget()), size, GlConst.toGl(glGpuBuffer.getUsage()));
            GlGpuBuffer.POOL.malloc(glGpuBuffer.id, size);
            glGpuBuffer.hasData = true;
            this.backend.getDebugLabelManager().labelGlGpuBuffer(glGpuBuffer);
        }
    }

    @Override
    public GpuBuffer.ReadResult readBufferFully(GpuBuffer source) {
        return this.readBuffer(source, 0, source.getSize());
    }

    @Override
    public GpuBuffer.ReadResult readBuffer(GpuBuffer source, int offset, int count) {
        GlGpuBuffer glGpuBuffer = (GlGpuBuffer)source;
        if (glGpuBuffer.closed) {
            throw new IllegalStateException("Buffer already closed");
        } else if (!glGpuBuffer.getUsage().isReadable()) {
            throw new IllegalStateException("Buffer is not readable");
        } else if (offset + count > glGpuBuffer.size) {
            throw new IllegalArgumentException(
                "Cannot read more data than this buffer can hold (attempting to read "
                    + count
                    + " bytes at offset "
                    + offset
                    + " from "
                    + glGpuBuffer.size
                    + " size buffer)"
            );
        } else {
            GlStateManager.clearGlErrors();
            GlStateManager._glBindBuffer(GlConst.toGl(glGpuBuffer.getTarget()), glGpuBuffer.id);
            ByteBuffer byteBuffer = GlStateManager._glMapBufferRange(GlConst.toGl(glGpuBuffer.getTarget()), offset, count, 1);
            if (byteBuffer == null) {
                throw new IllegalStateException("Can't read buffer, opengl error " + GlStateManager._getError());
            } else {
                return new GlGpuBuffer.ReadResultImpl(GlConst.toGl(glGpuBuffer.getTarget()), byteBuffer);
            }
        }
    }

    @Override
    public void copyImageFull(DrawableTexture target, NativeImage source) {
        int i = target.getMippedWidth(0);
        int j = target.getMippedHeight(0);
        if (source.getWidth() == i && source.getHeight() == j) {
            this.copyImageRegion(target, source, 0, 0, 0, i, j, 0, 0);
        } else {
            throw new IllegalArgumentException(
                "Cannot replace texture of size " + i + "x" + j + " with image of size " + source.getWidth() + "x" + source.getHeight()
            );
        }
    }

    @Override
    public void copyImageRegion(DrawableTexture target, NativeImage source, int mipLevel, int intoX, int intoY, int width, int height, int x, int y) {
        if (mipLevel >= 0 && mipLevel < target.getMipLevels()) {
            if (x + width > source.getWidth() || y + height > source.getHeight()) {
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
                        + x
                        + "x"
                        + y
                );
            }

            if (intoX + width <= target.getMippedWidth(mipLevel) && intoY + height <= target.getMippedHeight(mipLevel)) {
                GlStateManager._bindTexture(((GlTexture)target).glId);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, source.getWidth());
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, x);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, y);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, source.getFormat().getChannelCount());
                GlStateManager._texSubImage2D(
                    GlConst.GL_TEXTURE_2D, mipLevel, intoX, intoY, width, height, GlConst.toGl(source.getFormat()), GlConst.GL_UNSIGNED_BYTE, source.imageId()
                );
            } else {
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
                        + intoX
                        + "x"
                        + intoY
                        + " (at mip level "
                        + mipLevel
                        + ")"
                );
            }
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + target.getMipLevels());
        }
    }

    @Override
    public void setImageRegionData(
        DrawableTexture target, IntBuffer source, NativeImage.Format format, int mipLevel, int intoX, int intoY, int width, int height
    ) {
        if (mipLevel >= 0 && mipLevel < target.getMipLevels()) {
            if (width * height > source.remaining()) {
                throw new IllegalArgumentException(
                    "Copy would overrun the source buffer (remaining length of " + source.remaining() + ", but copy is " + width + "x" + height + ")"
                );
            }

            if (intoX + width <= target.getMippedWidth(mipLevel) && intoY + height <= target.getMippedHeight(mipLevel)) {
                GlStateManager._bindTexture(((GlTexture)target).glId);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ROW_LENGTH, width);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_PIXELS, 0);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_SKIP_ROWS, 0);
                GlStateManager._pixelStore(GlConst.GL_UNPACK_ALIGNMENT, format.getChannelCount());
                GlStateManager._texSubImage2D(3553, mipLevel, intoX, intoY, width, height, GlConst.toGl(format), 5121, source);
            } else {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + target.getMippedWidth(mipLevel)
                        + "x"
                        + target.getMippedHeight(mipLevel)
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
        } else {
            throw new IllegalArgumentException("Invalid mipLevel, must be >= 0 and < " + target.getMipLevels());
        }
    }

    @Override
    public void setImageBufferFull(DrawableTexture target, GpuBuffer source, int offset, Runnable dataUploadedCallback, int mipLevel) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        this.setImageRegionBuffer(
            target, source, offset, dataUploadedCallback, mipLevel, 0, 0, target.getMippedWidth(mipLevel), target.getMippedHeight(mipLevel)
        );
    }

    @Override
    public void setImageRegionBuffer(
        DrawableTexture target, GpuBuffer source, int offset, Runnable dataUploadedCallback, int mipLevel, int intoX, int intoY, int width, int height
    ) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < target.getMipLevels()) {
            if (target.getMippedWidth(mipLevel) * target.getMippedHeight(mipLevel) * target.getType().getPixelSize() + offset > source.getSize()) {
                throw new IllegalArgumentException(
                    "Buffer of size "
                        + source.getSize()
                        + " is not large enough to hold "
                        + width
                        + "x"
                        + height
                        + " pixels ("
                        + target.getType().getPixelSize()
                        + " bytes each) starting from offset "
                        + offset
                );
            }

            if (source.getTarget() != GlBufferTarget.PIXEL_PACK) {
                throw new IllegalArgumentException("Buffer of type " + source.getTarget() + " cannot be used to retrieve a texture");
            }

            if (intoX + width <= target.getMippedWidth(mipLevel) && intoY + height <= target.getMippedHeight(mipLevel)) {
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.temporaryFb1);
                GlStateManager._glBindBuffer(GlConst.toGl(source.getTarget()), ((GlGpuBuffer)source).id);
                GlStateManager._glFramebufferTexture2D(
                    GlConst.GL_READ_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, ((GlTexture)target).getGlId(), mipLevel
                );
                GlStateManager._pixelStore(3330, width);
                GlStateManager._readPixels(intoX, intoY, width, height, GlConst.toGlExternalId(target.getType()), GlConst.toGlType(target.getType()), offset);
                RenderSystem.queueFencedTask(dataUploadedCallback);
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
                GlStateManager._glBindBuffer(GlConst.toGl(source.getTarget()), 0);
                int i = GlStateManager._getError();
                if (i != 0) {
                    throw new IllegalStateException("Couldn't perform copyTobuffer for texture " + target.getName() + ": GL error " + i);
                }
            } else {
                throw new IllegalArgumentException(
                    "Copy source texture ("
                        + target.getMippedWidth(mipLevel)
                        + "x"
                        + target.getMippedHeight(mipLevel)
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
        } else {
            throw new IllegalArgumentException("Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + target.getMipLevels());
        }
    }

    @Override
    public void copyImageRegion(
        DrawableTexture target, DrawableTexture source, int mipLevel, int intoX, int intoY, int sourceX, int sourceY, int width, int height
    ) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        if (mipLevel >= 0 && mipLevel < target.getMipLevels() && mipLevel < source.getMipLevels()) {
            if (intoX + width > source.getMippedWidth(mipLevel) || intoY + height > source.getMippedHeight(mipLevel)) {
                throw new IllegalArgumentException(
                    "Dest texture ("
                        + source.getMippedWidth(mipLevel)
                        + "x"
                        + source.getMippedHeight(mipLevel)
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

            if (sourceX + width <= target.getMippedWidth(mipLevel) && sourceY + height <= target.getMippedHeight(mipLevel)) {
                GlStateManager._disableScissorTest();
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.temporaryFb1);
                GlStateManager._glBindFramebuffer(GlConst.GL_DRAW_FRAMEBUFFER, this.temporaryFb2);
                boolean bl = target.getType() == TextureType.DEPTH32;
                GlStateManager._glFramebufferTexture2D(
                    GlConst.GL_READ_FRAMEBUFFER,
                    bl ? GlConst.GL_DEPTH_ATTACHMENT : GlConst.GL_COLOR_ATTACHMENT0,
                    GlConst.GL_TEXTURE_2D,
                    ((GlTexture)target).getGlId(),
                    mipLevel
                );
                GlStateManager._glFramebufferTexture2D(
                    GlConst.GL_DRAW_FRAMEBUFFER,
                    bl ? GlConst.GL_DEPTH_ATTACHMENT : GlConst.GL_COLOR_ATTACHMENT0,
                    GlConst.GL_TEXTURE_2D,
                    ((GlTexture)source).getGlId(),
                    mipLevel
                );
                GlStateManager._glBlitFrameBuffer(sourceX, sourceY, width, height, intoX, intoY, width, height, bl ? 256 : 16384, GlConst.GL_NEAREST);
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
                GlStateManager._glBindFramebuffer(GlConst.GL_DRAW_FRAMEBUFFER, 0);
                int i = GlStateManager._getError();
                if (i != 0) {
                    throw new IllegalStateException(
                        "Couldn't perform copyToTexture for texture " + target.getName() + " to " + source.getName() + ": GL error " + i
                    );
                }
            } else {
                throw new IllegalArgumentException(
                    "Source texture ("
                        + target.getMippedWidth(mipLevel)
                        + "x"
                        + target.getMippedHeight(mipLevel)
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
        } else {
            throw new IllegalArgumentException(
                "Invalid mipLevel " + mipLevel + ", must be >= 0 and < " + target.getMipLevels() + " and < " + source.getMipLevels()
            );
        }
    }

    @Override
    public void method_68357(DrawableTexture drawableTexture) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlStateManager._disableScissorTest();
        GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.temporaryFb2);
        GlStateManager._glFramebufferTexture2D(
            GlConst.GL_READ_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, ((GlTexture)drawableTexture).getGlId(), 0
        );
        GlStateManager._glBlitFrameBuffer(
            0,
            0,
            drawableTexture.getMippedWidth(0),
            drawableTexture.getMippedHeight(0),
            0,
            0,
            drawableTexture.getMippedWidth(0),
            drawableTexture.getMippedHeight(0),
            16384,
            GlConst.GL_NEAREST
        );
        GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
    }

    protected void drawObjectsWithRenderPass(RenderPassImpl pass, Collection<RenderPass.BakedObject> drawObjects) {
        if (this.setupRenderPass(pass)) {
            for (RenderPass.BakedObject bakedObject : drawObjects) {
                pass.setIndexBuffer(bakedObject.indexBuffer(), bakedObject.indexType());
                pass.setVertexBuffer(bakedObject.slot(), bakedObject.vertexBuffer());
                if (RenderPassImpl.isDevelopment) {
                    if (pass.indexBuffer == null) {
                        throw new IllegalStateException("Missing index buffer");
                    }

                    if (pass.vertexBuffers[0] == null) {
                        throw new IllegalStateException("Missing vertex buffer at slot 0");
                    }
                }

                Consumer<RenderPass.UniformUploader> consumer = bakedObject.uniformUploaderConsumer();
                if (consumer != null) {
                    consumer.accept((name, values) -> {
                        GlUniform glUniform = pass.pipeline.program().getUniform(name);
                        if (glUniform != null) {
                            glUniform.set(values);
                            glUniform.upload();
                        }
                    });
                }

                this.drawObjectWithRenderPass(pass, bakedObject.firstIndex(), bakedObject.indexCount(), bakedObject.indexType(), pass.pipeline);
            }
        }
    }

    protected void drawBoundObjectWithRenderPass(RenderPassImpl pass, int offset, int count, @Nullable VertexFormat.IndexType type) {
        if (this.setupRenderPass(pass)) {
            if (RenderPassImpl.isDevelopment) {
                if (pass.indexBuffer == null && type != null) {
                    throw new IllegalStateException("Missing index buffer");
                }

                if (pass.vertexBuffers[0] == null) {
                    throw new IllegalStateException("Missing vertex buffer at slot 0");
                }
            }

            this.drawObjectWithRenderPass(pass, offset, count, type, pass.pipeline);
        }
    }

    private void drawObjectWithRenderPass(
        RenderPassImpl pass, int offset, int count, @Nullable VertexFormat.IndexType indexType, CompiledShaderPipeline pipeline
    ) {
        this.backend.getBufferManager().setupBuffer(pipeline.info().getFormat(), (GlGpuBuffer)pass.vertexBuffers[0]);
        if (indexType != null) {
            GlStateManager._glBindBuffer(GlConst.GL_ELEMENT_ARRAY_BUFFER, ((GlGpuBuffer)pass.indexBuffer).id);
            GlStateManager._drawElements(GlConst.toGl(pipeline.info().getDrawMode()), count, GlConst.toGl(indexType), (long)offset * indexType.size);
        } else {
            GlStateManager._drawArrays(GlConst.toGl(pipeline.info().getDrawMode()), offset, count);
        }
    }

    private boolean setupRenderPass(RenderPassImpl pass) {
        if (RenderPassImpl.isDevelopment) {
            if (pass.pipeline == null) {
                throw new IllegalStateException("Can't draw without a render pipeline");
            }

            if (pass.pipeline.program() == ShaderProgram.INVALID) {
                throw new IllegalStateException("Pipeline contains invalid shader program");
            }

            for (ShaderPipeline.Uniform uniform : pass.pipeline.info().getGlUniforms()) {
                Object object = pass.simpleUniforms.get(uniform.name());
                if (object == null && !ShaderProgram.PREDEFINED_UNIFORMS.contains(uniform.name())) {
                    throw new IllegalStateException("Missing uniform " + uniform.name() + " (should be " + uniform.type() + ")");
                }
            }

            for (String string : pass.pipeline.program().method_68670()) {
                if (!pass.samplerUniforms.containsKey(string)) {
                    throw new IllegalStateException("Missing sampler " + string);
                }
            }

            if (pass.pipeline.info().needsDepthBuffer() && !pass.hasDepth()) {
                LOG.warn("Render pipeline {} wants a depth texture but none was provided - this is probably a bug", pass.pipeline.info().getId());
            }
        } else if (pass.pipeline == null || pass.pipeline.program() == ShaderProgram.INVALID) {
            return false;
        }

        ShaderPipeline shaderPipeline = pass.pipeline.info();
        ShaderProgram shaderProgram = pass.pipeline.program();

        for (ShaderPipeline.Uniform uniform2 : shaderPipeline.getGlUniforms()) {
            if (pass.setSimpleUniforms.contains(uniform2.name())) {
                Object object2 = pass.simpleUniforms.get(uniform2.name());
                if (object2 instanceof int[]) {
                    shaderProgram.getUniformOrDefault(uniform2.name()).set((int[])object2);
                } else if (object2 instanceof float[]) {
                    shaderProgram.getUniformOrDefault(uniform2.name()).set((float[])object2);
                } else if (object2 != null) {
                    throw new IllegalStateException("Unknown uniform type - expected " + uniform2.type() + ", found " + object2);
                }
            }
        }

        pass.setSimpleUniforms.clear();
        this.setPipelineAndApplyState(shaderPipeline);
        boolean bl = this.currentProgram != shaderProgram;
        if (bl) {
            GlStateManager._glUseProgram(shaderProgram.getGlRef());
            this.currentProgram = shaderProgram;
        }

        IntList intList = shaderProgram.samplerLocations();

        for (int i = 0; i < shaderProgram.method_68670().size(); i++) {
            String string2 = shaderProgram.method_68670().get(i);
            GlTexture glTexture = (GlTexture)pass.samplerUniforms.get(string2);
            if (glTexture != null) {
                if (bl || pass.setSamplers.contains(string2)) {
                    int j = intList.getInt(i);
                    GlUniform.setUniform(j, i);
                    RenderSystem.activeTexture(GlConst.GL_TEXTURE0 + i);
                }

                GlStateManager._bindTexture(glTexture.getGlId());
                glTexture.checkDirty();
            }
        }

        Window window = MinecraftClient.getInstance() == null ? null : MinecraftClient.getInstance().getWindow();
        shaderProgram.initializeUniforms(
            shaderPipeline.getDrawMode(),
            RenderSystem.getModelViewMatrix(),
            RenderSystem.getProjectionMatrix(),
            window == null ? 0.0F : window.getFramebufferWidth(),
            window == null ? 0.0F : window.getFramebufferHeight()
        );

        for (GlUniform glUniform : shaderProgram.uniforms()) {
            glUniform.upload();
        }

        if (pass.scissorBox.isActive()) {
            GlStateManager._enableScissorTest();
            GlStateManager._scissorBox(pass.scissorBox.getX(), pass.scissorBox.getY(), pass.scissorBox.getWidth(), pass.scissorBox.getHeight());
        } else {
            GlStateManager._disableScissorTest();
        }

        return true;
    }

    private void setPipelineAndApplyState(ShaderPipeline pipeline) {
        if (this.currentPipeline != pipeline) {
            this.currentPipeline = pipeline;
            if (pipeline.depthTestState() != DepthTestState.NO_DEPTH_TEST) {
                GlStateManager._enableDepthTest();
                GlStateManager._depthFunc(GlConst.toGl(pipeline.depthTestState()));
            } else {
                GlStateManager._disableDepthTest();
            }

            if (pipeline.hasCulling()) {
                GlStateManager._enableCull();
            } else {
                GlStateManager._disableCull();
            }

            if (pipeline.getBlender().isPresent()) {
                GlStateManager._enableBlend();
                BlendPrograms blendPrograms = pipeline.getBlender().get();
                GlStateManager._blendFuncSeparate(
                    GlConst.toGl(blendPrograms.sourceColor()),
                    GlConst.toGl(blendPrograms.destColor()),
                    GlConst.toGl(blendPrograms.sourceAlpha()),
                    GlConst.toGl(blendPrograms.destAlpha())
                );
            } else {
                GlStateManager._disableBlend();
            }

            GlStateManager._polygonMode(1032, GlConst.toGl(pipeline.polygonMode()));
            GlStateManager._depthMask(pipeline.hasDepth());
            GlStateManager._colorMask(pipeline.hasColor(), pipeline.hasColor(), pipeline.hasColor(), pipeline.hasAlpha());
            if (pipeline.polygonOffsetUnits() == 0.0F && pipeline.polygonOffsetFactor() == 0.0F) {
                GlStateManager._disablePolygonOffset();
            } else {
                GlStateManager._polygonOffset(pipeline.polygonOffsetFactor(), pipeline.polygonOffsetUnits());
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

    public void closePass() {
        this.renderPassOpen = false;
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    protected GlBackend getBackend() {
        return this.backend;
    }
}

