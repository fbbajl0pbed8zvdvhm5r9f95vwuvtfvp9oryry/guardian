package com.mojang.blaze3d.opengl;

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
public class GlRenderPass implements RenderPass {
    protected static final int MAX_VERTEX_BUFFERS = 1;
    public static final boolean VALIDATION = SharedConstants.IS_RUNNING_IN_IDE;
    private final GlCommandEncoder encoder;
    private final boolean hasDepthTexture;
    private boolean closed;
    @Nullable
    protected GlRenderPipeline pipeline;
    protected final GpuBuffer[] vertexBuffers = new GpuBuffer[1];
    @Nullable
    protected GpuBuffer indexBuffer;
    protected VertexFormat.IndexType indexType = VertexFormat.IndexType.INT;
    protected final ScissorState scissorState = new ScissorState();
    protected final HashMap<String, Object> uniforms = new HashMap<>();
    protected final HashMap<String, GpuTexture> samplers = new HashMap<>();
    protected final Set<String> dirtyUniforms = new HashSet<>();
    protected final Set<String> dirtySamplers = new HashSet<>();

    public GlRenderPass(GlCommandEncoder encoder, boolean hasDepthTexture) {
        this.encoder = encoder;
        this.hasDepthTexture = hasDepthTexture;
    }

    public boolean hasDepthTexture() {
        return this.hasDepthTexture;
    }

    @Override
    public void setPipeline(RenderPipeline pipeline) {
        if (this.pipeline == null || this.pipeline.info() != pipeline) {
            this.dirtyUniforms.addAll(this.uniforms.keySet());
            this.dirtySamplers.addAll(this.samplers.keySet());
        }

        this.pipeline = this.encoder.getDevice().getOrCompilePipeline(pipeline);
    }

    @Override
    public void bindSampler(String name, GpuTexture texture) {
        this.samplers.put(name, texture);
        this.dirtySamplers.add(name);
    }

    @Override
    public void setUniform(String name, int... values) {
        this.uniforms.put(name, values);
        this.dirtyUniforms.add(name);
    }

    @Override
    public void setUniform(String name, float... values) {
        this.uniforms.put(name, values);
        this.dirtyUniforms.add(name);
    }

    @Override
    public void setUniform(String name, Matrix4f values) {
        this.uniforms.put(name, values.get(new float[16]));
        this.dirtyUniforms.add(name);
    }

    @Override
    public void enableScissor(ScissorState scissorState) {
        this.scissorState.copyFrom(scissorState);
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
    public void drawIndexed(int firstIndex, int indexCount) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.encoder.executeDraw(this, firstIndex, indexCount, this.indexType);
    }

    @Override
    public void drawMultipleIndexed(Collection<RenderPass.Draw> draws, @Nullable GpuBuffer buffer, @Nullable VertexFormat.IndexType indexType) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.encoder.executeDrawMultiple(this, draws, buffer, indexType);
    }

    @Override
    public void draw(int firstIndex, int indexCount) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.encoder.executeDraw(this, firstIndex, indexCount, null);
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.encoder.finishRenderPass();
        }
    }
}

