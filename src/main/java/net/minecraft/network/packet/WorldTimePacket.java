package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class WorldTimePacket extends Packet {
    public long time;

    public WorldTimePacket() {
    }

    public WorldTimePacket(long var1) {
        this.time = var1;
    }

    @Override
    public void read(DataInputStream var1) {
        this.time = var1.readLong();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeLong(this.time);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleWorldTime(this);
    }

    @Override
    public int getSize() {
        return 8;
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

