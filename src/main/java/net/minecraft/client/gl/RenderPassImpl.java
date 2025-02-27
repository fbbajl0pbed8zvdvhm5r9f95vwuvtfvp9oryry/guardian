package net.minecraft.client.gl;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.render.RenderPass;
import net.minecraft.client.render.ScissorBox;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.texture.DrawableTexture;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class RenderPassImpl implements RenderPass {
    protected static final int field_57866 = 1;
    public static final boolean isDevelopment = SharedConstants.isDevelopment;
    private final GlResourceManager resourceManager;
    private final boolean hasDepth;
    private boolean closed;
    @Nullable
    protected CompiledShaderPipeline pipeline;
    protected final GpuBuffer[] vertexBuffers = new GpuBuffer[1];
    @Nullable
    protected GpuBuffer indexBuffer;
    protected VertexFormat.IndexType indexType = VertexFormat.IndexType.INT;
    protected final ScissorBox scissorBox = new ScissorBox();
    protected final HashMap<String, Object> simpleUniforms = new HashMap<>();
    protected final HashMap<String, DrawableTexture> samplerUniforms = new HashMap<>();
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
    public void bindShader(ShaderPipeline pipeline) {
        if (this.pipeline == null || this.pipeline.info() != pipeline) {
            this.setSimpleUniforms.addAll(this.simpleUniforms.keySet());
            this.setSamplers.addAll(this.samplerUniforms.keySet());
        }

        this.pipeline = this.resourceManager.getBackend().compileShaderPipelineCached(pipeline);
    }

    @Override
    public void setSamplerUniform(String name, DrawableTexture tex) {
        this.samplerUniforms.put(name, tex);
        this.setSamplers.add(name);
    }

    @Override
    public void setIntUniform(String name, int... values) {
        this.simpleUniforms.put(name, values);
        this.setSimpleUniforms.add(name);
    }

    @Override
    public void setFloatUniform(String name, float... values) {
        this.simpleUniforms.put(name, values);
        this.setSimpleUniforms.add(name);
    }

    @Override
    public void setMat4fUniform(String name, Matrix4f mat) {
        this.simpleUniforms.put(name, mat.get(new float[16]));
        this.setSimpleUniforms.add(name);
    }

    @Override
    public void applyScissor(ScissorBox from) {
        this.scissorBox.copyFrom(from);
    }

    @Override
    public void setScissor(int x, int y, int w, int h) {
        this.scissorBox.activateAndSet(x, y, w, h);
    }

    @Override
    public void stopScissor() {
        this.scissorBox.deactivate();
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
    public void setIndexBuffer(GpuBuffer indexBuffer, VertexFormat.IndexType indexType) {
        this.indexBuffer = indexBuffer;
        this.indexType = indexType;
    }

    @Override
    public void drawObjects(int offset, int count) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.resourceManager.drawBoundObjectWithRenderPass(this, offset, count, this.indexType);
    }

    @Override
    public void drawObjects(Collection<RenderPass.BakedObject> objects) {
        if (this.closed) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.resourceManager.drawObjectsWithRenderPass(this, objects);
    }

    @Override
    public void drawObjectsNoIndex(int offset, int count) {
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

