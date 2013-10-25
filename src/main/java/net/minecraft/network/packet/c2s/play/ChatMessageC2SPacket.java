package net.minecraft.network.packet.c2s.play;

import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class ChatMessageC2SPacket extends Packet {
    private String chatMessage;

    public ChatMessageC2SPacket() {
    }

    public ChatMessageC2SPacket(String var1) {
        if (var1.length() > 100) {
            var1 = var1.substring(0, 100);
        }

        this.chatMessage = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.chatMessage = var1.readString(100);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(this.chatMessage);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onChatMessage(this);
    }

    @Override
    public String dataToString() {
        return String.format("message='%s'", this.chatMessage);
    }

    public String getChatMessage() {
        return this.chatMessage;
    }
}

