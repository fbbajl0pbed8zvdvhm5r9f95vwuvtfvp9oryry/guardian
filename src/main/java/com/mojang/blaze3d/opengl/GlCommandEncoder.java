package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoderBackend;
import com.mojang.blaze3d.systems.GpuQueryPool;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderPassBackend;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.ScissorState;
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
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
class GlCommandEncoder implements CommandEncoderBackend {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final GlDevice device;
    private final int readFbo;
    private final int drawFbo;
    private @Nullable RenderPipeline lastPipeline;
    private @Nullable GlProgram lastProgram;

    protected GlCommandEncoder(final GlDevice device) {
        this.device = device;
        this.readFbo = device.directStateAccess().createFrameBufferObject();
        this.drawFbo = device.directStateAccess().createFrameBufferObject();
    }

    @Override
    public void submit() {
    }

    @Override
    public RenderPassBackend createRenderPass(
        final Supplier<String> label,
        final GpuTextureView colorTexture,
        final OptionalInt clearColor,
        final @Nullable GpuTextureView depthTexture,
        final OptionalDouble clearDepth,
        final RenderPass.RenderArea renderArea
    ) {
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

        boolean needsScissor = !renderArea.fillsTexture(colorTexture);
        if (clearMask != 0) {
            if (needsScissor) {
                GlStateManager._enableScissorTest();
                GlStateManager._scissorBox(renderArea.x(), renderArea.y(), renderArea.width(), renderArea.height());
            } else {
                GlStateManager._disableScissorTest();
            }

            GlStateManager._depthMask(true);
            GlStateManager._colorMask(15);
            GlStateManager._clear(clearMask);
        }

        GlStateManager._viewport(0, 0, colorTexture.getWidth(0), colorTexture.getHeight(0));
        this.lastPipeline = null;
        ScissorState scissorState = new ScissorState();
        if (needsScissor) {
            scissorState.enable(renderArea.x(), renderArea.y(), renderArea.width(), renderArea.height());
        }

        return new GlRenderPass(this, this.device, depthTexture != null, scissorState);
    }

