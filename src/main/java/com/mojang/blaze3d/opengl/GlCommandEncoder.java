package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.CommandEncoderBackend;
import com.mojang.blaze3d.systems.GpuQueryPool;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderPassBackend;
import com.mojang.blaze3d.systems.RenderPassDescriptor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.systems.TransientMemory;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.logging.LogUtils;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.BiConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Vector4fc;
import org.jspecify.annotations.Nullable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.opengl.ARBBaseInstance;
import org.lwjgl.opengl.ARBDrawIndirect;
import org.lwjgl.opengl.ARBMultiDrawIndirect;
import org.lwjgl.opengl.GL33C;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
class GlCommandEncoder implements CommandEncoderBackend, AutoCloseable {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final int MAX_SUBMITS_IN_FLIGHT = 2;
    private static final long NO_FENCE = 0L;
    private final GlDevice device;
    private final GlTransientMemory transientMemory;
    private final long[] fences = new long[2];
    private long currentSubmitIndex = 2L;
    private final int readFbo;
    private final int drawFbo;
    private @Nullable RenderPipeline lastPipeline;
    private @Nullable GlProgram lastProgram;
    private VertexArrayCache.@Nullable VertexArray lastVertexArray;
    private final List<@Nullable FrameBufferAttachment> renderPassColorTextures = new ArrayList<>();

    protected GlCommandEncoder(final GlDevice device) {
        this.device = device;
        this.transientMemory = device.getDeviceInfo().features().persistentMapping()
            ? new GlTransientMemory.PersistentMapping(device, this)
            : new GlTransientMemory.Fallback(device, this);
        this.readFbo = device.directStateAccess().createFrameBufferObject();
        this.drawFbo = device.directStateAccess().createFrameBufferObject();
    }

    @Override
    public void close() {
        this.transientMemory.close();
    }

    public long currentSubmitIndex() {
        return this.currentSubmitIndex;
    }

    public int currentSubmitSlot() {
        return (int)(this.currentSubmitIndex % 2L);
    }

    @Override
    public void submit() {
        this.fences[this.currentSubmitSlot()] = GL33C.glFenceSync(37143, 0);
        this.currentSubmitIndex++;
        if (!this.awaitSubmit(this.currentSubmitIndex - 2L, Long.MAX_VALUE)) {
            throw new IllegalStateException("Failed to wait for frame completion");
        }

        this.transientMemory.rotate();
    }

    public boolean awaitSubmit(final long index, final long timeoutNS) {
        if (this.currentSubmitIndex > index + 2L) {
            return true;
        }

        if (index == this.currentSubmitIndex) {
            if (timeoutNS == 0L) {
                return false;
            } else {
                throw new IllegalStateException("Cannot wait on a fence for the current submit");
            }
        } else {
            int submitSlot = (int)(index % 2L);
            long fence = this.fences[submitSlot];
            if (fence == 0L) {
                return true;
            }

            int result = GlStateManager._glClientWaitSync(fence, 1, timeoutNS);
            if (result == 37147) {
                return false;
            }

            if (result == 37149) {
                throw new IllegalStateException("Failed to complete GPU fence: " + GlStateManager._getError());
            }

            GL33C.glDeleteSync(this.fences[submitSlot]);
            this.fences[submitSlot] = 0L;
            return true;
        }
    }

    @Override
    public TransientMemory transientMemory() {
        return this.transientMemory;
    }

    @Override
    public RenderPassBackend createRenderPass(final RenderPassDescriptor descriptor) {
        this.device.debugLabels().pushDebugGroup(descriptor.label());
        List<RenderPassDescriptor.Attachment<Optional<Vector4fc>>> colorAttachments = descriptor.colorAttachments();
        this.renderPassColorTextures.clear();

        for (RenderPassDescriptor.Attachment<Optional<Vector4fc>> colorAttachment : colorAttachments) {
            this.renderPassColorTextures.add(colorAttachment != null ? (GlTextureView)colorAttachment.textureView() : null);
        }

        RenderPassDescriptor.Attachment<OptionalDouble> depthAttachment = descriptor.depthAttachment();
        int fbo = this.device
            .frameBufferCache()
            .getFbo(
                this.device.directStateAccess(), this.renderPassColorTextures, depthAttachment == null ? null : (GlTextureView)depthAttachment.textureView()
            );
        GlStateManager._glBindFramebuffer(36160, fbo);

        assert descriptor.renderArea != null;

        GlStateManager._enableScissorTest();
        GlStateManager._scissorBox(descriptor.renderArea.x(), descriptor.renderArea.y(), descriptor.renderArea.width(), descriptor.renderArea.height());

        for (int i = 0; i < colorAttachments.size(); i++) {
            RenderPassDescriptor.Attachment<Optional<Vector4fc>> attachment = colorAttachments.get(i);
            if (attachment != null) {
                Optional<Vector4fc> clearValue = attachment.clearValue();
                if (clearValue.isPresent()) {
                    GlStateManager._colorMask(i, 15);
                    GlStateManager._clearBuffer(i, clearValue.get());
                }
            }
        }

        if (depthAttachment != null) {
            OptionalDouble clearValue = depthAttachment.clearValue();
            if (clearValue.isPresent()) {
                GlStateManager._depthMask(true);
                GlStateManager._clearBuffer(clearValue.getAsDouble());
            }
        }

        int width = 0;
        int height = 0;
        if (!colorAttachments.isEmpty()) {
            for (RenderPassDescriptor.Attachment<Optional<Vector4fc>> colorAttachment : colorAttachments) {
                if (colorAttachment != null) {
                    GpuTextureView colorTexture = colorAttachment.textureView();
                    width = colorTexture.getWidth(0);
                    height = colorTexture.getHeight(0);
                }
            }
        } else if (depthAttachment != null) {
            width = depthAttachment.textureView().getWidth(0);
            height = depthAttachment.textureView().getHeight(0);
        }

        GlStateManager._viewport(0, 0, width, height);
        this.lastPipeline = null;
        ScissorState scissorState = new ScissorState();
        scissorState.enable(descriptor.renderArea.x(), descriptor.renderArea.y(), descriptor.renderArea.width(), descriptor.renderArea.height());
        return new GlRenderPass(this, this.device, depthAttachment != null, this.renderPassColorTextures.size(), scissorState);
    }

