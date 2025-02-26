package net.minecraft.client.gl;

import java.nio.ByteBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class GpuBuffer implements AutoCloseable {
    private final GlBufferTarget target;
    private final GlUsage usage;
    public int size;

    public GpuBuffer(GlBufferTarget glBufferTarget, GlUsage glUsage, int i) {
        this.target = glBufferTarget;
        this.size = i;
        this.usage = glUsage;
    }

    public int getSize() {
        return this.size;
    }

    public GlBufferTarget getTarget() {
        return this.target;
    }

    public GlUsage method_68343() {
        return this.usage;
    }

    @Override
    public abstract void close();

    @Environment(EnvType.CLIENT)
    public interface class_10858 extends AutoCloseable {
        ByteBuffer getBuf();

        @Override
        void close();
    }
}

