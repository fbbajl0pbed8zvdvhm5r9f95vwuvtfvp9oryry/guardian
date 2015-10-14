package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import com.google.common.primitives.Doubles;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ChunkCompileTask implements Comparable<ChunkCompileTask> {
    private final RenderChunk chunk;
    private final ReentrantLock lock = new ReentrantLock();
    private final List<Runnable> cancelListeners = Lists.newArrayList();
    private final ChunkCompileTask.Type type;
    private final double distanceAtCreation;
    private ChunkBufferBuilders buffers;
    private CompiledChunk compiled;
    private ChunkCompileTask.Status status = ChunkCompileTask.Status.PENDING;
    private boolean cancelled;

    public ChunkCompileTask(RenderChunk renderChunk, ChunkCompileTask.Type type, double d) {
        this.chunk = renderChunk;
        this.type = type;
        this.distanceAtCreation = d;
    }

    public ChunkCompileTask.Status getStatus() {
        return this.status;
    }

    public RenderChunk getChunk() {
        return this.chunk;
    }

    public CompiledChunk getCompiledChunk() {
        return this.compiled;
    }

    public void setCompiledChunk(CompiledChunk compiledChunk) {
        this.compiled = compiledChunk;
    }

    public ChunkBufferBuilders getBuffers() {
        return this.buffers;
    }

    public void setBuffers(ChunkBufferBuilders chunkBufferBuilders) {
        this.buffers = chunkBufferBuilders;
    }

    public void setStatus(ChunkCompileTask.Status status) {
        this.lock.lock();

        try {
            this.status = status;
        } finally {
            this.lock.unlock();
        }
    }

    public void cancel() {
        this.lock.lock();

        try {
            if (this.type == ChunkCompileTask.Type.REBUILD_CHUNK && this.status != ChunkCompileTask.Status.DONE) {
                this.chunk.setDirty(false);
            }

            this.cancelled = true;
            this.status = ChunkCompileTask.Status.DONE;

            for (Runnable runnable : this.cancelListeners) {
                runnable.run();
            }
        } finally {
            this.lock.unlock();
        }
    }

    public void registerCancelListener(Runnable runnable) {
        this.lock.lock();

        try {
            this.cancelListeners.add(runnable);
            if (this.cancelled) {
                runnable.run();
            }
        } finally {
            this.lock.unlock();
        }
    }

    public ReentrantLock getLock() {
        return this.lock;
    }

    public ChunkCompileTask.Type getType() {
        return this.type;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public int compareTo(ChunkCompileTask chunkCompileTask) {
        return Doubles.compare(this.distanceAtCreation, chunkCompileTask.distanceAtCreation);
    }

    public double getDistanceAtCreation() {
        return this.distanceAtCreation;
    }

    @Environment(EnvType.CLIENT)
    public enum Status {
        PENDING,
        COMPILING,
        UPLOADING,
        DONE;
    }

    @Environment(EnvType.CLIENT)
    public enum Type {
        REBUILD_CHUNK,
        RESORT_TRANSPARENCY;
    }
}

