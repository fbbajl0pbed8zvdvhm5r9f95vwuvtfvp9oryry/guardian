package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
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
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.amount = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.amount);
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

