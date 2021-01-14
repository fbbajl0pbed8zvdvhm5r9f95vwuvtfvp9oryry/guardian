package net.minecraft.server.level.progress;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;

@Environment(EnvType.CLIENT)
public class StoringChunkProgressListener implements ChunkProgressListener {
    private final LoggerChunkProgressListener delegate;
    private final Long2ObjectOpenHashMap<ChunkStatus> statuses;
    private ChunkPos spawnPos = new ChunkPos(0, 0);
    private final int fullDiameter;
    private final int radius;
    private final int diameter;
    private boolean started;

    public StoringChunkProgressListener(int i) {
        this.delegate = new LoggerChunkProgressListener(i);
        this.fullDiameter = i * 2 + 1;
        this.radius = i + ChunkStatus.maxDistance();
        this.diameter = this.radius * 2 + 1;
        this.statuses = new Long2ObjectOpenHashMap<>();
    }

    @Override
    public void updateSpawnPos(ChunkPos center) {
        if (this.started) {
            this.delegate.updateSpawnPos(center);
            this.spawnPos = center;
        }
    }

    @Override
    public void onStatusChange(ChunkPos chunkPosition, @Nullable ChunkStatus newStatus) {
        if (this.started) {
            this.delegate.onStatusChange(chunkPosition, newStatus);
            if (newStatus == null) {
                this.statuses.remove(chunkPosition.toLong());
            } else {
                this.statuses.put(chunkPosition.toLong(), newStatus);
            }
        }
    }

    public void start() {
        this.started = true;
        this.statuses.clear();
    }

    @Override
    public void stop() {
        this.started = false;
        this.delegate.stop();
    }

    public int getFullDiameter() {
        return this.fullDiameter;
    }

    public int getDiameter() {
        return this.diameter;
    }

    public int getProgress() {
        return this.delegate.getProgress();
    }

    @Nullable
    public ChunkStatus getStatus(int x, int z) {
        return this.statuses.get(ChunkPos.asLong(x + this.spawnPos.x - this.radius, z + this.spawnPos.z - this.radius));
    }
}

