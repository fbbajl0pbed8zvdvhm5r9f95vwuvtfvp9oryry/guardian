package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ResourcePackC2SPacket implements Packet<ServerPlayPacketHandler> {
    private ResourcePackC2SPacket.Response response;

    public ResourcePackC2SPacket() {
    }

    public ResourcePackC2SPacket(ResourcePackC2SPacket.Response response) {
        this.response = response;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.response = packetByteBuf.readEnum(ResourcePackC2SPacket.Response.class);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.response);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleResourcePackResponse(this);
    }

    public enum Response {
        SUCCESSFULLY_LOADED,
        DECLINED,
        FAILED_DOWNLOAD,
        ACCEPTED;
    }
}

