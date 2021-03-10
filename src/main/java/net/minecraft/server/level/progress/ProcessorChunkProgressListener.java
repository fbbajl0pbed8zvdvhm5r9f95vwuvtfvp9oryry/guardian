package net.minecraft.server.level.progress;

import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.thread.ProcessorMailbox;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;

@Environment(EnvType.CLIENT)
public class ProcessorChunkProgressListener implements ChunkProgressListener {
    private final ChunkProgressListener delegate;
    private final ProcessorMailbox<Runnable> mailbox;
    private volatile boolean isRunning;

    private ProcessorChunkProgressListener(ChunkProgressListener chunkProgressListener, Executor executor) {
        this.delegate = chunkProgressListener;
        this.mailbox = ProcessorMailbox.create(executor, "progressListener");
    }

    public static ProcessorChunkProgressListener createStarted(ChunkProgressListener chunkProgressListener, Executor executor) {
        ProcessorChunkProgressListener processorChunkProgressListener = new ProcessorChunkProgressListener(chunkProgressListener, executor);
        processorChunkProgressListener.start();
        return processorChunkProgressListener;
    }

    public void updateSpawnPos(ChunkPos chunkPos) {
        if (this.isRunning) {
            this.mailbox.tell(() -> {
                this.delegate.updateSpawnPos(chunkPos);
            });
        }
    }

    public void onStatusChange(ChunkPos chunkPos, @Nullable ChunkStatus chunkStatus) {
        if (this.isRunning) {
            this.mailbox.tell(() -> {
                this.delegate.onStatusChange(chunkPos, chunkStatus);
            });
        }
    }

    public void start() {
        if (!this.isRunning) {
            this.isRunning = true;
            ChunkProgressListener var10001 = this.delegate;
            this.mailbox.tell(var10001::start);
        }
    }

    public void stop() {
        if (this.isRunning) {
            this.isRunning = false;
            ChunkProgressListener var10001 = this.delegate;
            this.mailbox.tell(var10001::stop);
        }
    }
}

