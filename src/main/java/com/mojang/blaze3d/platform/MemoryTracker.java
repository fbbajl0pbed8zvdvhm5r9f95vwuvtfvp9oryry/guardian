package com.mojang.blaze3d.platform;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.MemoryUtil.MemoryAllocator;

@Environment(EnvType.CLIENT)
public class MemoryTracker {
    private static final MemoryAllocator ALLOCATOR = MemoryUtil.getAllocator(false);

    public static ByteBuffer create(int size) {
        long l = ALLOCATOR.malloc(size);
        if (l == 0L) {
            throw new OutOfMemoryError("Failed to allocate " + size + " bytes");
        } else {
            return MemoryUtil.memByteBuffer(l, size);
        }
    }

    public static ByteBuffer resize(ByteBuffer buffer, int byteSize) {
        long l = ALLOCATOR.realloc(MemoryUtil.memAddress0(buffer), byteSize);
        if (l == 0L) {
            throw new OutOfMemoryError("Failed to resize buffer from " + buffer.capacity() + " bytes to " + byteSize + " bytes");
        } else {
            return MemoryUtil.memByteBuffer(l, byteSize);
        }
    }

    public static void free(ByteBuffer buffer) {
        ALLOCATOR.free(MemoryUtil.memAddress0(buffer));
    }
}

