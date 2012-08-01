package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class CloseHandledScreenS2CPacket extends Packet {
    public int syncId;

    public CloseHandledScreenS2CPacket() {
    }

    public CloseHandledScreenS2CPacket(int var1) {
        this.syncId = var1;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onCloseHandledScreen(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.syncId = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.syncId);
    }

    @Override
    public int getSize() {
        return 1;
    }
}

