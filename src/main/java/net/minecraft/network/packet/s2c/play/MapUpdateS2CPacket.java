package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class MapUpdateS2CPacket extends Packet {
    private int id;
    private byte[] colors;

    public MapUpdateS2CPacket() {
    }

    public MapUpdateS2CPacket(int var1, byte[] var2) {
        this.id = var1;
        this.colors = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.colors = new byte[var1.readUnsignedShort()];
        var1.readBytes(this.colors);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeShort(this.colors.length);
        var1.writeBytes(this.colors);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onMapUpdate(this);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, length=%d", this.id, this.colors.length);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public byte[] method_7805() {
        return this.colors;
    }
}

