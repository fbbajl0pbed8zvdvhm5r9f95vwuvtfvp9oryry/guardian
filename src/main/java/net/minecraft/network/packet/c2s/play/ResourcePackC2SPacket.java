package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ResourcePackC2SPacket implements Packet<ServerPlayPacketHandler> {
    private String hash;
    private ResourcePackC2SPacket.Response response;

    public ResourcePackC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ResourcePackC2SPacket(String string, ResourcePackC2SPacket.Response response) {
        if (string.length() > 40) {
            string = string.substring(0, 40);
        }

        this.hash = string;
        this.response = response;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.hash = packetByteBuf.readString(40);
        this.response = packetByteBuf.readEnum(ResourcePackC2SPacket.Response.class);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.hash);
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

