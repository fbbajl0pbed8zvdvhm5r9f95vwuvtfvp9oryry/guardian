package net.minecraft.network.protocol.game;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;

public class ClientboundAwardStatsPacket implements Packet<ClientGamePacketListener> {
    private final Object2IntMap<Stat<?>> stats;

    public ClientboundAwardStatsPacket(Object2IntMap<Stat<?>> stats) {
        this.stats = stats;
    }

    public ClientboundAwardStatsPacket(FriendlyByteBuf buffer) {
        this.stats = buffer.readMap(Object2IntOpenHashMap::new, friendlyByteBuf2 -> {
            StatType<?> statType = friendlyByteBuf2.readById(BuiltInRegistries.STAT_TYPE);
            return readStatCap(buffer, statType);
        }, FriendlyByteBuf::readVarInt);
    }

    private static <T> Stat<T> readStatCap(FriendlyByteBuf buffer, StatType<T> statType) {
        return statType.get(buffer.readById(statType.getRegistry()));
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleAwardStats(this);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeMap(this.stats, ClientboundAwardStatsPacket::writeStatCap, FriendlyByteBuf::writeVarInt);
    }

    private static <T> void writeStatCap(FriendlyByteBuf buffer, Stat<T> stat) {
        buffer.writeId(BuiltInRegistries.STAT_TYPE, stat.getType());
        buffer.writeId(stat.getType().getRegistry(), stat.getValue());
    }

    public Map<Stat<?>, Integer> getStats() {
        return this.stats;
    }
}