    @Override
    public void clearColorTexture(final GpuTexture colorTexture, final Vector4fc clearColor) {
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)colorTexture).id, 0, 0, 36160);
        GL33C.glClearColor(clearColor.x(), clearColor.y(), clearColor.z(), clearColor.w());
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask(15);
        GlStateManager._clear(16384);
        GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearColorAndDepthTextures(final GpuTexture colorTexture, final Vector4fc clearColor, final GpuTexture depthTexture, final double clearDepth) {
        int fbo = this.device
            .frameBufferCache()
            .getFbo(this.device.directStateAccess(), Collections.singletonList((GlTexture)colorTexture), (GlTexture)depthTexture);
        GlStateManager._glBindFramebuffer(36160, fbo);
        GlStateManager._disableScissorTest();
        GL33C.glClearDepth(clearDepth);
        GL33C.glClearColor(clearColor.x(), clearColor.y(), clearColor.z(), clearColor.w());
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(15);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearColorAndDepthTextures(
        final GpuTexture colorTexture,
        final Vector4fc clearColor,
        final GpuTexture depthTexture,
        final double clearDepth,
        final int regionX,
        final int regionY,
        final int regionWidth,
        final int regionHeight
    ) {
        int fbo = this.device
            .frameBufferCache()
            .getFbo(this.device.directStateAccess(), Collections.singletonList((GlTexture)colorTexture), (GlTexture)depthTexture);
        GlStateManager._glBindFramebuffer(36160, fbo);
        GlStateManager._scissorBox(regionX, regionY, regionWidth, regionHeight);
        GlStateManager._enableScissorTest();
        GL33C.glClearDepth(clearDepth);
        GL33C.glClearColor(clearColor.x(), clearColor.y(), clearColor.z(), clearColor.w());
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(15);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearDepthTexture(final GpuTexture depthTexture, final double clearDepth) {
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, 0, ((GlTexture)depthTexture).id, 0, 36160);
        GL33C.glDrawBuffer(0);
        GL33C.glClearDepth(clearDepth);
        GlStateManager._depthMask(true);
        GlStateManager._disableScissorTest();
        GlStateManager._clear(256);
        GL33C.glDrawBuffer(36064);
        GlStateManager._glFramebufferTexture2D(36160, 36096, 3553, 0, 0);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void writeToBuffer(final GpuBufferSlice slice, final ByteBuffer data) {
        GlBuffer buffer = (GlBuffer)slice.buffer();
        buffer.checkCanBeUsed();
        this.device.directStateAccess().bufferSubData(buffer.handle(), slice.offset(), data, buffer.usage());
    }

    @Override
    public void copyToBuffer(final GpuBufferSlice source, final GpuBufferSlice target) {
        GlBuffer sourceBuffer = (GlBuffer)source.buffer();
        GlBuffer targetBuffer = (GlBuffer)target.buffer();
        sourceBuffer.checkCanBeUsed();
        targetBuffer.checkCanBeUsed();
        this.device.directStateAccess().copyBufferSubData(sourceBuffer.handle(), targetBuffer.handle(), source.offset(), target.offset(), source.length());
    }

    @Override
    public void writeToTexture(
        final GpuTexture destination,
        final ByteBuffer source,
        final int mipLevel,
        final int depthOrLayer,
        final int destX,
        final int destY,
        final int width,
        final int height
    ) {
        int target;
        if ((destination.usage() & 16) != 0) {
            target = GlConst.CUBEMAP_TARGETS[depthOrLayer % 6];
            GL33C.glBindTexture(34067, ((GlTexture)destination).id);
        } else {
            target = 3553;
            GlStateManager._bindTexture(((GlTexture)destination).id);
        }

        GlStateManager._pixelStore(3314, width);
        GlStateManager._pixelStore(3316, 0);
        GlStateManager._pixelStore(3315, 0);
        GlStateManager._pixelStore(3317, destination.getFormat().componentCount());
        GlStateManager._texSubImage2D(target, mipLevel, destX, destY, width, height, GlConst.toGlExternalId(destination.getFormat()), 5121, source);
    }

    @Override
    public void copyBufferToTexture(
        final GpuBufferSlice source,
        final int sourceX,
        final int sourceY,
        final int sourceWidth,
        final int sourceHeight,
        final GpuTexture destination,
        final int destinationX,
        final int destinationY,
        final int copyWidth,
        final int copyHeight,
        final int mipLevel,
        final int arrayLayer
    ) {
        int target;
        if ((destination.usage() & 16) != 0) {
            target = GlConst.CUBEMAP_TARGETS[arrayLayer % 6];
            GL33C.glBindTexture(34067, ((GlTexture)destination).id);
        } else {
            target = 3553;
            GlStateManager._bindTexture(((GlTexture)destination).id);
        }

        int texelSize = destination.getFormat().blockSize();
        long skipTexels = sourceX + (long)sourceY * sourceWidth;
        long skipBytes = skipTexels * texelSize;
        GlBuffer sourceGlBuffer = (GlBuffer)source.buffer();
        GlStateManager._glBindBuffer(35052, sourceGlBuffer.handle());
        GlStateManager._pixelStore(3314, sourceWidth);
        GlStateManager._pixelStore(32878, sourceHeight);
        GlStateManager._pixelStore(3316, 0);
        GlStateManager._pixelStore(3315, 0);
        GlStateManager._pixelStore(3317, destination.getFormat().byteAlignment());
        GlStateManager._texSubImage2D(
            target,
            mipLevel,
            destinationX,
            destinationY,
            copyWidth,
            copyHeight,
            GlConst.toGlExternalId(destination.getFormat()),
            GlConst.toGlType(destination.getFormat()),
            source.offset() + skipBytes
        );
        GlStateManager._glBindBuffer(35052, 0);
    }

    @Override
    public void copyTextureToBuffer(final GpuTexture source, final GpuBuffer destination, final long offset, final Runnable callback, final int mipLevel) {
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
        ((GlBuffer)destination).checkCanBeUsed();
        GlStateManager.clearGlErrors();
        this.device.directStateAccess().bindFrameBufferTextures(this.readFbo, ((GlTexture)source).glId(), 0, mipLevel, 36008);
        GlStateManager._glBindBuffer(35051, ((GlBuffer)destination).handle());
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
    }

    public void presentTexture(final GpuTextureView textureView, final int swapchainWidth, final int swapchainHeight) {
        int destY = Math.max(0, swapchainHeight - textureView.getHeight(0));
        int copyWidth = Math.min(swapchainWidth, textureView.getWidth(0));
        int copyHeight = Math.min(swapchainHeight, textureView.getHeight(0));
        GlStateManager._disableScissorTest();
        GlStateManager._viewport(0, 0, textureView.getWidth(0), textureView.getHeight(0));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(15);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)textureView.texture()).glId(), 0, 0, 0);
        this.device.directStateAccess().blitFrameBuffers(this.drawFbo, 0, 0, 0, copyWidth, copyHeight, 0, destY, copyWidth, copyHeight + destY, 16384, 9728);
    }

    @Override
    public GpuFence createFence() {
        return new GlFence(this);
    }

    protected <T> void executeDrawMultiple(
        final GlRenderPass renderPass,
        final Collection<RenderPass.Draw<T>> draws,
        final @Nullable GpuBuffer defaultIndexBuffer,
        @Nullable IndexType defaultIndexType,
        final Collection<String> dynamicUniforms,
        final T uniformArgument
    ) {
        if (this.trySetup(renderPass, dynamicUniforms)) {
            if (defaultIndexType == null) {
                defaultIndexType = IndexType.SHORT;
            }

            for (RenderPass.Draw<T> draw : draws) {
                IndexType indexType = draw.indexType() == null ? defaultIndexType : draw.indexType();
                renderPass.setIndexBuffer(draw.indexBuffer() == null ? defaultIndexBuffer : draw.indexBuffer(), indexType);
                renderPass.setVertexBuffer(draw.slot(), draw.vertexBuffer().slice());
                if (GlRenderPass.VALIDATION) {
                    if (renderPass.indexBuffer == null) {
                        throw new IllegalStateException("Missing index buffer");
                    }

                    ((GlBuffer)renderPass.indexBuffer).checkCanBeUsed();
                    if (renderPass.indexBuffer.isClosed()) {
                        throw new IllegalStateException("Index buffer has been closed!");
                    }

                    if (draw.slot() < 0 || draw.slot() >= 16) {
                        throw new IllegalStateException("Vertex buffer slot must be between 0 and 16");
                    }

                    if (renderPass.vertexBuffers[draw.slot()] != null) {
                        ((GlBuffer)renderPass.vertexBuffers[draw.slot()].buffer()).checkCanBeUsed();
                    }

                    if (renderPass.vertexBuffers[draw.slot()] == null) {
                        throw new IllegalStateException("Missing vertex buffer at slot " + draw.slot());
                    }

                    if (renderPass.vertexBuffers[draw.slot()].buffer().isClosed()) {
                        throw new IllegalStateException("Vertex buffer at slot " + draw.slot() + " has been closed!");
                    }
                }

                BiConsumer<T, RenderPass.UniformUploader> uniformUploaderConsumer = draw.uniformUploaderConsumer();
                if (uniformUploaderConsumer != null) {
                    uniformUploaderConsumer.accept(uniformArgument, (name, buffer) -> {
                        ((GlBuffer)buffer.buffer()).checkCanBeUsed();
                        if (renderPass.pipeline.program().getUniform(name) instanceof Uniform.Ubo(int var9x)) {
                            int patt2$temp = var9x;
                            if (true) {
                                int blockBinding = patt2$temp;
                                GL33C.glBindBufferRange(35345, blockBinding, ((GlBuffer)buffer.buffer()).handle(), buffer.offset(), buffer.length());
                            }
                        }
                    });
                }

                if (renderPass.vertexBufferDirty) {
                    this.lastVertexArray = this.device
                        .vertexArrayCache()
                        .bindVertexArray(renderPass.pipeline.info().getVertexFormatBindings(), renderPass.vertexBuffers, null);
                    renderPass.vertexBufferDirty = false;
                }

                this.drawFromBuffers(renderPass, draw.baseVertex(), draw.firstIndex(), draw.indexCount(), indexType, renderPass.pipeline, 1, 0);
            }
        }
    }

    private void validateDraw(final GlRenderPass renderPass, final @Nullable IndexType indexType) {
        if (GlRenderPass.VALIDATION) {
            if (indexType != null) {
                if (renderPass.indexBuffer == null) {
                    throw new IllegalStateException("Missing index buffer");
                }

                ((GlBuffer)renderPass.indexBuffer).checkCanBeUsed();
                if (renderPass.indexBuffer.isClosed()) {
                    throw new IllegalStateException("Index buffer has been closed!");
                }

                if ((renderPass.indexBuffer.usage() & 64) == 0) {
                    throw new IllegalStateException("Index buffer must have GpuBuffer.USAGE_INDEX!");
                }
            }

            GlRenderPipeline pipeline = renderPass.pipeline;

            for (int i = 0; i < 16; i++) {
                if (renderPass.vertexBuffers[i] == null && pipeline != null && pipeline.info().getVertexFormatBindings()[i] != null) {
                    throw new IllegalStateException("Vertex format contains elements but vertex buffer at slot " + i + " is null");
                }

                if (renderPass.vertexBuffers[i] != null) {
                    ((GlBuffer)renderPass.vertexBuffers[i].buffer()).checkCanBeUsed();
                }
            }
        }
    }

    protected void executeDraw(
        final GlRenderPass renderPass,
        final int baseVertex,
        final int firstIndex,
        final int drawCount,
        final @Nullable IndexType indexType,
        final int instanceCount,
        final int firstInstance
    ) {
        if (this.trySetup(renderPass, Collections.emptyList())) {
            this.validateDraw(renderPass, indexType);
            this.lastVertexArray = this.device
                .vertexArrayCache()
                .bindVertexArray(
                    renderPass.pipeline.info().getVertexFormatBindings(), renderPass.vertexBuffers, renderPass.vertexBufferDirty ? null : this.lastVertexArray
                );
            renderPass.vertexBufferDirty = false;
            this.drawFromBuffers(renderPass, baseVertex, firstIndex, drawCount, indexType, renderPass.pipeline, instanceCount, firstInstance);
        }
    }

    public void executeDraws(
        final GlRenderPass renderPass,
        final @Nullable IndexType indexType,
        final @Nullable PointerBuffer firstIndexOffsets,
        final IntBuffer indexCounts,
        final IntBuffer vertexOffsets,
        final int drawCount
    ) {
        if (this.trySetup(renderPass, Collections.emptyList())) {
            this.validateDraw(renderPass, indexType);
            this.lastVertexArray = this.device
                .vertexArrayCache()
                .bindVertexArray(
                    renderPass.pipeline.info().getVertexFormatBindings(), renderPass.vertexBuffers, renderPass.vertexBufferDirty ? null : this.lastVertexArray
                );
            renderPass.vertexBufferDirty = false;
            if (indexType == null) {
                GL33C.nglMultiDrawArrays(
                    GlConst.toGl(renderPass.pipeline.info().getPrimitiveTopology()),
                    MemoryUtil.memAddress(vertexOffsets),
                    MemoryUtil.memAddress(indexCounts),
                    drawCount
                );
            } else {
                GlStateManager._glBindBuffer(34963, ((GlBuffer)renderPass.indexBuffer).handle());

                assert firstIndexOffsets != null;

                GL33C.nglMultiDrawElementsBaseVertex(
                    GlConst.toGl(renderPass.pipeline.info().getPrimitiveTopology()),
                    MemoryUtil.memAddress(indexCounts),
                    GlConst.toGl(indexType),
                    MemoryUtil.memAddress(firstIndexOffsets),
                    drawCount,
                    MemoryUtil.memAddress(vertexOffsets)
                );
            }
        }
    }

    protected void executeDrawIndirect(
        final GlRenderPass renderPass, final @Nullable IndexType indexType, final GlBuffer commands, final long offset, final int drawCount
    ) {
        if (this.trySetup(renderPass, Collections.emptyList())) {
            this.validateDraw(renderPass, indexType);
            this.lastVertexArray = this.device
                .vertexArrayCache()
                .bindVertexArray(
                    renderPass.pipeline.info().getVertexFormatBindings(), renderPass.vertexBuffers, renderPass.vertexBufferDirty ? null : this.lastVertexArray
                );
            renderPass.vertexBufferDirty = false;
            GlStateManager._glBindBuffer(36671, commands.handle());
            if (indexType == null) {
                if (drawCount > 1) {
                    ARBMultiDrawIndirect.glMultiDrawArraysIndirect(GlConst.toGl(renderPass.pipeline.info().getPrimitiveTopology()), offset, drawCount, 0);
                } else {
                    ARBDrawIndirect.glDrawArraysIndirect(GlConst.toGl(renderPass.pipeline.info().getPrimitiveTopology()), offset);
                }
            } else {
                GlStateManager._glBindBuffer(34963, ((GlBuffer)renderPass.indexBuffer).handle());
                if (drawCount > 1) {
                    ARBMultiDrawIndirect.glMultiDrawElementsIndirect(
                        GlConst.toGl(renderPass.pipeline.info().getPrimitiveTopology()), GlConst.toGl(indexType), offset, drawCount, 0
                    );
                } else {
                    ARBDrawIndirect.glDrawElementsIndirect(GlConst.toGl(renderPass.pipeline.info().getPrimitiveTopology()), GlConst.toGl(indexType), offset);
                }
            }
        }
    }

    private void drawFromBuffers(
        final GlRenderPass renderPass,
        final int baseVertex,
        final int firstIndex,
        final int drawCount,
        final @Nullable IndexType indexType,
        final GlRenderPipeline pipeline,
        final int instanceCount,
        final int firstInstance
    ) {
        if (indexType != null) {
            GlStateManager._glBindBuffer(34963, ((GlBuffer)renderPass.indexBuffer).handle());
            if (firstInstance > 0) {
                ARBBaseInstance.glDrawElementsInstancedBaseVertexBaseInstance(
                    GlConst.toGl(pipeline.info().getPrimitiveTopology()),
                    drawCount,
                    GlConst.toGl(indexType),
                    (long)firstIndex * indexType.bytes,
                    instanceCount,
                    baseVertex,
                    firstInstance
                );
            } else {
                GL33C.glDrawElementsInstancedBaseVertex(
                    GlConst.toGl(pipeline.info().getPrimitiveTopology()),
                    drawCount,
                    GlConst.toGl(indexType),
                    (long)firstIndex * indexType.bytes,
                    instanceCount,
                    baseVertex
                );
            }
        } else if (firstInstance > 0) {
            ARBBaseInstance.glDrawArraysInstancedBaseInstance(
                GlConst.toGl(pipeline.info().getPrimitiveTopology()), baseVertex, drawCount, instanceCount, firstInstance
            );
        } else {
            GL33C.glDrawArraysInstanced(GlConst.toGl(pipeline.info().getPrimitiveTopology()), baseVertex, drawCount, instanceCount);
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
        // 003: ifeq 25a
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
        // 037: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline.getBindGroupLayouts ()Ljava/util/List;
        // 03a: invokestatic com/mojang/blaze3d/pipeline/BindGroupLayout.flattenUniforms (Ljava/util/List;)Ljava/util/List;
        // 03d: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
        // 042: astore 3
        // 043: aload 3
        // 044: invokeinterface java/util/Iterator.hasNext ()Z 1
        // 049: ifeq 15b
        // 04c: aload 3
        // 04d: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
        // 052: checkcast com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription
        // 055: astore 4
        // 057: aload 1
        // 058: getfield com/mojang/blaze3d/opengl/GlRenderPass.uniforms Ljava/util/HashMap;
        // 05b: aload 4
        // 05d: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 060: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 063: checkcast com/mojang/blaze3d/buffers/GpuBufferSlice
        // 066: astore 5
        // 068: aload 2
        // 069: aload 4
        // 06b: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 06e: invokeinterface java/util/Collection.contains (Ljava/lang/Object;)Z 2
        // 073: ifeq 079
        // 076: goto 043
        // 079: aload 5
        // 07b: ifnonnull 098
        // 07e: new java/lang/IllegalStateException
        // 081: dup
        // 082: aload 4
        // 084: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 087: aload 4
        // 089: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.type ()Lcom/mojang/blaze3d/shaders/UniformType;
        // 08c: invokestatic java/lang/String.valueOf (Ljava/lang/Object;)Ljava/lang/String;
        // 08f: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Missing uniform \u0001 (should be \u0001)" ]
        // 094: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 097: athrow
        // 098: aload 5
        // 09a: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 09d: checkcast com/mojang/blaze3d/opengl/GlBuffer
        // 0a0: invokevirtual com/mojang/blaze3d/opengl/GlBuffer.checkCanBeUsed ()V
        // 0a3: aload 4
        // 0a5: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.type ()Lcom/mojang/blaze3d/shaders/UniformType;
        // 0a8: getstatic com/mojang/blaze3d/shaders/UniformType.UNIFORM_BUFFER Lcom/mojang/blaze3d/shaders/UniformType;
        // 0ab: if_acmpne 0ec
        // 0ae: aload 5
        // 0b0: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 0b3: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.isClosed ()Z
        // 0b6: ifeq 0cb
        // 0b9: new java/lang/IllegalStateException
        // 0bc: dup
        // 0bd: aload 4
        // 0bf: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 0c2: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Uniform buffer \u0001 is already closed" ]
        // 0c7: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 0ca: athrow
        // 0cb: aload 5
        // 0cd: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 0d0: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.usage ()I
        // 0d3: sipush 128
        // 0d6: iand
        // 0d7: ifne 0ec
        // 0da: new java/lang/IllegalStateException
        // 0dd: dup
        // 0de: aload 4
        // 0e0: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 0e3: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Uniform buffer \u0001 must have GpuBuffer.USAGE_UNIFORM" ]
        // 0e8: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 0eb: athrow
        // 0ec: aload 4
        // 0ee: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.type ()Lcom/mojang/blaze3d/shaders/UniformType;
        // 0f1: getstatic com/mojang/blaze3d/shaders/UniformType.TEXEL_BUFFER Lcom/mojang/blaze3d/shaders/UniformType;
        // 0f4: if_acmpne 158
        // 0f7: aload 5
        // 0f9: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.offset ()J
        // 0fc: lconst_0
        // 0fd: lcmp
        // 0fe: ifne 112
        // 101: aload 5
        // 103: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.length ()J
        // 106: aload 5
        // 108: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 10b: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.size ()J
        // 10e: lcmp
        // 10f: ifeq 11d
        // 112: new java/lang/IllegalStateException
        // 115: dup
        // 116: ldc_w "Uniform texel buffers do not support a slice of a buffer, must be entire buffer"
        // 119: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 11c: athrow
        // 11d: aload 5
        // 11f: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 122: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.usage ()I
        // 125: sipush 256
        // 128: iand
        // 129: ifne 13e
        // 12c: new java/lang/IllegalStateException
        // 12f: dup
        // 130: aload 4
        // 132: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 135: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Uniform texel buffer \u0001 must have GpuBuffer.USAGE_UNIFORM_TEXEL_BUFFER" ]
        // 13a: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 13d: athrow
        // 13e: aload 4
        // 140: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.gpuFormat ()Lcom/mojang/blaze3d/GpuFormat;
        // 143: ifnonnull 158
        // 146: new java/lang/IllegalStateException
        // 149: dup
        // 14a: aload 4
        // 14c: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 14f: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Invalid uniform texel buffer \u0001 (missing a texture format)" ]
        // 154: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 157: athrow
        // 158: goto 043
        // 15b: aload 1
        // 15c: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 15f: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 162: invokevirtual com/mojang/blaze3d/opengl/GlProgram.getUniforms ()Ljava/util/Map;
        // 165: invokeinterface java/util/Map.entrySet ()Ljava/util/Set; 1
        // 16a: invokeinterface java/util/Set.iterator ()Ljava/util/Iterator; 1
        // 16f: astore 3
        // 170: aload 3
        // 171: invokeinterface java/util/Iterator.hasNext ()Z 1
        // 176: ifeq 22e
        // 179: aload 3
        // 17a: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
        // 17f: checkcast java/util/Map$Entry
        // 182: astore 4
        // 184: aload 4
        // 186: invokeinterface java/util/Map$Entry.getValue ()Ljava/lang/Object; 1
        // 18b: instanceof com/mojang/blaze3d/opengl/Uniform$Sampler
        // 18e: ifeq 22b
        // 191: aload 4
        // 193: invokeinterface java/util/Map$Entry.getKey ()Ljava/lang/Object; 1
        // 198: checkcast java/lang/String
        // 19b: astore 5
        // 19d: aload 1
        // 19e: getfield com/mojang/blaze3d/opengl/GlRenderPass.samplers Ljava/util/HashMap;
        // 1a1: aload 5
        // 1a3: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 1a6: checkcast com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler
        // 1a9: astore 6
        // 1ab: aload 6
        // 1ad: ifnonnull 1bf
        // 1b0: new java/lang/IllegalStateException
        // 1b3: dup
        // 1b4: aload 5
        // 1b6: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Missing sampler \u0001" ]
        // 1bb: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 1be: athrow
        // 1bf: aload 6
        // 1c1: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.view ()Lcom/mojang/blaze3d/opengl/GlTextureView;
        // 1c4: astore 7
        // 1c6: aload 7
        // 1c8: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.isClosed ()Z
        // 1cb: ifeq 1e5
        // 1ce: new java/lang/IllegalStateException
        // 1d1: dup
        // 1d2: aload 5
        // 1d4: aload 7
        // 1d6: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1d9: invokevirtual com/mojang/blaze3d/opengl/GlTexture.getLabel ()Ljava/lang/String;
        // 1dc: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Texture view \u0001 (\u0001) has been closed!" ]
        // 1e1: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 1e4: athrow
        // 1e5: aload 7
        // 1e7: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1ea: invokevirtual com/mojang/blaze3d/opengl/GlTexture.usage ()I
        // 1ed: bipush 4
        // 1ee: iand
        // 1ef: ifne 209
        // 1f2: new java/lang/IllegalStateException
        // 1f5: dup
        // 1f6: aload 5
        // 1f8: aload 7
        // 1fa: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1fd: invokevirtual com/mojang/blaze3d/opengl/GlTexture.getLabel ()Ljava/lang/String;
        // 200: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Texture view \u0001 (\u0001) must have USAGE_TEXTURE_BINDING!" ]
        // 205: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 208: athrow
        // 209: aload 6
        // 20b: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.sampler ()Lcom/mojang/blaze3d/opengl/GlSampler;
        // 20e: invokevirtual com/mojang/blaze3d/opengl/GlSampler.isClosed ()Z
        // 211: ifeq 22b
        // 214: new java/lang/IllegalStateException
        // 217: dup
        // 218: aload 5
        // 21a: aload 7
        // 21c: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 21f: invokevirtual com/mojang/blaze3d/opengl/GlTexture.getLabel ()Ljava/lang/String;
        // 222: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Sampler for \u0001 (\u0001) has been closed!" ]
        // 227: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 22a: athrow
        // 22b: goto 170
        // 22e: aload 1
        // 22f: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 232: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 235: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline.wantsDepthTexture ()Z
        // 238: ifeq 270
        // 23b: aload 1
        // 23c: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.hasDepthTexture ()Z
        // 23f: ifne 270
        // 242: getstatic com/mojang/blaze3d/opengl/GlCommandEncoder.LOGGER Lorg/slf4j/Logger;
        // 245: ldc_w "Render pipeline {} wants a depth texture but none was provided - this is probably a bug"
        // 248: aload 1
        // 249: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 24c: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 24f: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline.getLocation ()Lnet/minecraft/resources/Identifier;
        // 252: invokeinterface org/slf4j/Logger.warn (Ljava/lang/String;Ljava/lang/Object;)V 3
        // 257: goto 270
        // 25a: aload 1
        // 25b: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 25e: ifnull 26e
        // 261: aload 1
        // 262: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 265: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 268: getstatic com/mojang/blaze3d/opengl/GlProgram.INVALID_PROGRAM Lcom/mojang/blaze3d/opengl/GlProgram;
        // 26b: if_acmpne 270
        // 26e: bipush 0
        // 26f: ireturn
        // 270: aload 1
        // 271: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 274: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 277: astore 3
        // 278: aload 1
        // 279: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 27c: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 27f: astore 4
        // 281: aload 0
        // 282: aload 3
        // 283: invokevirtual com/mojang/blaze3d/opengl/GlCommandEncoder.applyPipelineState (Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V
        // 286: aload 0
        // 287: getfield com/mojang/blaze3d/opengl/GlCommandEncoder.lastProgram Lcom/mojang/blaze3d/opengl/GlProgram;
        // 28a: aload 4
        // 28c: if_acmpeq 293
        // 28f: bipush 1
        // 290: goto 294
        // 293: bipush 0
        // 294: istore 5
        // 296: iload 5
        // 298: ifeq 2a9
        // 29b: aload 4
        // 29d: invokevirtual com/mojang/blaze3d/opengl/GlProgram.getProgramId ()I
        // 2a0: invokestatic com/mojang/blaze3d/opengl/GlStateManager._glUseProgram (I)V
        // 2a3: aload 0
        // 2a4: aload 4
        // 2a6: putfield com/mojang/blaze3d/opengl/GlCommandEncoder.lastProgram Lcom/mojang/blaze3d/opengl/GlProgram;
        // 2a9: aload 4
        // 2ab: invokevirtual com/mojang/blaze3d/opengl/GlProgram.getUniforms ()Ljava/util/Map;
        // 2ae: invokeinterface java/util/Map.entrySet ()Ljava/util/Set; 1
        // 2b3: invokeinterface java/util/Set.iterator ()Ljava/util/Iterator; 1
        // 2b8: astore 6
        // 2ba: aload 6
        // 2bc: invokeinterface java/util/Iterator.hasNext ()Z 1
        // 2c1: ifeq 4f9
        // 2c4: aload 6
        // 2c6: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
        // 2cb: checkcast java/util/Map$Entry
        // 2ce: astore 7
        // 2d0: aload 7
        // 2d2: invokeinterface java/util/Map$Entry.getKey ()Ljava/lang/Object; 1
        // 2d7: checkcast java/lang/String
        // 2da: astore 8
        // 2dc: aload 1
        // 2dd: getfield com/mojang/blaze3d/opengl/GlRenderPass.dirtyUniforms Ljava/util/Set;
        // 2e0: aload 8
        // 2e2: invokeinterface java/util/Set.contains (Ljava/lang/Object;)Z 2
        // 2e7: istore 9
        // 2e9: aload 7
        // 2eb: invokeinterface java/util/Map$Entry.getValue ()Ljava/lang/Object; 1
        // 2f0: checkcast com/mojang/blaze3d/opengl/Uniform
        // 2f3: dup
        // 2f4: invokestatic java/util/Objects.requireNonNull (Ljava/lang/Object;)Ljava/lang/Object;
        // 2f7: pop
        // 2f8: astore 10
        // 2fa: bipush 0
        // 2fb: istore 11
        // 2fd: aload 10
        // 2ff: iload 11
        // 301: invokedynamic typeSwitch (Lcom/mojang/blaze3d/opengl/Uniform;I)I bsm=java/lang/runtime/SwitchBootstraps.typeSwitch (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ com/mojang/blaze3d/opengl/Uniform$Ubo, com/mojang/blaze3d/opengl/Uniform$Utb, com/mojang/blaze3d/opengl/Uniform$Sampler ]
        // 306: tableswitch 26 0 2 36 125 287
        // 320: new java/lang/MatchException
        // 323: dup
        // 324: aconst_null
        // 325: aconst_null
        // 326: invokespecial java/lang/MatchException.<init> (Ljava/lang/String;Ljava/lang/Throwable;)V
        // 329: athrow
        // 32a: aload 10
        // 32c: checkcast com/mojang/blaze3d/opengl/Uniform$Ubo
        // 32f: astore 12
        // 331: aload 12
        // 333: invokevirtual com/mojang/blaze3d/opengl/Uniform$Ubo.blockBinding ()I
        // 336: istore 14
        // 338: iload 14
        // 33a: istore 15
        // 33c: bipush 1
        // 33d: ifeq 347
        // 340: iload 14
        // 342: istore 13
        // 344: goto 34d
        // 347: bipush 1
        // 348: istore 11
        // 34a: goto 2fd
        // 34d: iload 9
        // 34f: ifne 355
        // 352: goto 2ba
        // 355: aload 1
        // 356: getfield com/mojang/blaze3d/opengl/GlRenderPass.uniforms Ljava/util/HashMap;
        // 359: aload 8
        // 35b: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 35e: checkcast com/mojang/blaze3d/buffers/GpuBufferSlice
        // 361: astore 14
        // 363: ldc_w 35345
        // 366: iload 13
        // 368: aload 14
        // 36a: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 36d: checkcast com/mojang/blaze3d/opengl/GlBuffer
        // 370: invokevirtual com/mojang/blaze3d/opengl/GlBuffer.handle ()I
        // 373: aload 14
        // 375: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.offset ()J
        // 378: aload 14
        // 37a: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.length ()J
        // 37d: invokestatic org/lwjgl/opengl/GL33C.glBindBufferRange (IIIJJ)V
        // 380: goto 4f6
        // 383: aload 10
        // 385: checkcast com/mojang/blaze3d/opengl/Uniform$Utb
        // 388: astore 14
        // 38a: aload 14
        // 38c: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.location ()I
        // 38f: istore 19
        // 391: iload 19
        // 393: istore 20
        // 395: bipush 1
        // 396: ifeq 3d1
        // 399: iload 19
        // 39b: istore 15
        // 39d: aload 14
        // 39f: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.samplerIndex ()I
        // 3a2: istore 19
        // 3a4: iload 19
        // 3a6: istore 20
        // 3a8: bipush 1
        // 3a9: ifeq 3d1
        // 3ac: iload 19
        // 3ae: istore 16
        // 3b0: aload 14
        // 3b2: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.format ()Lcom/mojang/blaze3d/GpuFormat;
        // 3b5: astore 19
        // 3b7: aload 19
        // 3b9: astore 17
        // 3bb: aload 14
        // 3bd: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.texture ()I
        // 3c0: istore 19
        // 3c2: iload 19
        // 3c4: istore 20
        // 3c6: bipush 1
        // 3c7: ifeq 3d1
        // 3ca: iload 19
        // 3cc: istore 18
        // 3ce: goto 3d7
        // 3d1: bipush 2
        // 3d2: istore 11
        // 3d4: goto 2fd
        // 3d7: iload 5
        // 3d9: ifne 3e1
        // 3dc: iload 9
        // 3de: ifeq 3e8
        // 3e1: iload 15
        // 3e3: iload 16
        // 3e5: invokestatic com/mojang/blaze3d/opengl/GlStateManager._glUniform1i (II)V
        // 3e8: ldc_w 33984
        // 3eb: iload 16
        // 3ed: iadd
        // 3ee: invokestatic com/mojang/blaze3d/opengl/GlStateManager._activeTexture (I)V
        // 3f1: ldc_w 35882
        // 3f4: iload 18
        // 3f6: invokestatic org/lwjgl/opengl/GL33C.glBindTexture (II)V
        // 3f9: iload 9
        // 3fb: ifeq 4f6
        // 3fe: aload 1
        // 3ff: getfield com/mojang/blaze3d/opengl/GlRenderPass.uniforms Ljava/util/HashMap;
        // 402: aload 8
        // 404: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 407: checkcast com/mojang/blaze3d/buffers/GpuBufferSlice
        // 40a: astore 19
        // 40c: ldc_w 35882
        // 40f: aload 17
        // 411: invokestatic com/mojang/blaze3d/opengl/GlConst.toGlInternalId (Lcom/mojang/blaze3d/GpuFormat;)I
        // 414: aload 19
        // 416: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 419: checkcast com/mojang/blaze3d/opengl/GlBuffer
        // 41c: invokevirtual com/mojang/blaze3d/opengl/GlBuffer.handle ()I
        // 41f: invokestatic org/lwjgl/opengl/GL33C.glTexBuffer (III)V
        // 422: goto 4f6
        // 425: aload 10
        // 427: checkcast com/mojang/blaze3d/opengl/Uniform$Sampler
        // 42a: astore 19
        // 42c: aload 19
        // 42e: invokevirtual com/mojang/blaze3d/opengl/Uniform$Sampler.location ()I
        // 431: istore 22
        // 433: iload 22
        // 435: istore 23
        // 437: bipush 1
        // 438: ifeq 455
        // 43b: iload 22
        // 43d: istore 20
        // 43f: aload 19
        // 441: invokevirtual com/mojang/blaze3d/opengl/Uniform$Sampler.samplerIndex ()I
        // 444: istore 22
        // 446: iload 22
        // 448: istore 23
        // 44a: bipush 1
        // 44b: ifeq 455
        // 44e: iload 22
        // 450: istore 21
        // 452: goto 45b
        // 455: bipush 3
        // 456: istore 11
        // 458: goto 2fd
        // 45b: aload 1
        // 45c: getfield com/mojang/blaze3d/opengl/GlRenderPass.samplers Ljava/util/HashMap;
        // 45f: aload 8
        // 461: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 464: checkcast com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler
        // 467: astore 22
        // 469: aload 22
        // 46b: ifnonnull 471
        // 46e: goto 2ba
        // 471: aload 22
        // 473: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.view ()Lcom/mojang/blaze3d/opengl/GlTextureView;
        // 476: astore 23
        // 478: iload 5
        // 47a: ifne 482
        // 47d: iload 9
        // 47f: ifeq 489
        // 482: iload 20
        // 484: iload 21
        // 486: invokestatic com/mojang/blaze3d/opengl/GlStateManager._glUniform1i (II)V
        // 489: ldc_w 33984
        // 48c: iload 21
        // 48e: iadd
        // 48f: invokestatic com/mojang/blaze3d/opengl/GlStateManager._activeTexture (I)V
        // 492: aload 23
        // 494: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 497: astore 24
        // 499: aload 24
        // 49b: invokevirtual com/mojang/blaze3d/opengl/GlTexture.usage ()I
        // 49e: bipush 16
        // 4a0: iand
        // 4a1: ifeq 4b7
        // 4a4: ldc_w 34067
        // 4a7: istore 25
        // 4a9: ldc_w 34067
        // 4ac: aload 24
        // 4ae: getfield com/mojang/blaze3d/opengl/GlTexture.id I
        // 4b1: invokestatic org/lwjgl/opengl/GL33C.glBindTexture (II)V
        // 4b4: goto 4c4
        // 4b7: sipush 3553
        // 4ba: istore 25
        // 4bc: aload 24
        // 4be: getfield com/mojang/blaze3d/opengl/GlTexture.id I
        // 4c1: invokestatic com/mojang/blaze3d/opengl/GlStateManager._bindTexture (I)V
        // 4c4: iload 21
        // 4c6: aload 22
        // 4c8: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.sampler ()Lcom/mojang/blaze3d/opengl/GlSampler;
        // 4cb: invokevirtual com/mojang/blaze3d/opengl/GlSampler.getId ()I
        // 4ce: invokestatic org/lwjgl/opengl/GL33C.glBindSampler (II)V
        // 4d1: iload 25
        // 4d3: ldc_w 33084
        // 4d6: aload 23
        // 4d8: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.baseMipLevel ()I
        // 4db: invokestatic com/mojang/blaze3d/opengl/GlStateManager._texParameter (III)V
        // 4de: iload 25
        // 4e0: ldc_w 33085
        // 4e3: aload 23
        // 4e5: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.baseMipLevel ()I
        // 4e8: aload 23
        // 4ea: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.mipLevels ()I
        // 4ed: iadd
        // 4ee: bipush 1
        // 4ef: isub
        // 4f0: invokestatic com/mojang/blaze3d/opengl/GlStateManager._texParameter (III)V
        // 4f3: goto 4f6
        // 4f6: goto 2ba
        // 4f9: aload 1
        // 4fa: getfield com/mojang/blaze3d/opengl/GlRenderPass.dirtyUniforms Ljava/util/Set;
        // 4fd: invokeinterface java/util/Set.clear ()V 1
        // 502: aload 1
        // 503: getfield com/mojang/blaze3d/opengl/GlRenderPass.colorAttachmentCount I
        // 506: newarray 10
        // 508: astore 6
        // 50a: bipush 0
        // 50b: istore 7
        // 50d: iload 7
        // 50f: aload 1
        // 510: getfield com/mojang/blaze3d/opengl/GlRenderPass.colorAttachmentCount I
        // 513: if_icmpge 527
        // 516: aload 6
        // 518: iload 7
        // 51a: ldc_w 36064
        // 51d: iload 7
        // 51f: iadd
        // 520: iastore
        // 521: iinc 7 1
        // 524: goto 50d
        // 527: aload 6
        // 529: invokestatic org/lwjgl/opengl/GL33C.glDrawBuffers ([I)V
        // 52c: aload 1
        // 52d: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.isScissorEnabled ()Z
        // 530: ifeq 54c
        // 533: invokestatic com/mojang/blaze3d/opengl/GlStateManager._enableScissorTest ()V
        // 536: aload 1
        // 537: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorX ()I
        // 53a: aload 1
        // 53b: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorY ()I
        // 53e: aload 1
        // 53f: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorWidth ()I
        // 542: aload 1
        // 543: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorHeight ()I
        // 546: invokestatic com/mojang/blaze3d/opengl/GlStateManager._scissorBox (IIII)V
        // 549: goto 54f
        // 54c: invokestatic com/mojang/blaze3d/opengl/GlStateManager._disableScissorTest ()V
        // 54f: bipush 1
        // 550: ireturn
        // 551: astore 7
        // 553: new java/lang/MatchException
        // 556: dup
        // 557: aload 7
        // 559: invokevirtual java/lang/Throwable.toString ()Ljava/lang/String;
        // 55c: aload 7
        // 55e: invokespecial java/lang/MatchException.<init> (Ljava/lang/String;Ljava/lang/Throwable;)V
        // 561: athrow
        // try (313 -> 314): 546 java/lang/Throwable
        // try (350 -> 351): 546 java/lang/Throwable
        // try (359 -> 360): 546 java/lang/Throwable
        // try (368 -> 369): 546 java/lang/Throwable
        // try (373 -> 374): 546 java/lang/Throwable
        // try (420 -> 421): 546 java/lang/Throwable
        // try (429 -> 430): 546 java/lang/Throwable
    }

    private void applyPipelineState(final RenderPipeline pipeline) {
        if (this.lastPipeline != pipeline) {
            this.lastPipeline = pipeline;
            DepthStencilState depthStencilState = pipeline.getDepthStencilState();
            if (depthStencilState != null) {
                GlStateManager._enableDepthTest();
                GlStateManager._depthFunc(GlConst.toGl(depthStencilState.depthTest()));
                GlStateManager._depthMask(depthStencilState.writeDepth());
                if (depthStencilState.depthBiasConstant() == 0.0F && depthStencilState.depthBiasScaleFactor() == 0.0F) {
                    GlStateManager._disablePolygonOffset();
                } else {
                    GlStateManager._polygonOffset(depthStencilState.depthBiasScaleFactor(), depthStencilState.depthBiasConstant());
                    GlStateManager._enablePolygonOffset();
                }
            } else {
                GlStateManager._disableDepthTest();
                GlStateManager._depthMask(false);
                GlStateManager._disablePolygonOffset();
            }

            if (pipeline.isCull()) {
                GlStateManager._enableCull();
            } else {
                GlStateManager._disableCull();
            }

            ColorTargetState[] colorTargetStates = pipeline.getColorTargetStates();

            for (int i = 0; i < colorTargetStates.length; i++) {
                ColorTargetState state = colorTargetStates[i];
                if (state != null) {
                    if (state.blendFunction().isPresent()) {
                        GlStateManager._enableBlend(i);
                        BlendFunction blendFunction = state.blendFunction().get();
                        GlStateManager._blendFuncSeparate(
                            GlConst.toGl(blendFunction.color().sourceFactor()),
                            GlConst.toGl(blendFunction.color().destFactor()),
                            GlConst.toGl(blendFunction.alpha().sourceFactor()),
                            GlConst.toGl(blendFunction.alpha().destFactor())
                        );
                        GlStateManager._blendEquationSeparate(GlConst.toGl(blendFunction.color().op()), GlConst.toGl(blendFunction.alpha().op()));
                    } else {
                        GlStateManager._disableBlend(i);
                    }
                }
            }

            GlStateManager._polygonMode(1032, GlConst.toGl(pipeline.getPolygonMode()));

            for (int ix = 0; ix < colorTargetStates.length; ix++) {
                ColorTargetState state = colorTargetStates[ix];
                if (state != null) {
                    GlStateManager._colorMask(ix, state.writeMask());
                }
            }
        }
    }

    @Override
    public void submitRenderPass() {
        GlStateManager._glBindFramebuffer(36160, 0);
        this.device.debugLabels().popDebugGroup();
    }

    @Override
    public void writeTimestamp(final GpuQueryPool pool, final int index) {
        ((GlQueryPool)pool).writeTimestamp(index);
    }
}

