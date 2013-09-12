package net.minecraft.network.packet;

import com.google.common.collect.Maps;
import java.io.DataInput;
import java.io.DataOutput;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.network.PacketHandler;
import net.minecraft.server.stat.ServerPlayerStats;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;

public class StatsPacket extends Packet {
    public final Map stats = Maps.newHashMap();

    public StatsPacket() {
    }

    public StatsPacket(ServerPlayerStats var1) {
        for (Stat var3 : var1.takeDirty()) {
            this.stats.put(var3, var1.get(var3));
        }
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleStats(this);
    }

    @Override
    public void read(DataInput var1) {
        int var2 = var1.readInt();

        for (int var3 = 0; var3 < var2; var3++) {
            Stat var4 = Stats.byKey(readString(var1, 32767));
            int var5 = var1.readInt();
            if (var4 != null) {
                this.stats.put(var4, var5);
            }
        }
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.stats.size());

        for (Entry var3 : this.stats.entrySet()) {
            writeString(((Stat)var3.getKey()).key, var1);
            var1.writeInt((Integer)var3.getValue());
        }
    }

    @Override
    public int getSize() {
        return 4 + this.stats.size() * 6;
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }
}

