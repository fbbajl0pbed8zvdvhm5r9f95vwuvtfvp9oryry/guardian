package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

public class StatsS2CPacket implements Packet<ClientPlayPacketHandler> {
    private Map<Stat, Integer> stats;

    public StatsS2CPacket() {
    }

    public StatsS2CPacket(Map<Stat, Integer> map) {
        this.stats = map;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleStats(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        int i = packetByteBuf.readVarInt();
        this.stats = Maps.newHashMap();

        for (int j = 0; j < i; j++) {
            Stat stat = Stats.byKey(packetByteBuf.readString(32767));
            int k = packetByteBuf.readVarInt();
            if (stat != null) {
                this.stats.put(stat, k);
            }
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.stats.size());

        for (Entry<Stat, Integer> entry : this.stats.entrySet()) {
            packetByteBuf.writeString(entry.getKey().key);
            packetByteBuf.writeVarInt(entry.getValue());
        }
    }

    @Environment(EnvType.CLIENT)
    public Map<Stat, Integer> getStats() {
        return this.stats;
    }
}

