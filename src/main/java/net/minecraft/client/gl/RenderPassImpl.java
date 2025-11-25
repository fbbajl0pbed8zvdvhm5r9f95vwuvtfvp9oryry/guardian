package net.minecraft.client.gl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.texture.GlTextureView;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class RenderPassImpl implements RenderPass {
    protected static final int field_57866 = 1;
    public static final boolean IS_DEVELOPMENT = SharedConstants.isDevelopment;
    private final GlCommandEncoder resourceManager;
    private final boolean hasDepth;
    private boolean closed;
    protected @Nullable CompiledShaderPipeline pipeline;
    protected final @Nullable GpuBuffer[] vertexBuffers = new GpuBuffer[1];
    protected @Nullable GpuBuffer indexBuffer;
    protected VertexFormat.IndexType indexType = VertexFormat.IndexType.INT;
    private final ScissorState scissorState = new ScissorState();
    protected final HashMap<String, GpuBufferSlice> simpleUniforms = new HashMap<>();
    protected final HashMap<String, RenderPassImpl.SamplerUniform> samplerUniforms = new HashMap<>();
    protected final Set<String> setSimpleUniforms = new HashSet<>();
    protected int debugGroupPushCount;

    public RenderPassImpl(GlCommandEncoder resourceManager, boolean hasDepth) {
        this.resourceManager = resourceManager;
        this.hasDepth = hasDepth;
    }

    public boolean hasDepth() {
        return this.hasDepth;
    }

    @Override
    public void pushDebugGroup(Supplier<String> labelGetter) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.debugGroupPushCount++;
        this.resourceManager.getBackend().getDebugLabelManager().pushDebugGroup(labelGetter);
    }

    @Override
    public void popDebugGroup() {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        if (this.debugGroupPushCount == 0) {
            throw new IllegalStateException("Can't pop more debug groups than was pushed!");
        }

        this.debugGroupPushCount--;
        this.resourceManager.getBackend().getDebugLabelManager().popDebugGroup();
    }

    @Override
    public void setPipeline(RenderPipeline pipeline) {
        if (this.pipeline == null || this.pipeline.info() != pipeline) {
            this.setSimpleUniforms.addAll(this.simpleUniforms.keySet());
            this.setSimpleUniforms.addAll(this.samplerUniforms.keySet());
        }

        this.pipeline = this.resourceManager.getBackend().compilePipelineCached(pipeline);
    }

    @Override
    public void bindTexture(String name, @Nullable GpuTextureView gpuTextureView, @Nullable GpuSampler sampler) {
        if (sampler == null) {
            this.samplerUniforms.remove(name);
        } else {
            this.samplerUniforms.put(name, new RenderPassImpl.SamplerUniform((GlTextureView)gpuTextureView, (GlSampler)sampler));
        }

        this.setSimpleUniforms.add(name);
    }

    @Override
    public void setUniform(String name, GpuBuffer buffer) {
        this.simpleUniforms.put(name, buffer.slice());
        this.setSimpleUniforms.add(name);
    }

    @Override
    public void setUniform(String name, GpuBufferSlice slice) {
        int i = this.resourceManager.getBackend().getUniformOffsetAlignment();
        if (slice.offset() % i > 0L) {
            throw new IllegalArgumentException("Uniform buffer offset must be aligned to " + i);
        }

        this.simpleUniforms.put(name, slice);
        this.setSimpleUniforms.add(name);
    }

    @Override
    public void enableScissor(int x, int y, int width, int height) {
        this.scissorState.enable(x, y, width, height);
    }

    @Override
    public void disableScissor() {
        this.scissorState.disable();
    }

    public boolean isScissorEnabled() {
        return this.scissorState.isEnabled();
    }

    public int getScissorX() {
        return this.scissorState.getX();
    }

    public int getScissorY() {
        return this.scissorState.getY();
    }

    public int getScissorWidth() {
        return this.scissorState.getWidth();
    }

    public int getScissorHeight() {
        return this.scissorState.getHeight();
    }

    @Override
    public void setVertexBuffer(int index, GpuBuffer buffer) {
        if (index >= 0 && index < 1) {
            this.vertexBuffers[index] = buffer;
        } else {
            throw new IllegalArgumentException("Vertex buffer slot is out of range: " + index);
        }
    }

    @Override
    public void setIndexBuffer(@Nullable GpuBuffer indexBuffer, VertexFormat.IndexType indexType) {
        this.indexBuffer = indexBuffer;
        this.indexType = indexType;
    }

    @Override
    public void drawIndexed(int baseVertex, int firstIndex, int count, int instanceCount) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.resourceManager.drawBoundObjectWithRenderPass(this, baseVertex, firstIndex, count, this.indexType, instanceCount);
    }

    @Override
    public <T> void drawMultipleIndexed(
        Collection<RenderPass.RenderObject<T>> objects,
        @Nullable GpuBuffer buffer,
        VertexFormat.@Nullable IndexType indexType,
        Collection<String> validationSkippedUniforms,
        T object
    ) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.resourceManager.drawObjectsWithRenderPass(this, objects, buffer, indexType, validationSkippedUniforms, object);
    }

    @Override
    public void draw(int offset, int count) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.resourceManager.drawBoundObjectWithRenderPass(this, offset, 0, count, null, 1);
    }

    @Override
    public void close() {
        if (!this.closed) {
            if (this.debugGroupPushCount > 0) {
                throw new IllegalStateException("Render pass had debug groups left open!");
            }

            this.closed = true;
            this.resourceManager.closePass();
        }
    }

    @Environment(EnvType.CLIENT)
    protected record SamplerUniform(GlTextureView view, GlSampler sampler) {
    }
}

