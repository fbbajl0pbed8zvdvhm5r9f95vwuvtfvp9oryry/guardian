package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class SelectTradeC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int index;

    public SelectTradeC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public SelectTradeC2SPacket(int i) {
        this.index = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.index = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.index);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleSelectTrade(this);
    }

    public int getIndex() {
        return this.index;
    }
}

