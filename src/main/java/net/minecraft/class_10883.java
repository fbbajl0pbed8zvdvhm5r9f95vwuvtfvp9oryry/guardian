package net.minecraft;

import java.util.Collection;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.ShaderPipeline;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.texture.DrawableTexture;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public interface class_10883 extends AutoCloseable {
    void method_68412(ShaderPipeline shaderPipeline);

    void method_68414(String string, DrawableTexture drawableTexture);

    void method_68417(String string, int... is);

    void method_68416(String string, float... fs);

    void method_68415(String string, Matrix4f matrix4f);

    void method_68413(class_10886 var1);

    void method_68409(int i, int j, int k, int l);

    void method_68419();

    void method_68410(int i, GpuBuffer gpuBuffer);

    void method_68411(GpuBuffer gpuBuffer, VertexFormat.IndexType indexType);

    void method_68408(int i, int j);

    void method_68418(Collection<class_10883.class_10884> collection);

    void method_68420(int i, int j);

    @Override
    void close();

    @Environment(EnvType.CLIENT)
    record class_10884(
        int slot,
        GpuBuffer vertexBuffer,
        GpuBuffer indexBuffer,
        VertexFormat.IndexType indexType,
        int firstIndex,
        int indexCount,
        @Nullable Consumer<class_10883.class_10885> uniformUploaderConsumer
    ) {
        public class_10884(int i, GpuBuffer gpuBuffer, GpuBuffer gpuBuffer2, VertexFormat.IndexType indexType, int j, int k) {
            this(i, gpuBuffer, gpuBuffer2, indexType, j, k, null);
        }
    }

    @Environment(EnvType.CLIENT)
    interface class_10885 {
        void upload(String string, float... fs);
    }
}

