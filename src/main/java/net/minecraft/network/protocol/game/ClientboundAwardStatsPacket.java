package net.minecraft.network.protocol.game;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.io.IOException;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.stats.Stat;
import net.minecraft.stats.StatType;

public class ClientboundAwardStatsPacket implements Packet<ClientGamePacketListener> {
    private Object2IntMap<Stat<?>> stats;

    public ClientboundAwardStatsPacket() {
    }

    public ClientboundAwardStatsPacket(Object2IntMap<Stat<?>> stats) {
        this.stats = stats;
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleAwardStats(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        int i = friendlyByteBuf.readVarInt();
        this.stats = new Object2IntOpenHashMap<>(i);

        for (int j = 0; j < i; j++) {
            this.readStat(Registry.STAT_TYPE.byId(friendlyByteBuf.readVarInt()), friendlyByteBuf);
        }
    }

    private <T> void readStat(StatType<T> statType, FriendlyByteBuf friendlyByteBuf) {
        int i = friendlyByteBuf.readVarInt();
        int j = friendlyByteBuf.readVarInt();
        this.stats.put(statType.get(statType.getRegistry().byId(i)), j);
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeVarInt(this.stats.size());

        for (Entry<Stat<?>> entry : this.stats.object2IntEntrySet()) {
            Stat<?> stat = entry.getKey();
            buffer.writeVarInt(Registry.STAT_TYPE.getId(stat.getType()));
            buffer.writeVarInt(this.getId(stat));
            buffer.writeVarInt(entry.getIntValue());
        }
    }

    private <T> int getId(Stat<T> stat) {
        return stat.getType().getRegistry().getId(stat.getValue());
    }

    @Environment(EnvType.CLIENT)
    public Map<Stat<?>, Integer> getStats() {
        return this.stats;
    }
}

