package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CloseInventoryMenuS2CPacket implements Packet {
    private int id;

    public CloseInventoryMenuS2CPacket() {
    }

    public CloseInventoryMenuS2CPacket(int var1) {
        this.id = var1;
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleCloseInventoryMenu(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.id);
    }
}

