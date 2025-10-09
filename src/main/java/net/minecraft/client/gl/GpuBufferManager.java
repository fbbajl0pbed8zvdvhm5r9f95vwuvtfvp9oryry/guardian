package net.minecraft.client.gl;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.opengl.GlStateManager;
import java.nio.ByteBuffer;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public abstract class GpuBufferManager {
    public static GpuBufferManager create(GLCapabilities capabilities, Set<String> usedCapabilities) {
        if (capabilities.GL_ARB_buffer_storage && GlBackend.allowGlBufferStorage) {
            usedCapabilities.add("GL_ARB_buffer_storage");
            return new GpuBufferManager.ARBGpuBufferManager();
        } else {
            return new GpuBufferManager.DirectGpuBufferManager();
        }
    }

    public abstract GlGpuBuffer createBuffer(
        BufferManager bufferManager, @Nullable Supplier<String> debugLabelSupplier, @GpuBuffer.class_12113 int usage, int size
    );

    public abstract GlGpuBuffer createBuffer(
        BufferManager bufferManager, @Nullable Supplier<String> debugLabelSupplier, @GpuBuffer.class_12113 int usage, ByteBuffer data
    );

    public abstract GlGpuBuffer.Mapped mapBufferRange(BufferManager bufferManager, GlGpuBuffer buffer, int offset, int length, int flags);

    @Environment(EnvType.CLIENT)
    static class ARBGpuBufferManager extends GpuBufferManager {
        @Override
        public GlGpuBuffer createBuffer(BufferManager bufferManager, @Nullable Supplier<String> debugLabelSupplier, @GpuBuffer.class_12113 int usage, int size) {
            int i = bufferManager.createBuffer();
            bufferManager.setBufferStorage(i, size, usage);
            ByteBuffer byteBuffer = this.mapBufferRange(bufferManager, usage, i, size);
            return new GlGpuBuffer(debugLabelSupplier, bufferManager, usage, size, i, byteBuffer);
        }

        @Override
        public GlGpuBuffer createBuffer(
            BufferManager bufferManager, @Nullable Supplier<String> debugLabelSupplier, @GpuBuffer.class_12113 int usage, ByteBuffer data
        ) {
            int i = bufferManager.createBuffer();
            int j = data.remaining();
            bufferManager.setBufferStorage(i, data, usage);
            ByteBuffer byteBuffer = this.mapBufferRange(bufferManager, usage, i, j);
            return new GlGpuBuffer(debugLabelSupplier, bufferManager, usage, j, i, byteBuffer);
        }

        @Nullable
        private ByteBuffer mapBufferRange(BufferManager bufferManager, @GpuBuffer.class_12113 int usage, int buffer, int length) {
            int i = 0;
            if ((usage & GpuBuffer.USAGE_MAP_READ) != 0) {
                i |= GL30.GL_MAP_READ_BIT;
            }

            if ((usage & GpuBuffer.USAGE_MAP_WRITE) != 0) {
                i |= 18;
            }

            ByteBuffer byteBuffer;
            if (i != 0) {
                GlStateManager.clearGlErrors();
                byteBuffer = bufferManager.mapBufferRange(buffer, 0, length, i | 64, usage);
                if (byteBuffer == null) {
                    throw new IllegalStateException("Can't persistently map buffer, opengl error " + GlStateManager._getError());
                }
            } else {
                byteBuffer = null;
            }

            return byteBuffer;
        }

        @Override
        public GlGpuBuffer.Mapped mapBufferRange(BufferManager bufferManager, GlGpuBuffer buffer, int offset, int length, int flags) {
            if (buffer.backingBuffer == null) {
                throw new IllegalStateException("Somehow trying to map an unmappable buffer");
            } else {
                return new GlGpuBuffer.Mapped(() -> {
                    if ((flags & 2) != 0) {
                        bufferManager.flushMappedBufferRange(buffer.id, offset, length, buffer.usage());
                    }
                }, buffer, MemoryUtil.memSlice(buffer.backingBuffer, offset, length));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class DirectGpuBufferManager extends GpuBufferManager {
        @Override
        public GlGpuBuffer createBuffer(BufferManager bufferManager, @Nullable Supplier<String> debugLabelSupplier, @GpuBuffer.class_12113 int usage, int size) {
            int i = bufferManager.createBuffer();
            bufferManager.setBufferData(i, size, usage);
            return new GlGpuBuffer(debugLabelSupplier, bufferManager, usage, size, i, null);
        }

        @Override
        public GlGpuBuffer createBuffer(
            BufferManager bufferManager, @Nullable Supplier<String> debugLabelSupplier, @GpuBuffer.class_12113 int usage, ByteBuffer data
        ) {
            int i = bufferManager.createBuffer();
            int j = data.remaining();
            bufferManager.setBufferData(i, data, usage);
            return new GlGpuBuffer(debugLabelSupplier, bufferManager, usage, j, i, null);
        }

        @Override
        public GlGpuBuffer.Mapped mapBufferRange(BufferManager bufferManager, GlGpuBuffer buffer, int offset, int length, int flags) {
            GlStateManager.clearGlErrors();
            ByteBuffer byteBuffer = bufferManager.mapBufferRange(buffer.id, offset, length, flags, buffer.usage());
            if (byteBuffer == null) {
                throw new IllegalStateException("Can't map buffer, opengl error " + GlStateManager._getError());
            } else {
                return new GlGpuBuffer.Mapped(() -> bufferManager.unmapBuffer(buffer.id, buffer.usage()), buffer, byteBuffer);
            }
        }
    }
}

