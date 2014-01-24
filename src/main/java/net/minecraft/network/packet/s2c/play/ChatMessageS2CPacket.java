package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;

public class ChatMessageS2CPacket extends Packet {
    private Text message;
    private byte type;

    public ChatMessageS2CPacket() {
    }

    public ChatMessageS2CPacket(Text var1) {
        this(var1, (byte)1);
    }

    public ChatMessageS2CPacket(Text var1, byte var2) {
        this.message = var1;
        this.type = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.message = Text__Serializer.fromJson(var1.readString(32767));
        this.type = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(Text__Serializer.toJson(this.message));
        var1.writeByte(this.type);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleChatMessage(this);
    }

    @Override
    public String asString() {
        return String.format("message='%s'", this.message);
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

