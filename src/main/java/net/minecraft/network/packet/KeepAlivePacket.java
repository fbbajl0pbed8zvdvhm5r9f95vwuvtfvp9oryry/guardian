package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class KeepAlivePacket extends Packet {
    public int timeMillis;

    public KeepAlivePacket() {
    }

    public KeepAlivePacket(int var1) {
        this.timeMillis = var1;
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleKeepAlive(this);
    }

    @Override
    public void read(DataInputStream var1) {
        this.timeMillis = var1.readInt();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.timeMillis);
    }

    @Override
    public int getSize() {
        return 4;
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

