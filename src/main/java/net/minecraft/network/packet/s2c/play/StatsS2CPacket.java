package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

public class StatsS2CPacket extends Packet {
    private Map stats;

    public StatsS2CPacket() {
    }

    public StatsS2CPacket(Map var1) {
        this.stats = var1;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleStats(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        int var2 = var1.readVarInt();
        this.stats = Maps.newHashMap();

        for (int var3 = 0; var3 < var2; var3++) {
            Stat var4 = Stats.byKey(var1.readString(32767));
            int var5 = var1.readVarInt();
            if (var4 != null) {
                this.stats.put(var4, var5);
            }
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.stats.size());

        for (Entry var3 : this.stats.entrySet()) {
            var1.writeString(((Stat)var3.getKey()).key);
            var1.writeVarInt((Integer)var3.getValue());
        }
    }

    @Override
    public String asString() {
        return String.format("count=%d", this.stats.size());
    }

    @Environment(EnvType.CLIENT)
    public Map getStats() {
        return this.stats;
    }
}

