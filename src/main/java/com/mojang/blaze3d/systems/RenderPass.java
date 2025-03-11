package com.mojang.blaze3d.systems;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Collection;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.annotation.DeobfuscateClass;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
@DeobfuscateClass
public interface RenderPass extends AutoCloseable {
    void setPipeline(RenderPipeline renderPipeline);

    void bindSampler(String string, GpuTexture gpuTexture);

    void setUniform(String string, int... is);

    void setUniform(String string, float... fs);

    void setUniform(String string, Matrix4f matrix4f);

    void enableScissor(ScissorState scissorState);

    void enableScissor(int i, int j, int k, int l);

    void disableScissor();

    void setVertexBuffer(int i, GpuBuffer gpuBuffer);

    void setIndexBuffer(GpuBuffer gpuBuffer, VertexFormat.IndexType indexType);

    void drawIndexed(int i, int j);

    void drawMultipleIndexed(Collection<RenderPass.RenderObject> collection, @Nullable GpuBuffer gpuBuffer, @Nullable VertexFormat.IndexType indexType);

    void draw(int i, int j);

    @Override
    void close();

    @Environment(EnvType.CLIENT)
    record RenderObject(
        int slot,
        GpuBuffer vertexBuffer,
        @Nullable GpuBuffer indexBuffer,
        @Nullable VertexFormat.IndexType indexType,
        int firstIndex,
        int indexCount,
        @Nullable Consumer<RenderPass.UniformUploader> uniformUploaderConsumer
    ) {
        public RenderObject(int i, GpuBuffer gpuBuffer, GpuBuffer gpuBuffer2, VertexFormat.IndexType indexType, int j, int k) {
            this(i, gpuBuffer, gpuBuffer2, indexType, j, k, null);
        }
    }

    @Environment(EnvType.CLIENT)
    interface UniformUploader {
        void upload(String string, float... fs);
    }
}

