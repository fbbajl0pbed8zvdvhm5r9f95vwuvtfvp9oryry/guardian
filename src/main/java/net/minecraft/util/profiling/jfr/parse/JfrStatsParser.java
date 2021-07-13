package net.minecraft.util.profiling.jfr.parse;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Spliterators;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;
import net.minecraft.util.profiling.jfr.stats.ChunkGenStat;
import net.minecraft.util.profiling.jfr.stats.CpuLoadStat;
import net.minecraft.util.profiling.jfr.stats.FileIOStat;
import net.minecraft.util.profiling.jfr.stats.GcHeapStat;
import net.minecraft.util.profiling.jfr.stats.PacketStat;
import net.minecraft.util.profiling.jfr.stats.ThreadAllocationStat;
import net.minecraft.util.profiling.jfr.stats.TickTimeStat;

public class JfrStatsParser {
    private Instant recordingStarted;
    private Instant recordingEnded;
    private final List<ChunkGenStat> chunkGenStats;
    private final List<CpuLoadStat> cpuLoadStat;
    private final List<PacketStat> receivedPackets;
    private final List<PacketStat> sentPackets;
    private final List<FileIOStat> fileWrites;
    private final List<FileIOStat> fileReads;
    private int garbageCollections;
    private Duration gcTotalDuration;
    private final List<GcHeapStat> gcHeapStats;
    private final List<ThreadAllocationStat> threadAllocationStats;
    private final List<TickTimeStat> ticktimes;
    @Nullable
    private Duration worldCreationDuration;

    private JfrStatsParser(Stream<RecordedEvent> stream) {
        this.recordingStarted = Instant.EPOCH;
        this.recordingEnded = Instant.EPOCH;
        this.chunkGenStats = Lists.newArrayList();
        this.cpuLoadStat = Lists.newArrayList();
        this.receivedPackets = Lists.newArrayList();
        this.sentPackets = Lists.newArrayList();
        this.fileWrites = Lists.newArrayList();
        this.fileReads = Lists.newArrayList();
        this.gcTotalDuration = Duration.ZERO;
        this.gcHeapStats = Lists.newArrayList();
        this.threadAllocationStats = Lists.newArrayList();
        this.ticktimes = Lists.newArrayList();
        this.worldCreationDuration = null;
        this.capture(stream);
    }

    public static JfrStatsResult parse(Path path) throws IOException {
        final RecordingFile recordingFile = new RecordingFile(path);

        JfrStatsResult var4;
        try {
            Iterator<RecordedEvent> iterator = new Iterator<RecordedEvent>() {
                public boolean hasNext() {
                    return recordingFile.hasMoreEvents();
                }

                public RecordedEvent next() {
                    if (!this.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        try {
                            return recordingFile.readEvent();
                        } catch (IOException var2) {
                            throw new UncheckedIOException(var2);
                        }
                    }
                }
            };
            Stream<RecordedEvent> stream = StreamSupport.stream(Spliterators.spliteratorUnknownSize(iterator, 1297), false);
            var4 = (new JfrStatsParser(stream)).results();
        } catch (Throwable var6) {
            try {
                recordingFile.close();
            } catch (Throwable var5) {
                var6.addSuppressed(var5);
            }

            throw var6;
        }

        recordingFile.close();
        return var4;
    }

    private JfrStatsResult results() {
        Duration duration = Duration.between(this.recordingStarted, this.recordingEnded);
        return new JfrStatsResult(this.recordingStarted, this.recordingEnded, new JfrStatsResult.Durations(this.worldCreationDuration), this.ticktimes, this.cpuLoadStat, new GcHeapStat.HeapSummary(duration, this.gcHeapStats, this.gcTotalDuration, this.garbageCollections), new ThreadAllocationStat.ThreadAllocationSummary(this.threadAllocationStats), new PacketStat.PacketSummary(duration, this.receivedPackets), new PacketStat.PacketSummary(duration, this.sentPackets), new FileIOStat.FileIOSummary(duration, this.fileWrites), new FileIOStat.FileIOSummary(duration, this.fileReads), this.chunkGenStats);
    }

    private void capture(Stream<RecordedEvent> stream) {
        stream.forEach((recordedEvent) -> {
            if (recordedEvent.getEndTime().isAfter(this.recordingEnded) || this.recordingEnded.equals(Instant.EPOCH)) {
                this.recordingEnded = recordedEvent.getEndTime();
            }

            if (recordedEvent.getStartTime().isBefore(this.recordingStarted) || this.recordingStarted.equals(Instant.EPOCH)) {
                this.recordingStarted = recordedEvent.getStartTime();
            }

            switch (recordedEvent.getEventType().getName()) {
                case "minecraft.ChunkGeneration":
                    this.chunkGenStats.add(new ChunkGenStat(recordedEvent));
                    break;
                case "minecraft.WorldLoadFinishedEvent":
                    this.worldCreationDuration = recordedEvent.getDuration();
                    break;
                case "jdk.GarbageCollection":
                    ++this.garbageCollections;
                    this.gcTotalDuration = this.gcTotalDuration.plus(recordedEvent.getDuration());
                    break;
                case "jdk.ThreadAllocationStatistics":
                    this.threadAllocationStats.add(new ThreadAllocationStat(recordedEvent));
                    break;
                case "jdk.GCHeapSummary":
                    this.gcHeapStats.add(new GcHeapStat(recordedEvent));
                    break;
                case "jdk.CPULoad":
                    this.cpuLoadStat.add(new CpuLoadStat(recordedEvent));
                    break;
                case "jdk.FileWrite":
                    this.appendFileIO(recordedEvent, this.fileWrites, "bytesWritten");
                    break;
                case "jdk.FileRead":
                    this.appendFileIO(recordedEvent, this.fileReads, "bytesRead");
                    break;
                case "minecraft.ServerTickTime":
                    this.ticktimes.add(new TickTimeStat(recordedEvent));
                    break;
                case "minecraft.PacketRead":
                    this.receivedPackets.add(new PacketStat(recordedEvent));
                    break;
                case "minecraft.PacketSent":
                    this.sentPackets.add(new PacketStat(recordedEvent));
            }

        });
    }

    private void appendFileIO(RecordedEvent recordedEvent, List<FileIOStat> list, String string) {
        list.add(new FileIOStat(recordedEvent.getStartTime(), recordedEvent.getDuration(), recordedEvent.getString("path"), recordedEvent.getLong(string)));
    }
}

