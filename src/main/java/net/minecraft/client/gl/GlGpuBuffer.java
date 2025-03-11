package net.minecraft.client.gl;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlConst;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import java.nio.ByteBuffer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GlGpuBuffer extends GpuBuffer {
    protected static final MemoryPool POOL = TracyClient.createMemoryPool("GPU Buffers");
    protected boolean closed;
    protected boolean hasData = false;
    @Nullable
    protected final Supplier<String> debugLabelSupplier;
    protected final int id;

    protected GlGpuBuffer(
        DebugLabelManager debugLabelManager, @Nullable Supplier<String> supplier, BufferType bufferType, BufferUsage bufferUsage, int i, int j
    ) {
        super(bufferType, bufferUsage, i);
        this.debugLabelSupplier = supplier;
        this.id = j;
        if (bufferUsage.isReadable()) {
            GlStateManager._glBindBuffer(GlConst.toGl(bufferType), j);
            GlStateManager._glBufferData(GlConst.toGl(bufferType), i, GlConst.toGl(bufferUsage));
            POOL.malloc(j, i);
            this.hasData = true;
            debugLabelManager.labelGlGpuBuffer(this);
        }
    }

    protected void ensureAllocated() {
        if (!this.hasData) {
            GlStateManager._glBindBuffer(GlConst.toGl(this.type()), this.id);
            GlStateManager._glBindBuffer(GlConst.toGl(this.type()), 0);
        }
    }

    @Override
    public boolean isClosed() {
        return this.closed;
    }

    @Override
    public void close() {
        if (!this.closed) {
            this.closed = true;
            GlStateManager._glDeleteBuffers(this.id);
            if (this.hasData) {
                POOL.free(this.id);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ReadResultImpl implements GpuBuffer.ReadView {
        private final int handle;
        private final ByteBuffer buf;

        protected ReadResultImpl(int handle, ByteBuffer buf) {
            this.handle = handle;
            this.buf = buf;
        }

        @Override
        public ByteBuffer data() {
            return this.buf;
        }

        @Override
        public void close() {
            GlStateManager._glUnmapBuffer(this.handle);
        }
    }
}

