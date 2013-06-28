package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class KeepAliveS2CPacket extends Packet {
    public int id;

    public KeepAliveS2CPacket() {
    }

    public KeepAliveS2CPacket(int var1) {
        this.id = var1;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onKeepAlive(this);
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
    }

    @Override
    public int getSize() {
        return 4;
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

