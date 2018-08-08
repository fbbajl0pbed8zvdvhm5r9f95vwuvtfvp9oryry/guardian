package net.minecraft.network.packet.s2c.play;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.io.IOException;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatType;
import net.minecraft.util.registry.Registry;

public class StatsS2CPacket implements Packet<ClientPlayPacketHandler> {
    private Object2IntMap<Stat<?>> stats;

    public StatsS2CPacket() {
    }

    public StatsS2CPacket(Object2IntMap<Stat<?>> object2IntMap) {
        this.stats = object2IntMap;
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleStats(this);
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        int i = packetByteBuf.readVarInt();
        this.stats = new Object2IntOpenHashMap<>(i);

        for (int j = 0; j < i; j++) {
            this.readStat(Registry.STAT.get(packetByteBuf.readVarInt()), packetByteBuf);
        }
    }

    private <T> void readStat(StatType<T> statType, PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readVarInt();
        int j = packetByteBuf.readVarInt();
        this.stats.put(statType.get(statType.getRegistry().get(i)), j);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.stats.size());

        for (Entry<Stat<?>> entry : this.stats.object2IntEntrySet()) {
            Stat<?> stat = entry.getKey();
            packetByteBuf.writeVarInt(Registry.STAT.getId(stat.getType()));
            packetByteBuf.writeVarInt(this.getId(stat));
            packetByteBuf.writeVarInt(entry.getIntValue());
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

