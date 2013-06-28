package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class WorldTimeUpdateS2CPacket extends Packet {
    public long tome;
    public long timeOfDay;

    public WorldTimeUpdateS2CPacket() {
    }

    public WorldTimeUpdateS2CPacket(long var1, long var3, boolean var5) {
        this.tome = var1;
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
        this.tome = var1.readLong();
        this.timeOfDay = var1.readLong();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeLong(this.tome);
        var1.writeLong(this.timeOfDay);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onWorldTimeUpdate(this);
    }

    @Override
    public int getSize() {
        return 16;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        return true;
    }

    @Override
    public boolean canApplyAsync() {
        return true;
    }
}

