package net.minecraft.network.packet.c2s.query;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerQueryPacketHandler;

public class ServerStatusC2SPacket extends Packet {
    @Override
    public void read(PacketByteBuf var1) {
    }

    @Override
    public void write(PacketByteBuf var1) {
    }

    public void handle(ServerQueryPacketHandler var1) {
        var1.handleServerStatus(this);
    }

    @Override
    public boolean canBeHandledOffMainThread() {
        return true;
    }
}

