package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;

public class ChatMessageS2CPacket implements Packet<ClientPlayPacketHandler> {
    private Text message;
    private MessageType type;

    public ChatMessageS2CPacket() {
    }

    public ChatMessageS2CPacket(Text text) {
        this(text, MessageType.SYSTEM);
    }

    public ChatMessageS2CPacket(Text text, MessageType messageType) {
        this.message = text;
        this.type = messageType;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.message = packetByteBuf.readText();
        this.type = MessageType.byId(packetByteBuf.readByte());
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeText(this.message);
        packetByteBuf.writeByte(this.type.getId());
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleChatMessage(this);
    }

    @Environment(EnvType.CLIENT)
    public Text getMessage() {
        return this.message;
    }

    public boolean isSystemMessage() {
        return this.type == MessageType.SYSTEM || this.type == MessageType.GAME_INFO;
    }

    public MessageType getType() {
        return this.type;
    }

    @Override
    public boolean canBeSkipped() {
        return true;
    }
}

