package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.stat.ServerPlayerStats;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

public class StatsS2CPacket extends Packet {
    public final Map stats = Maps.newHashMap();

    public StatsS2CPacket() {
    }

    public StatsS2CPacket(ServerPlayerStats var1) {
        for (Stat var3 : var1.takeDirty()) {
            this.stats.put(var3, var1.get(var3));
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleStats(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        int var2 = var1.readInt();

        for (int var3 = 0; var3 < var2; var3++) {
            Stat var4 = Stats.byKey(var1.readString(32767));
            int var5 = var1.readInt();
            if (var4 != null) {
                this.stats.put(var4, var5);
            }
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.stats.size());

        for (Entry var3 : this.stats.entrySet()) {
            var1.writeString(((Stat)var3.getKey()).key);
            var1.writeInt((Integer)var3.getValue());
        }
    }

    @Override
    public String asString() {
        return String.format("count=%d", this.stats.size());
    }
}

