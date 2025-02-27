package net.minecraft.client.gl;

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
public class GlGpuBuffer extends GpuBuffer {
    protected static final MemoryPool POOL = TracyClient.createMemoryPool("GPU Buffers");
    protected boolean closed;
    protected boolean hasData = false;
    @Nullable
    protected final Supplier<String> debugLabelSupplier;
    protected final int id;

    protected GlGpuBuffer(
        DebugLabelManager debugLabelMgr, @Nullable Supplier<String> debugLabelSupplier, GlBufferTarget target, GlUsage usage, int size, int id
    ) {
        super(target, usage, size);
        this.debugLabelSupplier = debugLabelSupplier;
        this.id = id;
        if (usage.isReadable()) {
            GlStateManager._glBindBuffer(GlConst.toGl(target), id);
            GlStateManager._glBufferData(GlConst.toGl(target), size, GlConst.toGl(usage));
            POOL.malloc(id, size);
            this.hasData = true;
            debugLabelMgr.labelGlGpuBuffer(this);
        }
    }

    protected void ensureAllocated() {
        if (!this.hasData) {
            GlStateManager._glBindBuffer(GlConst.toGl(this.getTarget()), this.id);
            GlStateManager._glBindBuffer(GlConst.toGl(this.getTarget()), 0);
        }
    }

    @Override
    public boolean method_68668() {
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
    public static class ReadResultImpl implements GpuBuffer.ReadResult {
        private final int handle;
        private final ByteBuffer buf;

        protected ReadResultImpl(int handle, ByteBuffer buf) {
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

