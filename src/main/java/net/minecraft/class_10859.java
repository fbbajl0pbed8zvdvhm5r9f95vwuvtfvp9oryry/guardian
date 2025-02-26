package net.minecraft;

import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import java.nio.ByteBuffer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gl.GlBufferTarget;
import net.minecraft.client.gl.GlUsage;
import net.minecraft.client.gl.GpuBuffer;

@Environment(EnvType.CLIENT)
public class class_10859 extends GpuBuffer {
    protected static final MemoryPool field_57838 = TracyClient.createMemoryPool("GPU Buffers");
    protected boolean field_57839;
    protected boolean field_57840 = false;
    @Nullable
    protected final Supplier<String> field_57841;
    protected final int field_57842;

    protected class_10859(class_10861 lvt1, @Nullable Supplier<String> supplier, GlBufferTarget glBufferTarget, GlUsage glUsage, int i, int j) {
        super(glBufferTarget, glUsage, i);
        this.field_57841 = supplier;
        this.field_57842 = j;
        if (glUsage.method_68341()) {
            GlStateManager._glBindBuffer(GlConst.toGl(glBufferTarget), j);
            GlStateManager._glBufferData(GlConst.toGl(glBufferTarget), i, GlConst.toGl(glUsage));
            field_57838.malloc(j, i);
            this.field_57840 = true;
            lvt1.method_68371(this);
        }
    }

    protected void method_68345() {
        if (!this.field_57840) {
            GlStateManager._glBindBuffer(GlConst.toGl(this.getTarget()), this.field_57842);
            GlStateManager._glBindBuffer(GlConst.toGl(this.getTarget()), 0);
        }
    }

    @Override
    public void close() {
        if (!this.field_57839) {
            this.field_57839 = true;
            GlStateManager._glDeleteBuffers(this.field_57842);
            if (this.field_57840) {
                field_57838.free(this.field_57842);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ReadResult implements GpuBuffer.class_10858 {
        private final int handle;
        private final ByteBuffer buf;

        protected ReadResult(int handle, ByteBuffer buf) {
            this.handle = handle;
            this.buf = buf;
        }

        @Override
        public ByteBuffer getBuf() {
            return this.buf;
        }

        @Override
        public void close() {
            GlStateManager._glUnmapBuffer(this.handle);
        }
    }
}

