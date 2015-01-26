package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class SelectSlotC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int slot;

    public SelectSlotC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public SelectSlotC2SPacket(int i) {
        this.slot = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.slot = packetByteBuf.readShort();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeShort(this.slot);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleSelectSlot(this);
    }

    public int getSlot() {
        return this.slot;
    }
}

