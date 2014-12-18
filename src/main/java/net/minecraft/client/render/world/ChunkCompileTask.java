package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ChunkCompileTask {
    private final RenderChunk chunk;
    private final ReentrantLock lock = new ReentrantLock();
    private final List cancelListeners = Lists.newArrayList();
    private final ChunkCompileTask__Type type;
    private ChunkBufferBuilders buffers;
    private CompiledChunk compiled;
    private ChunkCompileTask__Status status = ChunkCompileTask__Status.PENDING;
    private boolean cancelled;

    public ChunkCompileTask(RenderChunk var1, ChunkCompileTask__Type var2) {
        this.chunk = var1;
        this.type = var2;
    }

    public ChunkCompileTask__Status getStatus() {
        return this.status;
    }

    public RenderChunk getChunk() {
        return this.chunk;
    }

    public CompiledChunk getCompiledChunk() {
        return this.compiled;
    }

    public void setCompiledChunk(CompiledChunk var1) {
        this.compiled = var1;
    }

    public ChunkBufferBuilders getBuffers() {
        return this.buffers;
    }

    public void setBuffers(ChunkBufferBuilders var1) {
        this.buffers = var1;
    }

    public void setStatus(ChunkCompileTask__Status var1) {
        this.lock.lock();

        try {
            this.status = var1;
        } finally {
            this.lock.unlock();
        }
    }

    public void cancel() {
        this.lock.lock();

        try {
            if (this.type == ChunkCompileTask__Type.REBUILD_CHUNK && this.status != ChunkCompileTask__Status.DONE) {
                this.chunk.setDirty(true);
            }

            this.cancelled = true;
            this.status = ChunkCompileTask__Status.DONE;

            for (Runnable var2 : this.cancelListeners) {
                var2.run();
            }
        } finally {
            this.lock.unlock();
        }
    }

    public void registerCancelListener(Runnable var1) {
        this.lock.lock();

        try {
            this.cancelListeners.add(var1);
            if (this.cancelled) {
                var1.run();
            }
        } finally {
            this.lock.unlock();
        }
    }

    public ReentrantLock getLock() {
        return this.lock;
    }

    public ChunkCompileTask__Type getType() {
        return this.type;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }
}

