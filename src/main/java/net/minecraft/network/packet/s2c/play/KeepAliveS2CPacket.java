package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class KeepAliveS2CPacket implements Packet {
    private int id;

    public KeepAliveS2CPacket() {
    }

    public KeepAliveS2CPacket(int var1) {
        this.id = var1;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onKeepAlive(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }
}

