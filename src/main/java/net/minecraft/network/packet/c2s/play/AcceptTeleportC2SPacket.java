package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class AcceptTeleportC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int id;

    public AcceptTeleportC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public AcceptTeleportC2SPacket(int i) {
        this.id = i;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleAcceptTeleport(this);
    }

    public int getId() {
        return this.id;
    }
}

