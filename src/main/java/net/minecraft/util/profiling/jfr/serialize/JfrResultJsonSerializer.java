package net.minecraft.util.profiling.jfr.serialize;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.LongSerializationPolicy;
import com.mojang.datafixers.util.Pair;
import java.time.Duration;
import java.util.DoubleSummaryStatistics;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;
import java.util.stream.DoubleStream;
import net.minecraft.Util;
import net.minecraft.util.profiling.jfr.Percentiles;
import net.minecraft.util.profiling.jfr.parse.JfrStatsResult;
import net.minecraft.util.profiling.jfr.stats.ChunkGenStat;
import net.minecraft.util.profiling.jfr.stats.CpuLoadStat;
import net.minecraft.util.profiling.jfr.stats.FileIOStat;
import net.minecraft.util.profiling.jfr.stats.GcHeapStat;
import net.minecraft.util.profiling.jfr.stats.NetworkPacketSummary;
import net.minecraft.util.profiling.jfr.stats.ThreadAllocationStat;
import net.minecraft.util.profiling.jfr.stats.TickTimeStat;
import net.minecraft.util.profiling.jfr.stats.TimedStatSummary;
import net.minecraft.world.level.chunk.ChunkStatus;

public class JfrResultJsonSerializer {
    private static final String BYTES_PER_SECOND = "bytesPerSecond";
    private static final String COUNT = "count";
    private static final String DURATION_NANOS_TOTAL = "durationNanosTotal";
    private static final String TOTAL_BYTES = "totalBytes";
    private static final String COUNT_PER_SECOND = "countPerSecond";
    final Gson gson;

    public JfrResultJsonSerializer() {
        this.gson = (new GsonBuilder()).setPrettyPrinting().setLongSerializationPolicy(LongSerializationPolicy.DEFAULT).create();
    }

    public String format(JfrStatsResult jfrStatsResult) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("startedEpoch", (Number)jfrStatsResult.recordingStarted().toEpochMilli());
        jsonObject.addProperty("endedEpoch", (Number)jfrStatsResult.recordingEnded().toEpochMilli());
        jsonObject.addProperty("durationMs", (Number)jfrStatsResult.recordingDuration().toMillis());
        Duration duration = jfrStatsResult.worldCreationDuration();
        if (duration != null) {
            jsonObject.addProperty("worldGenDurationMs", (Number)duration.toMillis());
        }

