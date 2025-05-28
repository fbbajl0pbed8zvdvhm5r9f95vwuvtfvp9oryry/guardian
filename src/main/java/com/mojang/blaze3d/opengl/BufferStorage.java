package com.mojang.blaze3d.opengl;

import java.nio.ByteBuffer;
import java.util.Set;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.system.MemoryUtil;

@Environment(EnvType.CLIENT)
public abstract class BufferStorage {
    public static BufferStorage create(GLCapabilities glCapabilities, Set<String> usedExtensions) {
        if (glCapabilities.GL_ARB_buffer_storage && GlDevice.USE_GL_ARB_buffer_storage) {
            usedExtensions.add("GL_ARB_buffer_storage");
            return new BufferStorage.Immutable();
        } else {
            return new BufferStorage.Mutable();
        }
    }

    public abstract GlBuffer createBuffer(DirectStateAccess dsa, @Nullable Supplier<String> label, int usage, int size);

    public abstract GlBuffer createBuffer(DirectStateAccess dsa, @Nullable Supplier<String> label, int usage, ByteBuffer data);

    public abstract GlBuffer.GlMappedView mapBuffer(DirectStateAccess dsa, GlBuffer glBuffer, int offset, int length, int access);

    @Environment(EnvType.CLIENT)
    static class Immutable extends BufferStorage {
        @Override
        public GlBuffer createBuffer(DirectStateAccess dsa, @Nullable Supplier<String> label, int usage, int size) {
            int i = dsa.createBuffer();
            dsa.bufferStorage(i, size, GlConst.bufferUsageToGlFlag(usage));
            ByteBuffer byteBuffer = this.tryMapBufferPersistent(dsa, usage, i, size);
            return new GlBuffer(label, dsa, usage, size, i, byteBuffer);
        }

        @Override
        public GlBuffer createBuffer(DirectStateAccess dsa, @Nullable Supplier<String> label, int usage, ByteBuffer data) {
            int i = dsa.createBuffer();
            int j = data.remaining();
            dsa.bufferStorage(i, data, GlConst.bufferUsageToGlFlag(usage));
            ByteBuffer byteBuffer = this.tryMapBufferPersistent(dsa, usage, i, j);
            return new GlBuffer(label, dsa, usage, j, i, byteBuffer);
        }

        @Nullable
        private ByteBuffer tryMapBufferPersistent(DirectStateAccess dsa, int usage, int target, int length) {
            int i = 0;
            if ((usage & 1) != 0) {
                i |= 1;
            }

            if ((usage & 2) != 0) {
                i |= 18;
            }

            ByteBuffer byteBuffer;
            if (i != 0) {
                GlStateManager.clearGlErrors();
                byteBuffer = dsa.mapBufferRange(target, 0, length, i | 64);
                if (byteBuffer == null) {
                    throw new IllegalStateException("Can't persistently map buffer, opengl error " + GlStateManager._getError());
                }
            } else {
                byteBuffer = null;
            }

            return byteBuffer;
        }

        @Override
        public GlBuffer.GlMappedView mapBuffer(DirectStateAccess dsa, GlBuffer glBuffer, int offset, int length, int access) {
            if (glBuffer.persistentBuffer == null) {
                throw new IllegalStateException("Somehow trying to map an unmappable buffer");
            } else {
                return new GlBuffer.GlMappedView(() -> {
                    if ((access & 2) != 0) {
                        dsa.flushMappedBufferRange(glBuffer.handle, offset, length);
                    }
                }, glBuffer, MemoryUtil.memSlice(glBuffer.persistentBuffer, offset, length));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    static class Mutable extends BufferStorage {
        @Override
        public GlBuffer createBuffer(DirectStateAccess dsa, @Nullable Supplier<String> label, int usage, int size) {
            int i = dsa.createBuffer();
            dsa.bufferData(i, size, GlConst.bufferUsageToGlEnum(usage));
            return new GlBuffer(label, dsa, usage, size, i, null);
        }

        @Override
        public GlBuffer createBuffer(DirectStateAccess dsa, @Nullable Supplier<String> label, int usage, ByteBuffer data) {
            int i = dsa.createBuffer();
            int j = data.remaining();
            dsa.bufferData(i, data, GlConst.bufferUsageToGlEnum(usage));
            return new GlBuffer(label, dsa, usage, j, i, null);
        }

        @Override
        public GlBuffer.GlMappedView mapBuffer(DirectStateAccess dsa, GlBuffer glBuffer, int offset, int length, int access) {
            GlStateManager.clearGlErrors();
            ByteBuffer byteBuffer = dsa.mapBufferRange(glBuffer.handle, offset, length, access);
            if (byteBuffer == null) {
                throw new IllegalStateException("Can't map buffer, opengl error " + GlStateManager._getError());
            } else {
                return new GlBuffer.GlMappedView(() -> dsa.unmapBuffer(glBuffer.handle), glBuffer, byteBuffer);
            }
        }
    }
}

