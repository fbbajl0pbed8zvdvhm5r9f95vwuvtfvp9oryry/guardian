package net.minecraft.client.render;

import java.util.Collection;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.ShaderPipeline;
import net.minecraft.client.texture.DrawableTexture;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface RenderPass extends AutoCloseable {
    void bindShader(ShaderPipeline pipeline);

    void setSamplerUniform(String name, DrawableTexture tex);

    void setIntUniform(String name, int... values);

    void setFloatUniform(String name, float... values);

    void setMat4fUniform(String name, Matrix4f mat);

    void applyScissor(ScissorBox from);

    void setScissor(int x, int y, int w, int h);

    void stopScissor();

    void setVertexBuffer(int index, GpuBuffer buffer);

    void setIndexBuffer(GpuBuffer indexBuffer, VertexFormat.IndexType indexType);

    void drawObjects(int offset, int count);

    void drawObjects(Collection<RenderPass.BakedObject> objects);

    void drawObjectsNoIndex(int offset, int count);

    @Override
    void close();

    @Environment(EnvType.CLIENT)
    record BakedObject(
        int slot,
        GpuBuffer vertexBuffer,
        GpuBuffer indexBuffer,
        VertexFormat.IndexType indexType,
        int firstIndex,
        int indexCount,
        @Nullable Consumer<RenderPass.UniformUploader> uniformUploaderConsumer
    ) {
        public BakedObject(int slot, GpuBuffer vertexBuffer, GpuBuffer indexBuffer, VertexFormat.IndexType indexType, int firstIndex, int indexCount) {
            this(slot, vertexBuffer, indexBuffer, indexType, firstIndex, indexCount, null);
        }
    }

    @Environment(EnvType.CLIENT)
    interface UniformUploader {
        void upload(String uniform, float... values);
    }
}

