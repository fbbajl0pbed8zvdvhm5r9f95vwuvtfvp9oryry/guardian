package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class MapDataS2CPacket extends Packet {
    public short type;
    public short id;
    public byte[] data;

    public MapDataS2CPacket() {
    }

    public MapDataS2CPacket(short var1, short var2, byte[] var3) {
        this.type = var1;
        this.id = var2;
        this.data = var3;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.type = var1.readShort();
        this.id = var1.readShort();
        this.data = new byte[var1.readUnsignedShort()];
        var1.readBytes(this.data);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeShort(this.type);
        var1.writeShort(this.id);
        var1.writeShort(this.data.length);
        var1.writeBytes(this.data);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleMapData(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d, type=%d, length=%d", this.id, this.type, this.data.length);
    }
}

