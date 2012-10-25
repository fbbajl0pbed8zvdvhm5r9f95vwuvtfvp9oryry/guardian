package net.minecraft.network.packet.s2c;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class EmptyS2CPacket extends Packet {
    public int field_5274 = 0;

    @Override
    public void readFrom(DataInputStream var1) {
        try {
            this.field_5274 = var1.readByte();
        } catch (Throwable var3) {
            this.field_5274 = 0;
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
    }

    @Override
    public void apply(PacketListener var1) {
        var1.handleEmptyS2CPacket(this);
    }

    @Override
    public int getSize() {
        return 0;
    }
}

