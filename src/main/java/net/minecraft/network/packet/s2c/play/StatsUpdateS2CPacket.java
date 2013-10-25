package net.minecraft.network.packet.s2c.play;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.util.PacketByteBuf;

public class StatsUpdateS2CPacket extends Packet {
    private Map stats;

    public StatsUpdateS2CPacket() {
    }

    public StatsUpdateS2CPacket(Map var1) {
        this.stats = var1;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onStatsUpdate(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        int var2 = var1.readVarInt();
        this.stats = Maps.newHashMap();

        for (int var3 = 0; var3 < var2; var3++) {
            Stat var4 = Stats.getAStat(var1.readString(32767));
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
            var1.method_7423(((Stat)var3.getKey()).name);
            var1.writeVarInt((Integer)var3.getValue());
        }
    }

    @Override
    public String dataToString() {
        return String.format("count=%d", this.stats.size());
    }

    @Environment(EnvType.CLIENT)
    public Map getStatMap() {
        return this.stats;
    }
}

