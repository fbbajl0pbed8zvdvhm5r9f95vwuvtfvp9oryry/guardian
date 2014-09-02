package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ScreenHandlerPropertyUpdateS2CPacket implements Packet {
    private int syncId;
    private int propertyId;
    private int value;

    public ScreenHandlerPropertyUpdateS2CPacket() {
    }

    public ScreenHandlerPropertyUpdateS2CPacket(int var1, int var2, int var3) {
        this.syncId = var1;
        this.propertyId = var2;
        this.value = var3;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onScreenHandlerPropertyUpdate(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.syncId = var1.readUnsignedByte();
        this.propertyId = var1.readShort();
        this.value = var1.readShort();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.syncId);
        var1.writeShort(this.propertyId);
        var1.writeShort(this.value);
    }

    @Environment(EnvType.CLIENT)
    public int getSyncId() {
        return this.syncId;
    }

    @Environment(EnvType.CLIENT)
    public int getPropertyId() {
        return this.propertyId;
    }

    @Environment(EnvType.CLIENT)
    public int getValue() {
        return this.value;
    }
}

