package net.minecraft.network.packet.c2s.play;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ChatMessageC2SPacket extends Packet {
    private String message;

    public ChatMessageC2SPacket() {
    }

    public ChatMessageC2SPacket(String var1) {
        if (var1.length() > 100) {
            var1 = var1.substring(0, 100);
        }

        this.message = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.message = var1.readString(100);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.message);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleChatMessage(this);
    }

    @Override
    public String asString() {
        return String.format("message='%s'", this.message);
    }

    public String getMessage() {
        return this.message;
    }
}

