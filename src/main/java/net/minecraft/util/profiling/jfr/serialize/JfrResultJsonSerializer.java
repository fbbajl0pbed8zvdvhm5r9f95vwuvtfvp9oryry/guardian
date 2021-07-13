package net.minecraft.util.profiling.jfr.serialize;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.LongSerializationPolicy;
import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.time.Duration;
import java.util.DoubleSummaryStatistics;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import net.minecraft.Util;
import net.minecraft.util.profiling.jfr.Percentiles;
import net.minecraft.util.profiling.jfr.parse.JfrStatsResult;
import net.minecraft.util.profiling.jfr.stats.ChunkGenStat;
import net.minecraft.util.profiling.jfr.stats.CpuLoadStat;
import net.minecraft.util.profiling.jfr.stats.FileIOStat;
import net.minecraft.util.profiling.jfr.stats.GcHeapStat;
import net.minecraft.util.profiling.jfr.stats.PacketStat;
import net.minecraft.util.profiling.jfr.stats.ThreadAllocationStat;
import net.minecraft.util.profiling.jfr.stats.TickTimeStat;
import net.minecraft.util.profiling.jfr.stats.TimedStatSummary;
import net.minecraft.world.level.chunk.ChunkStatus;

public class JfrResultJsonSerializer implements JfrResultSerializer {
    private static final String BYTES_PER_SECOND = "bytesPerSecond";
    private static final String COUNT = "count";
    private static final String DURATION_NANOS_TOTAL = "durationNanosTotal";
    private static final String TOTAL_BYTES = "totalBytes";
    private static final String COUNT_PER_SECOND = "countPerSecond";
    final Gson gson;

    public JfrResultJsonSerializer() {
        this.gson = (new GsonBuilder()).setPrettyPrinting().setLongSerializationPolicy(LongSerializationPolicy.DEFAULT).create();
    }

    public String format(JfrStatsResult jfrStatsResult) throws IOException {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("startedEpoch", (Number)jfrStatsResult.getRecordingStarted().toEpochMilli());
        jsonObject.addProperty("endedEpoch", (Number)jfrStatsResult.getRecordingEnded().toEpochMilli());
        jsonObject.addProperty("durationMs", (Number)Duration.between(jfrStatsResult.getRecordingStarted(), jfrStatsResult.getRecordingEnded()).toMillis());
        jfrStatsResult.getWorldCreationDuration().ifPresent((duration) -> {
            jsonObject.addProperty("worldGenDurationMs", (Number)duration.toMillis());
        });
        jsonObject.add("heap", this.heap(jfrStatsResult.getHeapSummary()));
        jsonObject.add("cpuPercent", this.cpu(jfrStatsResult.getCpuStats()));
        jsonObject.add("network", this.network(jfrStatsResult));
        jsonObject.add("fileIO", this.fileIO(jfrStatsResult));
        jsonObject.add("serverTick", this.serverTicks(jfrStatsResult.getTicktimes()));
        jsonObject.add("threadAllocation", this.threadAllocations(jfrStatsResult.getThreadAllocationSummary()));
        jsonObject.add("chunkGen", this.chunkGen(jfrStatsResult.getChunkGenSummary()));
        return this.gson.toJson((JsonElement)jsonObject);
    }

