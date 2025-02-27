package net.minecraft.client.gl;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class GpuBuffer implements AutoCloseable {
    private final GlBufferTarget target;
    private final GlUsage usage;
    public int size;

    public GpuBuffer(GlBufferTarget target, GlUsage usage, int size) {
        this.target = target;
        this.size = size;
        this.usage = usage;
    }

    public int getSize() {
        return this.size;
    }

    public GlBufferTarget getTarget() {
        return this.target;
    }

    public GlUsage getUsage() {
        return this.usage;
    }

    public abstract boolean method_68668();

    @Override
    public abstract void close();

    @Environment(EnvType.CLIENT)
    public interface ReadResult extends AutoCloseable {
        ByteBuffer getBuf();

        @Override
        void close();
    }
}