    @Override
    public void clearColorTexture(final GpuTexture colorTexture, final int clearColor) {
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)colorTexture).id, 0, 0, 36160);
        GL11.glClearColor(ARGB.redFloat(clearColor), ARGB.greenFloat(clearColor), ARGB.blueFloat(clearColor), ARGB.alphaFloat(clearColor));
        GlStateManager._disableScissorTest();
        GlStateManager._colorMask(15);
        GlStateManager._clear(16384);
        GlStateManager._glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearColorAndDepthTextures(final GpuTexture colorTexture, final int clearColor, final GpuTexture depthTexture, final double clearDepth) {
        int fbo = ((GlTexture)colorTexture).getFbo(this.device.directStateAccess(), depthTexture);
        GlStateManager._glBindFramebuffer(36160, fbo);
        GlStateManager._disableScissorTest();
        GL11.glClearDepth(clearDepth);
        GL11.glClearColor(ARGB.redFloat(clearColor), ARGB.greenFloat(clearColor), ARGB.blueFloat(clearColor), ARGB.alphaFloat(clearColor));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(15);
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
        int fbo = ((GlTexture)colorTexture).getFbo(this.device.directStateAccess(), depthTexture);
        GlStateManager._glBindFramebuffer(36160, fbo);
        GlStateManager._scissorBox(regionX, regionY, regionWidth, regionHeight);
        GlStateManager._enableScissorTest();
        GL11.glClearDepth(clearDepth);
        GL11.glClearColor(ARGB.redFloat(clearColor), ARGB.greenFloat(clearColor), ARGB.blueFloat(clearColor), ARGB.alphaFloat(clearColor));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(15);
        GlStateManager._clear(16640);
        GlStateManager._glBindFramebuffer(36160, 0);
    }

    @Override
    public void clearDepthTexture(final GpuTexture depthTexture, final double clearDepth) {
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
    public void writeToBuffer(final GpuBufferSlice slice, final ByteBuffer data) {
        GlBuffer buffer = (GlBuffer)slice.buffer();
        this.device.directStateAccess().bufferSubData(buffer.handle, slice.offset(), data, buffer.usage());
    }

    @Override
    public GpuBuffer.MappedView mapBuffer(final GpuBufferSlice slice, final boolean read, final boolean write) {
        GlBuffer buffer = (GlBuffer)slice.buffer();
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
        GlBuffer sourceBuffer = (GlBuffer)source.buffer();
        GlBuffer targetBuffer = (GlBuffer)target.buffer();
        this.device.directStateAccess().copyBufferSubData(sourceBuffer.handle, targetBuffer.handle, source.offset(), target.offset(), source.length());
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

    public void presentTexture(final GpuTextureView textureView) {
        GlStateManager._disableScissorTest();
        GlStateManager._viewport(0, 0, textureView.getWidth(0), textureView.getHeight(0));
        GlStateManager._depthMask(true);
        GlStateManager._colorMask(15);
        this.device.directStateAccess().bindFrameBufferTextures(this.drawFbo, ((GlTexture)textureView.texture()).glId(), 0, 0, 0);
        this.device
            .directStateAccess()
            .blitFrameBuffers(
                this.drawFbo, 0, 0, 0, textureView.getWidth(0), textureView.getHeight(0), 0, 0, textureView.getWidth(0), textureView.getHeight(0), 16384, 9728
            );
    }

    @Override
    public GpuFence createFence() {
        return new GlFence();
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

                this.drawFromBuffers(renderPass, draw.baseVertex(), draw.firstIndex(), draw.indexCount(), indexType, renderPass.pipeline, 1);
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
        // 003: ifeq 24f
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
        // 049: ifeq 150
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
        // 098: aload 4
        // 09a: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.type ()Lcom/mojang/blaze3d/shaders/UniformType;
        // 09d: getstatic com/mojang/blaze3d/shaders/UniformType.UNIFORM_BUFFER Lcom/mojang/blaze3d/shaders/UniformType;
        // 0a0: if_acmpne 0e1
        // 0a3: aload 5
        // 0a5: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 0a8: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.isClosed ()Z
        // 0ab: ifeq 0c0
        // 0ae: new java/lang/IllegalStateException
        // 0b1: dup
        // 0b2: aload 4
        // 0b4: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 0b7: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Uniform buffer \u0001 is already closed" ]
        // 0bc: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 0bf: athrow
        // 0c0: aload 5
        // 0c2: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 0c5: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.usage ()I
        // 0c8: sipush 128
        // 0cb: iand
        // 0cc: ifne 0e1
        // 0cf: new java/lang/IllegalStateException
        // 0d2: dup
        // 0d3: aload 4
        // 0d5: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 0d8: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Uniform buffer \u0001 must have GpuBuffer.USAGE_UNIFORM" ]
        // 0dd: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 0e0: athrow
        // 0e1: aload 4
        // 0e3: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.type ()Lcom/mojang/blaze3d/shaders/UniformType;
        // 0e6: getstatic com/mojang/blaze3d/shaders/UniformType.TEXEL_BUFFER Lcom/mojang/blaze3d/shaders/UniformType;
        // 0e9: if_acmpne 14d
        // 0ec: aload 5
        // 0ee: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.offset ()J
        // 0f1: lconst_0
        // 0f2: lcmp
        // 0f3: ifne 107
        // 0f6: aload 5
        // 0f8: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.length ()J
        // 0fb: aload 5
        // 0fd: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 100: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.size ()J
        // 103: lcmp
        // 104: ifeq 112
        // 107: new java/lang/IllegalStateException
        // 10a: dup
        // 10b: ldc_w "Uniform texel buffers do not support a slice of a buffer, must be entire buffer"
        // 10e: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 111: athrow
        // 112: aload 5
        // 114: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 117: invokevirtual com/mojang/blaze3d/buffers/GpuBuffer.usage ()I
        // 11a: sipush 256
        // 11d: iand
        // 11e: ifne 133
        // 121: new java/lang/IllegalStateException
        // 124: dup
        // 125: aload 4
        // 127: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 12a: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Uniform texel buffer \u0001 must have GpuBuffer.USAGE_UNIFORM_TEXEL_BUFFER" ]
        // 12f: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 132: athrow
        // 133: aload 4
        // 135: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.gpuFormat ()Lcom/mojang/blaze3d/GpuFormat;
        // 138: ifnonnull 14d
        // 13b: new java/lang/IllegalStateException
        // 13e: dup
        // 13f: aload 4
        // 141: invokevirtual com/mojang/blaze3d/pipeline/BindGroupLayout$UniformDescription.name ()Ljava/lang/String;
        // 144: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Invalid uniform texel buffer \u0001 (missing a texture format)" ]
        // 149: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 14c: athrow
        // 14d: goto 043
        // 150: aload 1
        // 151: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 154: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 157: invokevirtual com/mojang/blaze3d/opengl/GlProgram.getUniforms ()Ljava/util/Map;
        // 15a: invokeinterface java/util/Map.entrySet ()Ljava/util/Set; 1
        // 15f: invokeinterface java/util/Set.iterator ()Ljava/util/Iterator; 1
        // 164: astore 3
        // 165: aload 3
        // 166: invokeinterface java/util/Iterator.hasNext ()Z 1
        // 16b: ifeq 223
        // 16e: aload 3
        // 16f: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
        // 174: checkcast java/util/Map$Entry
        // 177: astore 4
        // 179: aload 4
        // 17b: invokeinterface java/util/Map$Entry.getValue ()Ljava/lang/Object; 1
        // 180: instanceof com/mojang/blaze3d/opengl/Uniform$Sampler
        // 183: ifeq 220
        // 186: aload 4
        // 188: invokeinterface java/util/Map$Entry.getKey ()Ljava/lang/Object; 1
        // 18d: checkcast java/lang/String
        // 190: astore 5
        // 192: aload 1
        // 193: getfield com/mojang/blaze3d/opengl/GlRenderPass.samplers Ljava/util/HashMap;
        // 196: aload 5
        // 198: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 19b: checkcast com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler
        // 19e: astore 6
        // 1a0: aload 6
        // 1a2: ifnonnull 1b4
        // 1a5: new java/lang/IllegalStateException
        // 1a8: dup
        // 1a9: aload 5
        // 1ab: invokedynamic makeConcatWithConstants (Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Missing sampler \u0001" ]
        // 1b0: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 1b3: athrow
        // 1b4: aload 6
        // 1b6: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.view ()Lcom/mojang/blaze3d/opengl/GlTextureView;
        // 1b9: astore 7
        // 1bb: aload 7
        // 1bd: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.isClosed ()Z
        // 1c0: ifeq 1da
        // 1c3: new java/lang/IllegalStateException
        // 1c6: dup
        // 1c7: aload 5
        // 1c9: aload 7
        // 1cb: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1ce: invokevirtual com/mojang/blaze3d/opengl/GlTexture.getLabel ()Ljava/lang/String;
        // 1d1: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Texture view \u0001 (\u0001) has been closed!" ]
        // 1d6: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 1d9: athrow
        // 1da: aload 7
        // 1dc: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1df: invokevirtual com/mojang/blaze3d/opengl/GlTexture.usage ()I
        // 1e2: bipush 4
        // 1e3: iand
        // 1e4: ifne 1fe
        // 1e7: new java/lang/IllegalStateException
        // 1ea: dup
        // 1eb: aload 5
        // 1ed: aload 7
        // 1ef: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 1f2: invokevirtual com/mojang/blaze3d/opengl/GlTexture.getLabel ()Ljava/lang/String;
        // 1f5: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Texture view \u0001 (\u0001) must have USAGE_TEXTURE_BINDING!" ]
        // 1fa: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 1fd: athrow
        // 1fe: aload 6
        // 200: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.sampler ()Lcom/mojang/blaze3d/opengl/GlSampler;
        // 203: invokevirtual com/mojang/blaze3d/opengl/GlSampler.isClosed ()Z
        // 206: ifeq 220
        // 209: new java/lang/IllegalStateException
        // 20c: dup
        // 20d: aload 5
        // 20f: aload 7
        // 211: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 214: invokevirtual com/mojang/blaze3d/opengl/GlTexture.getLabel ()Ljava/lang/String;
        // 217: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "Sampler for \u0001 (\u0001) has been closed!" ]
        // 21c: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
        // 21f: athrow
        // 220: goto 165
        // 223: aload 1
        // 224: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 227: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 22a: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline.wantsDepthTexture ()Z
        // 22d: ifeq 265
        // 230: aload 1
        // 231: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.hasDepthTexture ()Z
        // 234: ifne 265
        // 237: getstatic com/mojang/blaze3d/opengl/GlCommandEncoder.LOGGER Lorg/slf4j/Logger;
        // 23a: ldc_w "Render pipeline {} wants a depth texture but none was provided - this is probably a bug"
        // 23d: aload 1
        // 23e: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 241: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 244: invokevirtual com/mojang/blaze3d/pipeline/RenderPipeline.getLocation ()Lnet/minecraft/resources/Identifier;
        // 247: invokeinterface org/slf4j/Logger.warn (Ljava/lang/String;Ljava/lang/Object;)V 3
        // 24c: goto 265
        // 24f: aload 1
        // 250: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 253: ifnull 263
        // 256: aload 1
        // 257: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 25a: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 25d: getstatic com/mojang/blaze3d/opengl/GlProgram.INVALID_PROGRAM Lcom/mojang/blaze3d/opengl/GlProgram;
        // 260: if_acmpne 265
        // 263: bipush 0
        // 264: ireturn
        // 265: aload 1
        // 266: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 269: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.info ()Lcom/mojang/blaze3d/pipeline/RenderPipeline;
        // 26c: astore 3
        // 26d: aload 1
        // 26e: getfield com/mojang/blaze3d/opengl/GlRenderPass.pipeline Lcom/mojang/blaze3d/opengl/GlRenderPipeline;
        // 271: invokevirtual com/mojang/blaze3d/opengl/GlRenderPipeline.program ()Lcom/mojang/blaze3d/opengl/GlProgram;
        // 274: astore 4
        // 276: aload 0
        // 277: aload 3
        // 278: invokevirtual com/mojang/blaze3d/opengl/GlCommandEncoder.applyPipelineState (Lcom/mojang/blaze3d/pipeline/RenderPipeline;)V
        // 27b: aload 0
        // 27c: getfield com/mojang/blaze3d/opengl/GlCommandEncoder.lastProgram Lcom/mojang/blaze3d/opengl/GlProgram;
        // 27f: aload 4
        // 281: if_acmpeq 288
        // 284: bipush 1
        // 285: goto 289
        // 288: bipush 0
        // 289: istore 5
        // 28b: iload 5
        // 28d: ifeq 29e
        // 290: aload 4
        // 292: invokevirtual com/mojang/blaze3d/opengl/GlProgram.getProgramId ()I
        // 295: invokestatic com/mojang/blaze3d/opengl/GlStateManager._glUseProgram (I)V
        // 298: aload 0
        // 299: aload 4
        // 29b: putfield com/mojang/blaze3d/opengl/GlCommandEncoder.lastProgram Lcom/mojang/blaze3d/opengl/GlProgram;
        // 29e: aload 4
        // 2a0: invokevirtual com/mojang/blaze3d/opengl/GlProgram.getUniforms ()Ljava/util/Map;
        // 2a3: invokeinterface java/util/Map.entrySet ()Ljava/util/Set; 1
        // 2a8: invokeinterface java/util/Set.iterator ()Ljava/util/Iterator; 1
        // 2ad: astore 6
        // 2af: aload 6
        // 2b1: invokeinterface java/util/Iterator.hasNext ()Z 1
        // 2b6: ifeq 4ed
        // 2b9: aload 6
        // 2bb: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
        // 2c0: checkcast java/util/Map$Entry
        // 2c3: astore 7
        // 2c5: aload 7
        // 2c7: invokeinterface java/util/Map$Entry.getKey ()Ljava/lang/Object; 1
        // 2cc: checkcast java/lang/String
        // 2cf: astore 8
        // 2d1: aload 1
        // 2d2: getfield com/mojang/blaze3d/opengl/GlRenderPass.dirtyUniforms Ljava/util/Set;
        // 2d5: aload 8
        // 2d7: invokeinterface java/util/Set.contains (Ljava/lang/Object;)Z 2
        // 2dc: istore 9
        // 2de: aload 7
        // 2e0: invokeinterface java/util/Map$Entry.getValue ()Ljava/lang/Object; 1
        // 2e5: checkcast com/mojang/blaze3d/opengl/Uniform
        // 2e8: dup
        // 2e9: invokestatic java/util/Objects.requireNonNull (Ljava/lang/Object;)Ljava/lang/Object;
        // 2ec: pop
        // 2ed: astore 10
        // 2ef: bipush 0
        // 2f0: istore 11
        // 2f2: aload 10
        // 2f4: iload 11
        // 2f6: invokedynamic typeSwitch (Lcom/mojang/blaze3d/opengl/Uniform;I)I bsm=java/lang/runtime/SwitchBootstraps.typeSwitch (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ com/mojang/blaze3d/opengl/Uniform$Ubo, com/mojang/blaze3d/opengl/Uniform$Utb, com/mojang/blaze3d/opengl/Uniform$Sampler ]
        // 2fb: tableswitch 25 0 2 35 124 286
        // 314: new java/lang/MatchException
        // 317: dup
        // 318: aconst_null
        // 319: aconst_null
        // 31a: invokespecial java/lang/MatchException.<init> (Ljava/lang/String;Ljava/lang/Throwable;)V
        // 31d: athrow
        // 31e: aload 10
        // 320: checkcast com/mojang/blaze3d/opengl/Uniform$Ubo
        // 323: astore 12
        // 325: aload 12
        // 327: invokevirtual com/mojang/blaze3d/opengl/Uniform$Ubo.blockBinding ()I
        // 32a: istore 14
        // 32c: iload 14
        // 32e: istore 15
        // 330: bipush 1
        // 331: ifeq 33b
        // 334: iload 14
        // 336: istore 13
        // 338: goto 341
        // 33b: bipush 1
        // 33c: istore 11
        // 33e: goto 2f2
        // 341: iload 9
        // 343: ifne 349
        // 346: goto 2af
        // 349: aload 1
        // 34a: getfield com/mojang/blaze3d/opengl/GlRenderPass.uniforms Ljava/util/HashMap;
        // 34d: aload 8
        // 34f: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 352: checkcast com/mojang/blaze3d/buffers/GpuBufferSlice
        // 355: astore 14
        // 357: ldc_w 35345
        // 35a: iload 13
        // 35c: aload 14
        // 35e: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 361: checkcast com/mojang/blaze3d/opengl/GlBuffer
        // 364: getfield com/mojang/blaze3d/opengl/GlBuffer.handle I
        // 367: aload 14
        // 369: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.offset ()J
        // 36c: aload 14
        // 36e: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.length ()J
        // 371: invokestatic org/lwjgl/opengl/GL32.glBindBufferRange (IIIJJ)V
        // 374: goto 4ea
        // 377: aload 10
        // 379: checkcast com/mojang/blaze3d/opengl/Uniform$Utb
        // 37c: astore 14
        // 37e: aload 14
        // 380: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.location ()I
        // 383: istore 19
        // 385: iload 19
        // 387: istore 20
        // 389: bipush 1
        // 38a: ifeq 3c5
        // 38d: iload 19
        // 38f: istore 15
        // 391: aload 14
        // 393: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.samplerIndex ()I
        // 396: istore 19
        // 398: iload 19
        // 39a: istore 20
        // 39c: bipush 1
        // 39d: ifeq 3c5
        // 3a0: iload 19
        // 3a2: istore 16
        // 3a4: aload 14
        // 3a6: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.format ()Lcom/mojang/blaze3d/GpuFormat;
        // 3a9: astore 19
        // 3ab: aload 19
        // 3ad: astore 17
        // 3af: aload 14
        // 3b1: invokevirtual com/mojang/blaze3d/opengl/Uniform$Utb.texture ()I
        // 3b4: istore 19
        // 3b6: iload 19
        // 3b8: istore 20
        // 3ba: bipush 1
        // 3bb: ifeq 3c5
        // 3be: iload 19
        // 3c0: istore 18
        // 3c2: goto 3cb
        // 3c5: bipush 2
        // 3c6: istore 11
        // 3c8: goto 2f2
        // 3cb: iload 5
        // 3cd: ifne 3d5
        // 3d0: iload 9
        // 3d2: ifeq 3dc
        // 3d5: iload 15
        // 3d7: iload 16
        // 3d9: invokestatic com/mojang/blaze3d/opengl/GlStateManager._glUniform1i (II)V
        // 3dc: ldc_w 33984
        // 3df: iload 16
        // 3e1: iadd
        // 3e2: invokestatic com/mojang/blaze3d/opengl/GlStateManager._activeTexture (I)V
        // 3e5: ldc_w 35882
        // 3e8: iload 18
        // 3ea: invokestatic org/lwjgl/opengl/GL11C.glBindTexture (II)V
        // 3ed: iload 9
        // 3ef: ifeq 4ea
        // 3f2: aload 1
        // 3f3: getfield com/mojang/blaze3d/opengl/GlRenderPass.uniforms Ljava/util/HashMap;
        // 3f6: aload 8
        // 3f8: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 3fb: checkcast com/mojang/blaze3d/buffers/GpuBufferSlice
        // 3fe: astore 19
        // 400: ldc_w 35882
        // 403: aload 17
        // 405: invokestatic com/mojang/blaze3d/opengl/GlConst.toGlInternalId (Lcom/mojang/blaze3d/GpuFormat;)I
        // 408: aload 19
        // 40a: invokevirtual com/mojang/blaze3d/buffers/GpuBufferSlice.buffer ()Lcom/mojang/blaze3d/buffers/GpuBuffer;
        // 40d: checkcast com/mojang/blaze3d/opengl/GlBuffer
        // 410: getfield com/mojang/blaze3d/opengl/GlBuffer.handle I
        // 413: invokestatic org/lwjgl/opengl/GL31.glTexBuffer (III)V
        // 416: goto 4ea
        // 419: aload 10
        // 41b: checkcast com/mojang/blaze3d/opengl/Uniform$Sampler
        // 41e: astore 19
        // 420: aload 19
        // 422: invokevirtual com/mojang/blaze3d/opengl/Uniform$Sampler.location ()I
        // 425: istore 22
        // 427: iload 22
        // 429: istore 23
        // 42b: bipush 1
        // 42c: ifeq 449
        // 42f: iload 22
        // 431: istore 20
        // 433: aload 19
        // 435: invokevirtual com/mojang/blaze3d/opengl/Uniform$Sampler.samplerIndex ()I
        // 438: istore 22
        // 43a: iload 22
        // 43c: istore 23
        // 43e: bipush 1
        // 43f: ifeq 449
        // 442: iload 22
        // 444: istore 21
        // 446: goto 44f
        // 449: bipush 3
        // 44a: istore 11
        // 44c: goto 2f2
        // 44f: aload 1
        // 450: getfield com/mojang/blaze3d/opengl/GlRenderPass.samplers Ljava/util/HashMap;
        // 453: aload 8
        // 455: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object;
        // 458: checkcast com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler
        // 45b: astore 22
        // 45d: aload 22
        // 45f: ifnonnull 465
        // 462: goto 2af
        // 465: aload 22
        // 467: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.view ()Lcom/mojang/blaze3d/opengl/GlTextureView;
        // 46a: astore 23
        // 46c: iload 5
        // 46e: ifne 476
        // 471: iload 9
        // 473: ifeq 47d
        // 476: iload 20
        // 478: iload 21
        // 47a: invokestatic com/mojang/blaze3d/opengl/GlStateManager._glUniform1i (II)V
        // 47d: ldc_w 33984
        // 480: iload 21
        // 482: iadd
        // 483: invokestatic com/mojang/blaze3d/opengl/GlStateManager._activeTexture (I)V
        // 486: aload 23
        // 488: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.texture ()Lcom/mojang/blaze3d/opengl/GlTexture;
        // 48b: astore 24
        // 48d: aload 24
        // 48f: invokevirtual com/mojang/blaze3d/opengl/GlTexture.usage ()I
        // 492: bipush 16
        // 494: iand
        // 495: ifeq 4ab
        // 498: ldc_w 34067
        // 49b: istore 25
        // 49d: ldc_w 34067
        // 4a0: aload 24
        // 4a2: getfield com/mojang/blaze3d/opengl/GlTexture.id I
        // 4a5: invokestatic org/lwjgl/opengl/GL11.glBindTexture (II)V
        // 4a8: goto 4b8
        // 4ab: sipush 3553
        // 4ae: istore 25
        // 4b0: aload 24
        // 4b2: getfield com/mojang/blaze3d/opengl/GlTexture.id I
        // 4b5: invokestatic com/mojang/blaze3d/opengl/GlStateManager._bindTexture (I)V
        // 4b8: iload 21
        // 4ba: aload 22
        // 4bc: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass$TextureViewAndSampler.sampler ()Lcom/mojang/blaze3d/opengl/GlSampler;
        // 4bf: invokevirtual com/mojang/blaze3d/opengl/GlSampler.getId ()I
        // 4c2: invokestatic org/lwjgl/opengl/GL33C.glBindSampler (II)V
        // 4c5: iload 25
        // 4c7: ldc_w 33084
        // 4ca: aload 23
        // 4cc: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.baseMipLevel ()I
        // 4cf: invokestatic com/mojang/blaze3d/opengl/GlStateManager._texParameter (III)V
        // 4d2: iload 25
        // 4d4: ldc_w 33085
        // 4d7: aload 23
        // 4d9: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.baseMipLevel ()I
        // 4dc: aload 23
        // 4de: invokevirtual com/mojang/blaze3d/opengl/GlTextureView.mipLevels ()I
        // 4e1: iadd
        // 4e2: bipush 1
        // 4e3: isub
        // 4e4: invokestatic com/mojang/blaze3d/opengl/GlStateManager._texParameter (III)V
        // 4e7: goto 4ea
        // 4ea: goto 2af
        // 4ed: aload 1
        // 4ee: getfield com/mojang/blaze3d/opengl/GlRenderPass.dirtyUniforms Ljava/util/Set;
        // 4f1: invokeinterface java/util/Set.clear ()V 1
        // 4f6: aload 1
        // 4f7: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.isScissorEnabled ()Z
        // 4fa: ifeq 516
        // 4fd: invokestatic com/mojang/blaze3d/opengl/GlStateManager._enableScissorTest ()V
        // 500: aload 1
        // 501: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorX ()I
        // 504: aload 1
        // 505: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorY ()I
        // 508: aload 1
        // 509: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorWidth ()I
        // 50c: aload 1
        // 50d: invokevirtual com/mojang/blaze3d/opengl/GlRenderPass.getScissorHeight ()I
        // 510: invokestatic com/mojang/blaze3d/opengl/GlStateManager._scissorBox (IIII)V
        // 513: goto 519
        // 516: invokestatic com/mojang/blaze3d/opengl/GlStateManager._disableScissorTest ()V
        // 519: bipush 1
        // 51a: ireturn
        // 51b: astore 6
        // 51d: new java/lang/MatchException
        // 520: dup
        // 521: aload 6
        // 523: invokevirtual java/lang/Throwable.toString ()Ljava/lang/String;
        // 526: aload 6
        // 528: invokespecial java/lang/MatchException.<init> (Ljava/lang/String;Ljava/lang/Throwable;)V
        // 52b: athrow
        // try (309 -> 310): 522 java/lang/Throwable
        // try (346 -> 347): 522 java/lang/Throwable
        // try (355 -> 356): 522 java/lang/Throwable
        // try (364 -> 365): 522 java/lang/Throwable
        // try (369 -> 370): 522 java/lang/Throwable
        // try (416 -> 417): 522 java/lang/Throwable
        // try (425 -> 426): 522 java/lang/Throwable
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

            if (pipeline.getColorTargetState().blendFunction().isPresent()) {
                GlStateManager._enableBlend();
                BlendFunction blendFunction = pipeline.getColorTargetState().blendFunction().get();
                GlStateManager._blendFuncSeparate(
                    GlConst.toGl(blendFunction.color().sourceFactor()),
                    GlConst.toGl(blendFunction.color().destFactor()),
                    GlConst.toGl(blendFunction.alpha().sourceFactor()),
                    GlConst.toGl(blendFunction.alpha().destFactor())
                );
                GlStateManager._blendEquationSeparate(GlConst.toGl(blendFunction.color().op()), GlConst.toGl(blendFunction.alpha().op()));
            } else {
                GlStateManager._disableBlend();
            }

            GlStateManager._polygonMode(1032, GlConst.toGl(pipeline.getPolygonMode()));
            GlStateManager._colorMask(pipeline.getColorTargetState().writeMask());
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

