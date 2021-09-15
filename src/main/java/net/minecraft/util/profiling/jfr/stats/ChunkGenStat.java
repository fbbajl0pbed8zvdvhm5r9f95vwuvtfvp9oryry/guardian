package net.minecraft.util.profiling.jfr.stats;

import java.time.Duration;
import jdk.jfr.consumer.RecordedEvent;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;

public record ChunkGenStat(Duration duration, ChunkPos chunkPos, ColumnPos worldPos, ChunkStatus status, boolean success, String level) implements TimedStat {
    public ChunkGenStat(Duration duration, ChunkPos chunkPos, ColumnPos columnPos, ChunkStatus chunkStatus, boolean bl, String string) {
        this.duration = duration;
        this.chunkPos = chunkPos;
        this.worldPos = columnPos;
        this.status = chunkStatus;
        this.success = bl;
        this.level = string;
    }

    public static ChunkGenStat from(RecordedEvent recordedEvent) {
        return new ChunkGenStat(recordedEvent.getDuration(), new ChunkPos(recordedEvent.getInt("chunkPosX"), recordedEvent.getInt("chunkPosX")), new ColumnPos(recordedEvent.getInt("worldPosX"), recordedEvent.getInt("worldPosZ")), ChunkStatus.byName(recordedEvent.getString("status")), recordedEvent.getBoolean("success"), recordedEvent.getString("level"));
    }

    public Duration duration() {
        return this.duration;
    }

    public ChunkPos chunkPos() {
        return this.chunkPos;
    }

    public ColumnPos worldPos() {
        return this.worldPos;
    }

    public ChunkStatus status() {
        return this.status;
    }

    public boolean success() {
        return this.success;
    }

    public String level() {
        return this.level;
    }
}

