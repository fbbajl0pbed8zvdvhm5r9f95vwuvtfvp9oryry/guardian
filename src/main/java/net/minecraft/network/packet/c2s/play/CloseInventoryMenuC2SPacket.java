package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class CloseInventoryMenuC2SPacket implements Packet {
    private int id;

    public CloseInventoryMenuC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CloseInventoryMenuC2SPacket(int var1) {
        this.id = var1;
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleCloseInventoryMenu(this);
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.id);
    }
}