    private JsonElement heap(GcHeapStat.HeapSummary heapSummary) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("allocationRateBytesPerSecond", (Number)heapSummary.allocationRateBytesPerSecond);
        jsonObject.addProperty("gcCount", (Number)heapSummary.totalGCs);
        jsonObject.addProperty("gcOverHeadPercent", (Number)heapSummary.getGCOverHead());
        jsonObject.addProperty("gcTotalDurationMs", (Number)heapSummary.gcTotalDuration.toMillis());
        return jsonObject;
    }

    private JsonElement chunkGen(List<Pair<ChunkStatus, TimedStatSummary<ChunkGenStat>>> list) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("durationNanosTotal", (Number)list.stream().mapToDouble((pairx) -> {
            return (double)((TimedStatSummary)pairx.getSecond()).totalDuration.toNanos();
        }).sum());
        JsonArray jsonArray = (JsonArray)Util.make(new JsonArray(), (jsonArrayx) -> {
            jsonObject.add("status", jsonArrayx);
        });
        Iterator var4 = list.iterator();

        while(var4.hasNext()) {
            Pair<ChunkStatus, TimedStatSummary<ChunkGenStat>> pair = (Pair)var4.next();
            TimedStatSummary<ChunkGenStat> timedStatSummary = (TimedStatSummary)pair.getSecond();
            JsonObject var10000 = new JsonObject();
            Objects.requireNonNull(jsonArray);
            JsonObject jsonObject2 = (JsonObject)Util.make(var10000, jsonArray::add);
            jsonObject2.addProperty("state", ((ChunkStatus)pair.getFirst()).getName());
            jsonObject2.addProperty("count", (Number)timedStatSummary.count);
            jsonObject2.addProperty("durationNanosTotal", (Number)timedStatSummary.totalDuration.toNanos());
            jsonObject2.addProperty("durationNanosAvg", (Number)(timedStatSummary.totalDuration.toNanos() / (long)timedStatSummary.count));
            JsonObject jsonObject3 = (JsonObject)Util.make(new JsonObject(), (jsonObject2x) -> {
                jsonObject2.add("durationNanosPercentiles", jsonObject2x);
            });
            timedStatSummary.percentilesNanos.forEach((integer, double_) -> {
                jsonObject3.addProperty("p" + integer, (Number)double_);
            });
            Function<ChunkGenStat, JsonElement> function = (chunkGenStat) -> {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("durationNanos", (Number)chunkGenStat.duration.toNanos());
                jsonObject.addProperty("level", chunkGenStat.level);
                jsonObject.addProperty("blockPosX", (Number)chunkGenStat.blockPos.getX());
                jsonObject.addProperty("blockPosZ", (Number)chunkGenStat.blockPos.getZ());
                return jsonObject;
            };
            jsonObject2.add("fastest", (JsonElement)function.apply((ChunkGenStat)timedStatSummary.fastest));
            jsonObject2.add("slowest", (JsonElement)function.apply((ChunkGenStat)timedStatSummary.slowest));
            jsonObject2.add("secondSlowest", (JsonElement)timedStatSummary.secondSlowest.map(function).orElse(JsonNull.INSTANCE));
        }

        return jsonObject;
    }

    private JsonElement threadAllocations(ThreadAllocationStat.ThreadAllocationSummary threadAllocationSummary) {
        JsonArray jsonArray = new JsonArray();
        threadAllocationSummary.allocationsPerSecondByThread.forEach((string, long_) -> {
            jsonArray.add((JsonElement)Util.make(new JsonObject(), (jsonObject) -> {
                jsonObject.addProperty("thread", string);
                jsonObject.addProperty("bytesPerSecond", (Number)long_);
            }));
        });
        return jsonArray;
    }

    private JsonElement serverTicks(List<TickTimeStat> list) {
        if (list.isEmpty()) {
            return JsonNull.INSTANCE;
        } else {
            JsonObject jsonObject = new JsonObject();
            DoubleSummaryStatistics doubleSummaryStatistics = list.stream().mapToDouble((tickTimeStat) -> {
                return (double)tickTimeStat.currentAverage;
            }).summaryStatistics();
            jsonObject.addProperty("minMs", (Number)doubleSummaryStatistics.getMin());
            jsonObject.addProperty("averageMs", (Number)doubleSummaryStatistics.getAverage());
            jsonObject.addProperty("maxMs", (Number)doubleSummaryStatistics.getMax());
            Percentiles.evaluate(list.stream().mapToDouble((tickTimeStat) -> {
                return (double)tickTimeStat.currentAverage;
            }).toArray()).forEach((integer, double_) -> {
                jsonObject.addProperty("p" + integer, (Number)double_);
            });
            return jsonObject;
        }
    }

    private JsonElement fileIO(JfrStatsResult jfrStatsResult) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("write", this.fileIoSummary(jfrStatsResult.getFileWrites()));
        jsonObject.add("read", this.fileIoSummary(jfrStatsResult.getFileReads()));
        return jsonObject;
    }

    private JsonElement fileIoSummary(FileIOStat.FileIOSummary fileIOSummary) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("totalBytes", (Number)fileIOSummary.getTotalBytes());
        jsonObject.addProperty("count", (Number)fileIOSummary.getCounts());
        jsonObject.addProperty("bytesPerSecond", (Number)fileIOSummary.bytesPerSecond());
        jsonObject.addProperty("countPerSecond", (Number)fileIOSummary.countsPerSecond());
        JsonArray jsonArray = new JsonArray();
        jsonObject.add("topContributors", jsonArray);
        fileIOSummary.topContributors().limit(10L).forEach((pair) -> {
            JsonObject jsonObject = new JsonObject();
            jsonArray.add((JsonElement)jsonObject);
            jsonObject.addProperty("path", (String)pair.getLeft());
            jsonObject.addProperty("totalBytes", (Number)pair.getRight());
        });
        return jsonObject;
    }

    private JsonElement network(JfrStatsResult jfrStatsResult) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("sent", this.packets(jfrStatsResult.getSentPackets()));
        jsonObject.add("received", this.packets(jfrStatsResult.getReceivedPackets()));
        return jsonObject;
    }

    private JsonElement packets(PacketStat.PacketSummary packetSummary) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("totalBytes", (Number)packetSummary.getTotalSize());
        jsonObject.addProperty("count", (Number)packetSummary.getTotalCount());
        jsonObject.addProperty("bytesPerSecond", (Number)packetSummary.getSizePerSecond());
        jsonObject.addProperty("countPerSecond", (Number)packetSummary.getCountPerSecond());
        JsonArray jsonArray = new JsonArray();
        jsonObject.add("topContributors", jsonArray);
        packetSummary.getLargestSizeContributors().stream().limit(10L).forEach((pair) -> {
            JsonObject jsonObject = new JsonObject();
            jsonArray.add((JsonElement)jsonObject);
            jsonObject.addProperty("packetName", (String)pair.getFirst());
            jsonObject.addProperty("totalBytes", (Number)pair.getSecond());
        });
        return jsonObject;
    }

    private JsonElement cpu(List<CpuLoadStat> list) {
        JsonObject jsonObject = new JsonObject();
        BiFunction<List<CpuLoadStat>, ToDoubleFunction<CpuLoadStat>, JsonObject> biFunction = (listx, toDoubleFunction) -> {
            JsonObject jsonObject = new JsonObject();
            DoubleSummaryStatistics doubleSummaryStatistics = listx.stream().mapToDouble(toDoubleFunction).summaryStatistics();
            jsonObject.addProperty("min", (Number)doubleSummaryStatistics.getMin());
            jsonObject.addProperty("average", (Number)doubleSummaryStatistics.getAverage());
            jsonObject.addProperty("max", (Number)doubleSummaryStatistics.getMax());
            return jsonObject;
        };
        jsonObject.add("jvm", (JsonElement)biFunction.apply(list, (cpuLoadStat) -> {
            return cpuLoadStat.jvm;
        }));
        jsonObject.add("userJvm", (JsonElement)biFunction.apply(list, (cpuLoadStat) -> {
            return cpuLoadStat.userJvm;
        }));
        jsonObject.add("system", (JsonElement)biFunction.apply(list, (cpuLoadStat) -> {
            return cpuLoadStat.system;
        }));
        return jsonObject;
    }
}

