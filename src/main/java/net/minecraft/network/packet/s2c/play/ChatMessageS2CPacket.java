package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;

public class ChatMessageS2CPacket implements Packet<ClientPlayPacketHandler> {
    private Text message;
    private byte type;

    public ChatMessageS2CPacket() {
    }

    public ChatMessageS2CPacket(Text text) {
        this(text, (byte)1);
    }

    public ChatMessageS2CPacket(Text text, byte b) {
        this.message = text;
        this.type = b;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.message = packetByteBuf.readText();
        this.type = packetByteBuf.readByte();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeText(this.message);
        packetByteBuf.writeByte(this.type);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleChatMessage(this);
    }

    @Environment(EnvType.CLIENT)
    public Text getMessage() {
        return this.message;
    }

    public boolean isSystemMessage() {
        return this.type == 1 || this.type == 2;
    }

    @Environment(EnvType.CLIENT)
    public byte getType() {
        return this.type;
    }
}

