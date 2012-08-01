package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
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
    public void readFrom(DataInputStream var1) {
        this.reason = getString(var1, 256);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.reason, var1);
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

