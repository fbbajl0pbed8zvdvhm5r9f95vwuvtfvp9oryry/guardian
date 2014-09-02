package net.minecraft.network.packet.s2c.play;

import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class CloseScreenS2CPacket implements Packet {
    private int syncId;

    public CloseScreenS2CPacket() {
    }

    public CloseScreenS2CPacket(int var1) {
        this.syncId = var1;
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onCloseScreen(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.syncId = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.syncId);
    }
}