        jsonObject.add("heap", this.heap(jfrStatsResult.heapSummary()));
        jsonObject.add("cpuPercent", this.cpu(jfrStatsResult.cpuLoadStats()));
        jsonObject.add("network", this.network(jfrStatsResult));
        jsonObject.add("fileIO", this.fileIO(jfrStatsResult));
        jsonObject.add("serverTick", this.serverTicks(jfrStatsResult.tickTimes()));
        jsonObject.add("threadAllocation", this.threadAllocations(jfrStatsResult.threadAllocationSummary()));
        jsonObject.add("chunkGen", this.chunkGen(jfrStatsResult.chunkGenSummary()));
        return this.gson.toJson((JsonElement)jsonObject);
    }

    private JsonElement heap(GcHeapStat.Summary summary) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("allocationRateBytesPerSecond", (Number)summary.allocationRateBytesPerSecond());
        jsonObject.addProperty("gcCount", (Number)summary.totalGCs());
        jsonObject.addProperty("gcOverHeadPercent", (Number)summary.gcOverHead());
        jsonObject.addProperty("gcTotalDurationMs", (Number)summary.gcTotalDuration().toMillis());
        return jsonObject;
    }

    private JsonElement chunkGen(List<Pair<ChunkStatus, TimedStatSummary<ChunkGenStat>>> list) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("durationNanosTotal", (Number)list.stream().mapToDouble((pairx) -> {
            return (double)((TimedStatSummary)pairx.getSecond()).totalDuration().toNanos();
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
            jsonObject2.addProperty("state", ((ChunkStatus)pair.getFirst()).toString());
            jsonObject2.addProperty("count", (Number)timedStatSummary.count());
            jsonObject2.addProperty("durationNanosTotal", (Number)timedStatSummary.totalDuration().toNanos());
            jsonObject2.addProperty("durationNanosAvg", (Number)(timedStatSummary.totalDuration().toNanos() / (long)timedStatSummary.count()));
            JsonObject jsonObject3 = (JsonObject)Util.make(new JsonObject(), (jsonObject2x) -> {
                jsonObject2.add("durationNanosPercentiles", jsonObject2x);
            });
            timedStatSummary.percentilesNanos().forEach((integer, double_) -> {
                jsonObject3.addProperty("p" + integer, (Number)double_);
            });
            Function<ChunkGenStat, JsonElement> function = (chunkGenStat) -> {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("durationNanos", (Number)chunkGenStat.duration().toNanos());
                jsonObject.addProperty("level", chunkGenStat.level());
                jsonObject.addProperty("chunkPosX", (Number)chunkGenStat.chunkPos().x);
                jsonObject.addProperty("chunkPosZ", (Number)chunkGenStat.chunkPos().z);
                jsonObject.addProperty("worldPosX", (Number)chunkGenStat.worldPos().x());
                jsonObject.addProperty("worldPosZ", (Number)chunkGenStat.worldPos().z());
                return jsonObject;
            };
            jsonObject2.add("fastest", (JsonElement)function.apply((ChunkGenStat)timedStatSummary.fastest()));
            jsonObject2.add("slowest", (JsonElement)function.apply((ChunkGenStat)timedStatSummary.slowest()));
            jsonObject2.add("secondSlowest", (JsonElement)(timedStatSummary.secondSlowest() != null ? (JsonElement)function.apply((ChunkGenStat)timedStatSummary.secondSlowest()) : JsonNull.INSTANCE));
        }

        return jsonObject;
    }

    private JsonElement threadAllocations(ThreadAllocationStat.Summary summary) {
        JsonArray jsonArray = new JsonArray();
        summary.allocationsPerSecondByThread().forEach((string, double_) -> {
            jsonArray.add((JsonElement)Util.make(new JsonObject(), (jsonObject) -> {
                jsonObject.addProperty("thread", string);
                jsonObject.addProperty("bytesPerSecond", (Number)double_);
            }));
        });
        return jsonArray;
    }

    private JsonElement serverTicks(List<TickTimeStat> list) {
        if (list.isEmpty()) {
            return JsonNull.INSTANCE;
        } else {
            JsonObject jsonObject = new JsonObject();
            double[] ds = list.stream().mapToDouble((tickTimeStat) -> {
                return (double)tickTimeStat.currentAverage().toNanos() / 1000000.0;
            }).toArray();
            DoubleSummaryStatistics doubleSummaryStatistics = DoubleStream.of(ds).summaryStatistics();
            jsonObject.addProperty("minMs", (Number)doubleSummaryStatistics.getMin());
            jsonObject.addProperty("averageMs", (Number)doubleSummaryStatistics.getAverage());
            jsonObject.addProperty("maxMs", (Number)doubleSummaryStatistics.getMax());
            Map<Integer, Double> map = Percentiles.evaluate(ds);
            map.forEach((integer, double_) -> {
                jsonObject.addProperty("p" + integer, (Number)double_);
            });
            return jsonObject;
        }
    }

    private JsonElement fileIO(JfrStatsResult jfrStatsResult) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("write", this.fileIoSummary(jfrStatsResult.fileWrites()));
        jsonObject.add("read", this.fileIoSummary(jfrStatsResult.fileReads()));
        return jsonObject;
    }

    private JsonElement fileIoSummary(FileIOStat.Summary summary) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("totalBytes", (Number)summary.totalBytes());
        jsonObject.addProperty("count", (Number)summary.counts());
        jsonObject.addProperty("bytesPerSecond", (Number)summary.bytesPerSecond());
        jsonObject.addProperty("countPerSecond", (Number)summary.countsPerSecond());
        JsonArray jsonArray = new JsonArray();
        jsonObject.add("topContributors", jsonArray);
        summary.topTenContributorsByTotalBytes().forEach((pair) -> {
            JsonObject jsonObject = new JsonObject();
            jsonArray.add((JsonElement)jsonObject);
            jsonObject.addProperty("path", (String)pair.getFirst());
            jsonObject.addProperty("totalBytes", (Number)pair.getSecond());
        });
        return jsonObject;
    }

    private JsonElement network(JfrStatsResult jfrStatsResult) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("sent", this.packets(jfrStatsResult.sentPacketsSummary()));
        jsonObject.add("received", this.packets(jfrStatsResult.receivedPacketsSummary()));
        return jsonObject;
    }

    private JsonElement packets(NetworkPacketSummary networkPacketSummary) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("totalBytes", (Number)networkPacketSummary.getTotalSize());
        jsonObject.addProperty("count", (Number)networkPacketSummary.getTotalCount());
        jsonObject.addProperty("bytesPerSecond", (Number)networkPacketSummary.getSizePerSecond());
        jsonObject.addProperty("countPerSecond", (Number)networkPacketSummary.getCountsPerSecond());
        JsonArray jsonArray = new JsonArray();
        jsonObject.add("topContributors", jsonArray);
        networkPacketSummary.largestSizeContributors().forEach((pair) -> {
            JsonObject jsonObject = new JsonObject();
            jsonArray.add((JsonElement)jsonObject);
            NetworkPacketSummary.PacketIdentification packetIdentification = (NetworkPacketSummary.PacketIdentification)pair.getFirst();
            NetworkPacketSummary.PacketCountAndSize packetCountAndSize = (NetworkPacketSummary.PacketCountAndSize)pair.getSecond();
            jsonObject.addProperty("protocolId", (Number)packetIdentification.protocolId());
            jsonObject.addProperty("packetId", (Number)packetIdentification.packetId());
            jsonObject.addProperty("packetName", packetIdentification.packetName());
            jsonObject.addProperty("totalBytes", (Number)packetCountAndSize.totalSize());
            jsonObject.addProperty("count", (Number)packetCountAndSize.totalCount());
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
        jsonObject.add("jvm", (JsonElement)biFunction.apply(list, CpuLoadStat::jvm));
        jsonObject.add("userJvm", (JsonElement)biFunction.apply(list, CpuLoadStat::userJvm));
        jsonObject.add("system", (JsonElement)biFunction.apply(list, CpuLoadStat::system));
        return jsonObject;
    }
}

