package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;

public class StatPacket extends Packet {
    public int statId;
    public int value;

    public StatPacket() {
    }

    public StatPacket(int var1, int var2) {
        this.statId = var1;
        this.value = var2;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleStat(this);
    }

    @Override
    public void read(DataInput var1) {
        this.statId = var1.readInt();
        this.value = var1.readByte();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.statId);
        var1.writeByte(this.value);
    }

    @Override
    public int getSize() {
        return 6;
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }
}

