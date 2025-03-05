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
import net.minecraft.client.render.RenderResourceManager;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.texture.DrawableTexture;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.Window;
import net.minecraft.util.math.ColorHelper;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GlResourceManager implements RenderResourceManager {
    private static final Logger LOGGER = LogUtils.getLogger();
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
        this.temporaryFb1 = backend.getFramebufferManager().createFramebuffer();
        this.temporaryFb2 = backend.getFramebufferManager().createFramebuffer();
    }

    @Override
    public RenderPass createRenderPassNoDepth(DrawableTexture color, OptionalInt clearColor) {
        return this.createRenderPass(color, clearColor, null, OptionalDouble.empty());
    }

    @Override
    public RenderPass createRenderPass(
        DrawableTexture colorAttachment, OptionalInt clearColor, @Nullable DrawableTexture depthAttachment, OptionalDouble clearDepth
    ) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (clearDepth.isPresent() && depthAttachment == null) {
            LOGGER.warn("Depth clear value was provided but no depth texture is being used");
        }

        this.renderPassOpen = true;
        int i = ((GlTexture)colorAttachment).getOrCreateFramebuffer(this.backend.getFramebufferManager(), depthAttachment);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, i);
        int j = 0;
        if (clearColor.isPresent()) {
            int k = clearColor.getAsInt();
            GL11.glClearColor(ColorHelper.getRedFloat(k), ColorHelper.getGreenFloat(k), ColorHelper.getBlueFloat(k), ColorHelper.getAlphaFloat(k));
            j |= GlConst.GL_COLOR_BUFFER_BIT;
        }

        if (depthAttachment != null && clearDepth.isPresent()) {
            GL11.glClearDepth(clearDepth.getAsDouble());
            j |= GlConst.GL_DEPTH_BUFFER_BIT;
        }

        if (j != 0) {
            GlStateManager._disableScissorTest();
            GlStateManager._depthMask(true);
            GlStateManager._colorMask(true, true, true, true);
            GlStateManager._clear(j);
        }

        GlStateManager._viewport(0, 0, colorAttachment.getMippedWidth(0), colorAttachment.getMippedHeight(0));
        this.currentPipeline = null;
        return new RenderPassImpl(this, depthAttachment != null);
    }

    @Override
    public void clearTexture(DrawableTexture texture, int clearColor) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (!texture.getType().isColor()) {
            throw new IllegalStateException("Trying to clear a non-color texture as color");
        }

        this.backend.getFramebufferManager().setupFramebuffer(this.temporaryFb2, ((GlTexture)texture).glId, 0, 0, true);
        GL11.glClearColor(
            ColorHelper.getRedFloat(clearColor),
            ColorHelper.getGreenFloat(clearColor),
            ColorHelper.getBlueFloat(clearColor),
            ColorHelper.getAlphaFloat(clearColor)
        );
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(GlConst.GL_COLOR_BUFFER_BIT);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void clearFramebuffer(DrawableTexture colorAttachment, int clearColor, DrawableTexture depthAttachment, double clearDepth) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (!colorAttachment.getType().isColor()) {
            throw new IllegalStateException("Trying to clear a non-color texture as color");
        }

        if (!depthAttachment.getType().isDepth()) {
            throw new IllegalStateException("Trying to clear a non-depth texture as depth");
        }

        int i = ((GlTexture)colorAttachment).getOrCreateFramebuffer(this.backend.getFramebufferManager(), depthAttachment);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, i);
        GlStateManager._disableScissorTest();
        GL11.glClearDepth(clearDepth);
        GL11.glClearColor(
            ColorHelper.getRedFloat(clearColor),
            ColorHelper.getGreenFloat(clearColor),
            ColorHelper.getBlueFloat(clearColor),
            ColorHelper.getAlphaFloat(clearColor)
        );
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._clear(GlConst.GL_DEPTH_BUFFER_BIT | GlConst.GL_COLOR_BUFFER_BIT);
        GlStateManager._glBindFramebuffer(GlConst.GL_FRAMEBUFFER, 0);
    }

    @Override
    public void setDepth(DrawableTexture texture, double depth) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before creating a new one!");
        }

        if (!texture.getType().isDepth()) {
            throw new IllegalStateException("Trying to clear a non-depth texture as depth");
        }

        this.backend.getFramebufferManager().setupFramebuffer(this.temporaryFb2, 0, ((GlTexture)texture).glId, 0, true);
        GL11.glDrawBuffer(0);
        GL11.glClearDepth(depth);
        GlStateManager._depthMask(true);
        GlStateManager._disableScissorTest();
        GlStateManager._clear(GlConst.GL_DEPTH_BUFFER_BIT);
        GL11.glDrawBuffer(GlConst.GL_COLOR_ATTACHMENT0);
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
    public GpuBuffer.ReadResult readBuffer(GpuBuffer source) {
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
    public void copyImage(DrawableTexture target, NativeImage source) {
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
    public void copyImageRegion(DrawableTexture target, IntBuffer source, NativeImage.Format format, int mipLevel, int intoX, int intoY, int width, int height) {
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
                GlStateManager._texSubImage2D(
                    GlConst.GL_TEXTURE_2D, mipLevel, intoX, intoY, width, height, GlConst.toGl(format), GlConst.GL_UNSIGNED_BYTE, source
                );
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
    public void copyToBuffer(DrawableTexture target, GpuBuffer source, int offset, Runnable dataUploadedCallback, int mipLevel) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        this.copyToBuffer(target, source, offset, dataUploadedCallback, mipLevel, 0, 0, target.getMippedWidth(mipLevel), target.getMippedHeight(mipLevel));
    }

    @Override
    public void copyToBuffer(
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
                GlStateManager.clearGlErrors();
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.temporaryFb1);
                GlStateManager._glBindBuffer(GlConst.toGl(source.getTarget()), ((GlGpuBuffer)source).id);
                GlStateManager._glFramebufferTexture2D(
                    GlConst.GL_READ_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, ((GlTexture)target).getGlId(), mipLevel
                );
                GlStateManager._pixelStore(GlConst.GL_PACK_ROW_LENGTH, width);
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
                GlStateManager.clearGlErrors();
                GlStateManager._disableScissorTest();
                GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.temporaryFb1);
                GlStateManager._glBindFramebuffer(GlConst.GL_DRAW_FRAMEBUFFER, this.temporaryFb2);
                boolean bl = target.getType().isDepth();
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
                GlStateManager._glBlitFrameBuffer(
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
    public void blit(DrawableTexture texture) {
        if (this.renderPassOpen) {
            throw new IllegalStateException("Close the existing render pass before performing additional commands");
        }

        GlStateManager._disableScissorTest();
        GlStateManager._viewport(0, 0, texture.getMippedWidth(0), texture.getMippedHeight(0));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(true, true, true, true);
        GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, this.temporaryFb2);
        GlStateManager._glFramebufferTexture2D(
            GlConst.GL_READ_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, ((GlTexture)texture).getGlId(), 0
        );
        GlStateManager._glBlitFrameBuffer(
            0,
            0,
            texture.getMippedWidth(0),
            texture.getMippedHeight(0),
            0,
            0,
            texture.getMippedWidth(0),
            texture.getMippedHeight(0),
            GlConst.GL_COLOR_BUFFER_BIT,
            GlConst.GL_NEAREST
        );
        GlStateManager._glBindFramebuffer(GlConst.GL_READ_FRAMEBUFFER, 0);
    }

    protected void drawObjectsWithRenderPass(RenderPassImpl pass, Collection<RenderPass.BakedObject> drawObjects) {
        if (this.setupRenderPass(pass)) {
            for (RenderPass.BakedObject bakedObject : drawObjects) {
                pass.setIndexBuffer(bakedObject.indexBuffer(), bakedObject.indexType());
                pass.setVertexBuffer(bakedObject.slot(), bakedObject.vertexBuffer());
                if (RenderPassImpl.IS_DEVELOPMENT) {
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
            if (RenderPassImpl.IS_DEVELOPMENT) {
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
        if (RenderPassImpl.IS_DEVELOPMENT) {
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

            for (String string : pass.pipeline.program().getSamplers()) {
                if (!pass.samplerUniforms.containsKey(string)) {
                    throw new IllegalStateException("Missing sampler " + string);
                }
            }

            if (pass.pipeline.info().needsDepthBuffer() && !pass.hasDepth()) {
                LOGGER.warn("Render pipeline {} wants a depth texture but none was provided - this is probably a bug", pass.pipeline.info().getId());
            }
        } else if (pass.pipeline == null || pass.pipeline.program() == ShaderProgram.INVALID) {
            return false;
        }

        ShaderPipeline shaderPipeline = pass.pipeline.info();
        ShaderProgram shaderProgram = pass.pipeline.program();

        for (GlUniform glUniform : shaderProgram.getUniforms()) {
            if (pass.setSimpleUniforms.contains(glUniform.getName())) {
                Object object2 = pass.simpleUniforms.get(glUniform.getName());
                if (object2 instanceof int[]) {
                    shaderProgram.getUniformOrDefault(glUniform.getName()).set((int[])object2);
                } else if (object2 instanceof float[]) {
                    shaderProgram.getUniformOrDefault(glUniform.getName()).set((float[])object2);
                } else if (object2 != null) {
                    throw new IllegalStateException("Unknown uniform type - expected " + glUniform.getType() + ", found " + object2);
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

        IntList intList = shaderProgram.getSamplerLocations();

        for (int i = 0; i < shaderProgram.getSamplers().size(); i++) {
            String string2 = shaderProgram.getSamplers().get(i);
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

        for (GlUniform glUniform2 : shaderProgram.getUniforms()) {
            glUniform2.upload();
        }

        if (pass.scissorBox.isEnabled()) {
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
            if (pipeline.getDepthTestState() != DepthTestState.NO_DEPTH_TEST) {
                GlStateManager._enableDepthTest();
                GlStateManager._depthFunc(GlConst.toGl(pipeline.getDepthTestState()));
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

            GlStateManager._polygonMode(GlConst.GL_FRONT_AND_BACK, GlConst.toGl(pipeline.getPolygonMode()));
            GlStateManager._depthMask(pipeline.hasDepth());
            GlStateManager._colorMask(pipeline.hasColor(), pipeline.hasColor(), pipeline.hasColor(), pipeline.hasAlpha());
            if (pipeline.getPolygonOffsetUnits() == 0.0F && pipeline.getPolygonOffsetFactor() == 0.0F) {
                GlStateManager._disablePolygonOffset();
            } else {
                GlStateManager._polygonOffset(pipeline.getPolygonOffsetFactor(), pipeline.getPolygonOffsetUnits());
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
    }

    protected GlBackend getBackend() {
        return this.backend;
    }
}

