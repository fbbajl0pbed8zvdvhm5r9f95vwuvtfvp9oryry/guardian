package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class WorldTimeUpdateS2CPacket extends Packet {
    public long tome;
    public long timeOfDay;

    public WorldTimeUpdateS2CPacket() {
    }

    public WorldTimeUpdateS2CPacket(long var1, long var3) {
        this.tome = var1;
        this.timeOfDay = var3;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.tome = var1.readLong();
        this.timeOfDay = var1.readLong();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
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

