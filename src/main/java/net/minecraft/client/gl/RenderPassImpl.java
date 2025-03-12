package net.minecraft.client.gl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.ScissorState;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class RenderPassImpl implements RenderPass {
    protected static final int field_57866 = 1;
    public static final boolean IS_DEVELOPMENT = SharedConstants.isDevelopment;
    private final GlResourceManager resourceManager;
    private final boolean hasDepth;
    private boolean closed;
    @Nullable
    protected CompiledShaderPipeline pipeline;
    protected final GpuBuffer[] vertexBuffers = new GpuBuffer[1];
    @Nullable
    protected GpuBuffer indexBuffer;
    protected VertexFormat.IndexType indexType = VertexFormat.IndexType.INT;
    protected final ScissorState scissorState = new ScissorState();
    protected final HashMap<String, Object> simpleUniforms = new HashMap<>();
    protected final HashMap<String, GpuTexture> samplerUniforms = new HashMap<>();
    protected final Set<String> setSimpleUniforms = new HashSet<>();
    protected final Set<String> setSamplers = new HashSet<>();

    public RenderPassImpl(GlResourceManager resourceManager, boolean hasDepth) {
        this.resourceManager = resourceManager;
        this.hasDepth = hasDepth;
    }

    public boolean hasDepth() {
        return this.hasDepth;
    }

    @Override
    public void setPipeline(RenderPipeline pipeline) {
        if (this.pipeline == null || this.pipeline.info() != pipeline) {
            this.setSimpleUniforms.addAll(this.simpleUniforms.keySet());
            this.setSamplers.addAll(this.samplerUniforms.keySet());
        }

        this.pipeline = this.resourceManager.getBackend().compilePipelineCached(pipeline);
    }

    @Override
    public void bindSampler(String name, GpuTexture texture) {
        this.samplerUniforms.put(name, texture);
        this.setSamplers.add(name);
    }

    @Override
    public void setUniform(String name, int... values) {
        this.simpleUniforms.put(name, values);
        this.setSimpleUniforms.add(name);
    }

    @Override
    public void setUniform(String name, float... values) {
        this.simpleUniforms.put(name, values);
        this.setSimpleUniforms.add(name);
    }

    @Override
    public void setUniform(String name, Matrix4f matrix) {
        this.simpleUniforms.put(name, matrix.get(new float[16]));
        this.setSimpleUniforms.add(name);
    }

    @Override
    public void enableScissor(ScissorState scissor) {
        this.scissorState.copyFrom(scissor);
    }

    @Override
    public void enableScissor(int x, int y, int width, int height) {
        this.scissorState.enable(x, y, width, height);
    }

    @Override
    public void disableScissor() {
        this.scissorState.disable();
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
    public void drawIndexed(int offset, int count) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.resourceManager.drawBoundObjectWithRenderPass(this, offset, count, this.indexType);
    }

    @Override
    public void drawMultipleIndexed(Collection<RenderPass.RenderObject> objects, @Nullable GpuBuffer buffer, @Nullable VertexFormat.IndexType indexType) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.resourceManager.drawObjectsWithRenderPass(this, objects, buffer, indexType);
    }

    @Override
    public void draw(int offset, int count) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.resourceManager.drawBoundObjectWithRenderPass(this, offset, count, null);
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.resourceManager.closePass();
        }
    }
}

