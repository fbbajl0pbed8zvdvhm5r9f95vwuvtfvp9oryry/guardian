package net.minecraft;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GpuBuffer;
import net.minecraft.client.render.VertexFormat;

@Environment(EnvType.CLIENT)
public final class class_846$class_10896 implements AutoCloseable {
    GpuBuffer field_57955;
    @Nullable
    GpuBuffer field_57956;
    private int field_57957;
    private VertexFormat.IndexType field_57958;

    public class_846$class_10896(GpuBuffer gpuBuffer, @Nullable GpuBuffer gpuBuffer2, int i, VertexFormat.IndexType indexType) {
        this.field_57955 = gpuBuffer;
        this.field_57956 = gpuBuffer2;
        this.field_57957 = i;
        this.field_57958 = indexType;
    }

    public GpuBuffer method_68540() {
        return this.field_57955;
    }

    @Nullable
    public GpuBuffer method_68544() {
        return this.field_57956;
    }

    public void method_68542(@Nullable GpuBuffer gpuBuffer) {
        this.field_57956 = gpuBuffer;
    }

    public int method_68546() {
        return this.field_57957;
    }

    public VertexFormat.IndexType method_68547() {
        return this.field_57958;
    }

    public void method_68543(VertexFormat.IndexType indexType) {
        this.field_57958 = indexType;
    }

    public void method_68541(int i) {
        this.field_57957 = i;
    }

    public void method_68545(GpuBuffer gpuBuffer) {
        this.field_57955 = gpuBuffer;
    }

    @Override
    public void close() {
        this.field_57955.close();
        if (this.field_57956 != null) {
            this.field_57956.close();
        }
    }
}

