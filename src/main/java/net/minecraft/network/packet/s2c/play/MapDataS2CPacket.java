package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class MapDataS2CPacket extends Packet {
    private int id;
    private byte[] data;

    public MapDataS2CPacket() {
    }

    public MapDataS2CPacket(int var1, byte[] var2) {
        this.id = var1;
        this.data = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.data = new byte[var1.readUnsignedShort()];
        var1.readBytes(this.data);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeShort(this.data.length);
        var1.writeBytes(this.data);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleMapData(this);
    }

    @Override
    public String asString() {
        return String.format("id=%d, length=%d", this.id, this.data.length);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public byte[] getData() {
        return this.data;
    }
}

