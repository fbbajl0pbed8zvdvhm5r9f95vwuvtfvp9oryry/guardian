package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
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
    private final GlRenderPass.ScissorState scissorState = new GlRenderPass.ScissorState();
    protected final HashMap<String, GpuBufferSlice> uniforms = new HashMap<>();
    protected final HashMap<String, GpuTexture> samplers = new HashMap<>();
    protected final Set<String> dirtyUniforms = new HashSet<>();

    public GlRenderPass(GlCommandEncoder glCommandEncoder, boolean bl) {
        this.encoder = glCommandEncoder;
        this.hasDepthTexture = bl;
    }

    public boolean hasDepthTexture() {
        return this.hasDepthTexture;
    }

    @Override
    public void setPipeline(RenderPipeline renderPipeline) {
        if (this.pipeline == null || this.pipeline.info() != renderPipeline) {
            this.dirtyUniforms.addAll(this.uniforms.keySet());
            this.dirtyUniforms.addAll(this.samplers.keySet());
        }

        this.pipeline = this.encoder.getDevice().getOrCompilePipeline(renderPipeline);
    }

    @Override
    public void bindSampler(String string, @Nullable GpuTexture gpuTexture) {
        if (gpuTexture == null) {
            this.samplers.remove(string);
        } else {
            this.samplers.put(string, gpuTexture);
        }

        this.dirtyUniforms.add(string);
    }

    @Override
    public void setUniform(String string, GpuBuffer gpuBuffer) {
        this.uniforms.put(string, gpuBuffer.slice());
        this.dirtyUniforms.add(string);
    }

    @Override
    public void setUniform(String string, GpuBufferSlice gpuBufferSlice) {
        int i = this.encoder.getDevice().getUniformOffsetAlignment();
        if (gpuBufferSlice.offset() % i > 0) {
            throw new IllegalArgumentException("Uniform buffer offset must be aligned to " + i);
        }

        this.uniforms.put(string, gpuBufferSlice);
        this.dirtyUniforms.add(string);
    }

    @Override
    public void enableScissor(int i, int j, int k, int l) {
        this.scissorState.enable(i, j, k, l);
    }

    @Override
    public void disableScissor() {
        this.scissorState.disable();
    }

    public boolean isScissorEnabled() {
        return this.scissorState.enabled;
    }

    public int getScissorX() {
        return this.scissorState.x;
    }

    public int getScissorY() {
        return this.scissorState.y;
    }

    public int getScissorWidth() {
        return this.scissorState.width;
    }

    public int getScissorHeight() {
        return this.scissorState.height;
    }

    @Override
    public void setVertexBuffer(int i, GpuBuffer gpuBuffer) {
        if (i >= 0 && i < 1) {
            this.vertexBuffers[i] = gpuBuffer;
        } else {
            throw new IllegalArgumentException("Vertex buffer slot is out of range: " + i);
        }
    }

    @Override
    public void setIndexBuffer(@Nullable GpuBuffer gpuBuffer, VertexFormat.IndexType indexType) {
        this.indexBuffer = gpuBuffer;
        this.indexType = indexType;
    }

    @Override
    public void drawIndexed(int i, int j) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.encoder.executeDraw(this, i, j, this.indexType, 1);
    }

    @Override
    public void drawIndexed(int i, int j, int k) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.encoder.executeDraw(this, i, j, this.indexType, k);
    }

    @Override
    public void drawMultipleIndexed(
        Collection<RenderPass.Draw> collection, @Nullable GpuBuffer gpuBuffer, @Nullable VertexFormat.IndexType indexType, Collection<String> collection2
    ) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.encoder.executeDrawMultiple(this, collection, gpuBuffer, indexType, collection2);
    }

    @Override
    public void draw(int i, int j) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.encoder.executeDraw(this, i, j, null, 1);
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            this.encoder.finishRenderPass();
        }
    }

    @Environment(EnvType.CLIENT)
    static class ScissorState {
        boolean enabled;
        int x;
        int y;
        int width;
        int height;

        public void enable(int i, int j, int k, int l) {
            this.enabled = true;
            this.x = i;
            this.y = j;
            this.width = k;
            this.height = l;
        }

        public void disable() {
            this.enabled = false;
        }
    }
}

