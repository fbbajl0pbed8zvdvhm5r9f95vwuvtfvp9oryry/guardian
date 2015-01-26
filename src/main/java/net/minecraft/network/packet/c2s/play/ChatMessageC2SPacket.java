package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ChatMessageC2SPacket implements Packet<ServerPlayPacketHandler> {
    private String message;

    public ChatMessageC2SPacket() {
    }

    public ChatMessageC2SPacket(String string) {
        if (string.length() > 100) {
            string = string.substring(0, 100);
        }

        this.message = string;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.message = packetByteBuf.readString(100);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.message);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleChatMessage(this);
    }

    public String getMessage() {
        return this.message;
    }
}

