package com.mojang.blaze3d.opengl;

import com.mojang.blaze3d.buffers.BufferType;
import com.mojang.blaze3d.buffers.BufferUsage;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.platform.GlConst;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import java.nio.ByteBuffer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GlBuffer extends GpuBuffer {
    protected static final MemoryPool MEMORY_POOl = TracyClient.createMemoryPool("GPU Buffers");
    protected boolean closed;
    protected boolean initialized = false;
    @Nullable
    protected final Supplier<String> label;
    protected final int handle;

    protected GlBuffer(GlDebugLabel glDebugLabel, @Nullable Supplier<String> supplier, BufferType bufferType, BufferUsage bufferUsage, int i, int j) {
        super(bufferType, bufferUsage, i);
        this.label = supplier;
        this.handle = j;
        if (bufferUsage.isReadable()) {
            GlStateManager._glBindBuffer(GlConst.toGl(bufferType), j);
            GlStateManager._glBufferData(GlConst.toGl(bufferType), i, GlConst.toGl(bufferUsage));
            MEMORY_POOl.malloc(j, i);
            this.initialized = true;
            glDebugLabel.applyLabel(this);
        }
    }

    protected void ensureBufferExists() {
        if (!this.initialized) {
            GlStateManager._glBindBuffer(GlConst.toGl(this.type()), this.handle);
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
            GlStateManager._glDeleteBuffers(this.handle);
            if (this.initialized) {
                MEMORY_POOl.free(this.handle);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static class ReadView implements GpuBuffer.ReadView {
        private final int target;
        private final ByteBuffer data;

        protected ReadView(int i, ByteBuffer byteBuffer) {
            this.target = i;
            this.data = byteBuffer;
        }

        @Override
        public ByteBuffer data() {
            return this.data;
        }

        @Override
        public void close() {
            GlStateManager._glUnmapBuffer(this.target);
        }
    }
}

