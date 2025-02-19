package com.mojang.blaze3d.buffers;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.jtracy.MemoryPool;
import com.mojang.jtracy.TracyClient;
import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class GpuBuffer implements AutoCloseable {
    private static final MemoryPool MEMORY_POOl = TracyClient.createMemoryPool("GPU Buffers");
    private final BufferType type;
    private final BufferUsage usage;
    private boolean closed;
    private boolean initialized = false;
    public final int handle;
    public int size;

    public GpuBuffer(BufferType bufferType, BufferUsage bufferUsage, int i) {
        this.type = bufferType;
        this.size = i;
        this.usage = bufferUsage;
        this.handle = GlStateManager._glGenBuffers();
        if (bufferUsage.readable) {
            this.bind();
            GlStateManager._glBufferData(bufferType.id, i, bufferUsage.id);
            MEMORY_POOl.malloc(this.handle, i);
            this.initialized = true;
        }
    }

    public GpuBuffer(BufferType bufferType, BufferUsage bufferUsage, ByteBuffer byteBuffer) {
        this(bufferType, bufferUsage, byteBuffer.remaining());
        this.write(byteBuffer, 0);
    }

    public void resize(int i) {
        if (this.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (this.initialized) {
            MEMORY_POOl.free(this.handle);
        }

        this.size = i;
        if (this.usage.writable) {
            this.initialized = false;
        } else {
            this.bind();
            GlStateManager._glBufferData(this.type.id, i, this.usage.id);
            MEMORY_POOl.malloc(this.handle, i);
            this.initialized = true;
        }
    }

    public void write(ByteBuffer byteBuffer, int i) {
        if (this.closed) {
            throw new IllegalStateException("Buffer already closed");
        }

        if (!this.usage.writable) {
            throw new IllegalStateException("Buffer is not writable");
        }

        int j = byteBuffer.remaining();
        if (j + i > this.size) {
            throw new IllegalArgumentException(
                "Cannot write more data than this buffer can hold (attempting to write " + j + " bytes at offset " + i + " to " + this.size + " size buffer)"
            );
        }

        this.bind();
        if (this.initialized) {
            GlStateManager._glBufferSubData(this.type.id, i, byteBuffer);
        } else if (i == 0 && j == this.size) {
            GlStateManager._glBufferData(this.type.id, byteBuffer, this.usage.id);
            MEMORY_POOl.malloc(this.handle, this.size);
            this.initialized = true;
        } else {
            GlStateManager._glBufferData(this.type.id, this.size, this.usage.id);
            GlStateManager._glBufferSubData(this.type.id, i, byteBuffer);
            MEMORY_POOl.malloc(this.handle, this.size);
            this.initialized = true;
        }
    }

    public GpuBuffer.ReadView read() {
        return this.read(0, this.size);
    }

    public GpuBuffer.ReadView read(int i, int j) {
        if (this.closed) {
            throw new IllegalStateException("Buffer already closed");
        } else if (!this.usage.readable) {
            throw new IllegalStateException("Buffer is not readable");
        } else if (i + j > this.size) {
            throw new IllegalArgumentException(
                "Cannot read more data than this buffer can hold (attempting to read " + j + " bytes at offset " + i + " from " + this.size + " size buffer)"
            );
        } else {
            GL11.glGetError();
            this.bind();
            ByteBuffer byteBuffer = GlStateManager._glMapBufferRange(this.type.id, i, j, 1);
            if (byteBuffer == null) {
                throw new IllegalStateException("Can't read buffer, opengl error " + GlStateManager._getError());
            } else {
                return new GpuBuffer.ReadView(this.type.id, byteBuffer);
            }
        }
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

    public void bind() {
        GlStateManager._glBindBuffer(this.type.id, this.handle);
    }

    public void unbind() {
        GlStateManager._glBindBuffer(this.type.id, 0);
    }

    public int size() {
        return this.size;
    }

    public BufferType type() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public static class ReadView implements AutoCloseable {
        private final int target;
        private final ByteBuffer data;

        protected ReadView(int i, ByteBuffer byteBuffer) {
            this.target = i;
            this.data = byteBuffer;
        }

        public ByteBuffer data() {
            return this.data;
        }

        @Override
        public void close() {
            GlStateManager._glUnmapBuffer(this.target);
        }
    }
}

