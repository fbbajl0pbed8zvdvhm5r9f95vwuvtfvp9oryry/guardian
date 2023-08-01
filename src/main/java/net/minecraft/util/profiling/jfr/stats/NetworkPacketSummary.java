package net.minecraft.util.profiling.jfr.stats;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import jdk.jfr.consumer.RecordedEvent;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;

public final class NetworkPacketSummary {
    private final PacketCountAndSize totalPacketCountAndSize;
    private final List<Pair<PacketIdentification, PacketCountAndSize>> largestSizeContributors;
    private final Duration recordingDuration;

    public NetworkPacketSummary(Duration duration, List<Pair<PacketIdentification, PacketCountAndSize>> list) {
        this.recordingDuration = duration;
        this.totalPacketCountAndSize = (PacketCountAndSize)list.stream().map(Pair::getSecond).reduce(PacketCountAndSize::add).orElseGet(() -> {
            return new PacketCountAndSize(0L, 0L);
        });
        this.largestSizeContributors = list.stream().sorted(Comparator.comparing(Pair::getSecond, NetworkPacketSummary.PacketCountAndSize.SIZE_THEN_COUNT)).limit(10L).toList();
    }

    public double getCountsPerSecond() {
        return (double)this.totalPacketCountAndSize.totalCount / (double)this.recordingDuration.getSeconds();
    }

    public double getSizePerSecond() {
        return (double)this.totalPacketCountAndSize.totalSize / (double)this.recordingDuration.getSeconds();
    }

    public long getTotalCount() {
        return this.totalPacketCountAndSize.totalCount;
    }

    public long getTotalSize() {
        return this.totalPacketCountAndSize.totalSize;
    }

    public List<Pair<PacketIdentification, PacketCountAndSize>> largestSizeContributors() {
        return this.largestSizeContributors;
    }

    public static record PacketCountAndSize(long totalCount, long totalSize) {
        static final Comparator<PacketCountAndSize> SIZE_THEN_COUNT = Comparator.comparing(PacketCountAndSize::totalSize).thenComparing(PacketCountAndSize::totalCount).reversed();

        public PacketCountAndSize(long l, long m) {
            this.totalCount = l;
            this.totalSize = m;
        }

        PacketCountAndSize add(PacketCountAndSize packetCountAndSize) {
            return new PacketCountAndSize(this.totalCount + packetCountAndSize.totalCount, this.totalSize + packetCountAndSize.totalSize);
        }

        public long totalCount() {
            return this.totalCount;
        }

        public long totalSize() {
            return this.totalSize;
        }
    }

    public static record PacketIdentification(PacketFlow direction, String protocolId, int packetId) {
        private static final Map<PacketIdentification, String> PACKET_NAME_BY_ID;

        public PacketIdentification(PacketFlow packetFlow, String string, int i) {
            this.direction = packetFlow;
            this.protocolId = string;
            this.packetId = i;
        }

        public String packetName() {
            return (String)PACKET_NAME_BY_ID.getOrDefault(this, "unknown");
        }

        public static PacketIdentification from(RecordedEvent recordedEvent) {
            return new PacketIdentification(recordedEvent.getEventType().getName().equals("minecraft.PacketSent") ? PacketFlow.CLIENTBOUND : PacketFlow.SERVERBOUND, recordedEvent.getString("protocolId"), recordedEvent.getInt("packetId"));
        }

        public PacketFlow direction() {
            return this.direction;
        }

        public String protocolId() {
            return this.protocolId;
        }

        public int packetId() {
            return this.packetId;
        }

        static {
            ImmutableMap.Builder<PacketIdentification, String> builder = ImmutableMap.builder();
            ConnectionProtocol[] var1 = ConnectionProtocol.values();
            int var2 = var1.length;

            for(int var3 = 0; var3 < var2; ++var3) {
                ConnectionProtocol connectionProtocol = var1[var3];
                PacketFlow[] var5 = PacketFlow.values();
                int var6 = var5.length;

                for(int var7 = 0; var7 < var6; ++var7) {
                    PacketFlow packetFlow = var5[var7];
                    Int2ObjectMap<Class<? extends Packet<?>>> int2ObjectMap = connectionProtocol.getPacketsByIds(packetFlow);
                    int2ObjectMap.forEach((integer, class_) -> {
                        builder.put(new PacketIdentification(packetFlow, connectionProtocol.id(), integer), class_.getSimpleName());
                    });
                }
            }

            PACKET_NAME_BY_ID = builder.build();
        }
    }
}

