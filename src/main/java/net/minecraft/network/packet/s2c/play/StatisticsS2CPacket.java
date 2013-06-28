package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class StatisticsS2CPacket extends Packet {
    public int id;
    public int amount;

    public StatisticsS2CPacket() {
    }

    public StatisticsS2CPacket(int var1, int var2) {
        this.id = var1;
        this.amount = var2;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onStatistics(this);
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
        this.amount = var1.readInt();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.amount);
    }

    @Override
    public int getSize() {
        return 6;
    }

    @Override
    public boolean canApplyAsync() {
        return true;
    }
}

