package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class DisconnectS2CPacket extends Packet {
    public String reason;

    public DisconnectS2CPacket() {
    }

    public DisconnectS2CPacket(String var1) {
        this.reason = var1;
    }

    @Override
    public void read(DataInput var1) {
        this.reason = readString(var1, 256);
    }

    @Override
    public void write(DataOutput var1) {
        writeString(this.reason, var1);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onDisconnect(this);
    }

    @Override
    public int getSize() {
        return this.reason.length();
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        return true;
    }
}

