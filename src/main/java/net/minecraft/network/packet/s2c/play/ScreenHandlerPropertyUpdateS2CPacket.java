package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ScreenHandlerPropertyUpdateS2CPacket extends Packet {
    public int syncId;
    public int propertyId;
    public int value;

    public ScreenHandlerPropertyUpdateS2CPacket() {
    }

    public ScreenHandlerPropertyUpdateS2CPacket(int var1, int var2, int var3) {
        this.syncId = var1;
        this.propertyId = var2;
        this.value = var3;
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onScreenHandlerPropertyUpdate(this);
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.syncId = var1.readByte();
        this.propertyId = var1.readShort();
        this.value = var1.readShort();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeByte(this.syncId);
        var1.writeShort(this.propertyId);
        var1.writeShort(this.value);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

