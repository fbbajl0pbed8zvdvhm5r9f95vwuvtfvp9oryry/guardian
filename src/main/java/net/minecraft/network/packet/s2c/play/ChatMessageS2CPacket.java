package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;

public class ChatMessageS2CPacket extends Packet {
    private String message;
    private boolean system = true;

    public ChatMessageS2CPacket() {
    }

    public ChatMessageS2CPacket(Text var1) {
        this(var1, true);
    }

    public ChatMessageS2CPacket(Text var1, boolean var2) {
        this(Text__Serializer.toJson(var1), var2);
    }

    private ChatMessageS2CPacket(String var1, boolean var2) {
        if (var1.length() > 32767) {
            var1 = var1.substring(0, 32767);
        }

        this.message = var1;
        this.system = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.message = var1.readString(32767);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.message);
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
        return Text__Serializer.fromJson(this.message);
    }

    public boolean isSystemMessage() {
        return this.system;
    }

    @Environment(EnvType.CLIENT)
    public String getMessageJson() {
        return this.message;
    }
}

