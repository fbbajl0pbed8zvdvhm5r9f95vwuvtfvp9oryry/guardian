package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;

public class WorldTimePacket extends Packet {
    public long time;
    public long timeOfDay;

    public WorldTimePacket() {
    }

    public WorldTimePacket(long var1, long var3, boolean var5) {
        this.time = var1;
        this.timeOfDay = var3;
        if (!var5) {
            this.timeOfDay = -this.timeOfDay;
            if (this.timeOfDay == 0L) {
                this.timeOfDay = -1L;
            }
        }
    }

    @Override
    public void read(DataInput var1) {
        this.time = var1.readLong();
        this.timeOfDay = var1.readLong();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeLong(this.time);
        var1.writeLong(this.timeOfDay);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleWorldTime(this);
    }

    @Override
    public int getSize() {
        return 16;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        return true;
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }
}

