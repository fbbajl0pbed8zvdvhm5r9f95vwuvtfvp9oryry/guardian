package net.minecraft;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.gl.ShaderPipeline;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.texture.DrawableTexture;
import org.joml.Matrix4f;

@Environment(EnvType.CLIENT)
public class class_10866 implements class_10883 {
    protected static final int field_57866 = 1;
    public static final boolean field_57867 = SharedConstants.isDevelopment;
    private final class_10860 field_57877;
    private final boolean field_57878;
    private boolean field_57879;
    @Nullable
    protected class_10867 field_57868;
    protected final GpuBuffer[] field_57869 = new GpuBuffer[1];
    @Nullable
    protected GpuBuffer field_57870;
    protected VertexFormat.IndexType field_57871 = VertexFormat.IndexType.INT;
    protected final class_10886 field_57872 = new class_10886();
    protected final HashMap<String, Object> field_57873 = new HashMap<>();
    protected final HashMap<String, DrawableTexture> field_57874 = new HashMap<>();
    protected final Set<String> field_57875 = new HashSet<>();
    protected final Set<String> field_57876 = new HashSet<>();

    public class_10866(class_10860 lvt1, boolean bl) {
        this.field_57877 = lvt1;
        this.field_57878 = bl;
    }

    public boolean method_68407() {
        return this.field_57878;
    }

    @Override
    public void method_68412(ShaderPipeline shaderPipeline) {
        if (this.field_57868 == null || this.field_57868.info() != shaderPipeline) {
            this.field_57875.addAll(this.field_57873.keySet());
            this.field_57876.addAll(this.field_57874.keySet());
        }

        this.field_57868 = this.field_57877.method_68369().method_68381(shaderPipeline);
    }

    @Override
    public void method_68414(String string, DrawableTexture drawableTexture) {
        this.field_57874.put(string, drawableTexture);
        this.field_57876.add(string);
    }

    @Override
    public void method_68417(String string, int... is) {
        this.field_57873.put(string, is);
        this.field_57875.add(string);
    }

    @Override
    public void method_68416(String string, float... fs) {
        this.field_57873.put(string, fs);
        this.field_57875.add(string);
    }

    @Override
    public void method_68415(String string, Matrix4f matrix4f) {
        this.field_57873.put(string, matrix4f.get(new float[16]));
        this.field_57875.add(string);
    }

    @Override
    public void method_68413(class_10886 lvt1) {
        this.field_57872.method_68454(lvt1);
    }

    @Override
    public void method_68409(int i, int j, int k, int l) {
        this.field_57872.method_68453(i, j, k, l);
    }

    @Override
    public void method_68419() {
        this.field_57872.method_68452();
    }

    @Override
    public void method_68410(int i, GpuBuffer gpuBuffer) {
        if (i >= 0 && i < 1) {
            this.field_57869[i] = gpuBuffer;
        } else {
            throw new IllegalArgumentException("Vertex buffer slot is out of range: " + i);
        }
    }

    @Override
    public void method_68411(GpuBuffer gpuBuffer, VertexFormat.IndexType indexType) {
        this.field_57870 = gpuBuffer;
        this.field_57871 = indexType;
    }

    @Override
    public void method_68408(int i, int j) {
        if (this.field_57879) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.field_57877.method_68352(this, i, j, this.field_57871);
    }

    @Override
    public void method_68418(Collection<class_10883.class_10884> collection) {
        if (this.field_57879) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.field_57877.method_68355(this, collection);
    }

    @Override
    public void method_68420(int i, int j) {
        if (this.field_57879) {
            throw new IllegalStateException("Can't use a closed render pass");
        }

        this.field_57877.method_68352(this, i, j, null);
    }

    @Override
    public void close() {
        if (!this.field_57879) {
            this.field_57879 = true;
            this.field_57877.method_68346();
        }
    }
}

