package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;

public class ChatMessageS2CPacket implements Packet {
    private Text text;
    private byte type;

    public ChatMessageS2CPacket() {
    }

    public ChatMessageS2CPacket(Text var1) {
        this(var1, (byte)1);
    }

    public ChatMessageS2CPacket(Text var1, byte var2) {
        this.text = var1;
        this.type = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.text = var1.readText();
        this.type = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeText(this.text);
        var1.writeByte(this.type);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onChatMessage(this);
    }

    @Environment(EnvType.CLIENT)
    public Text getMessage() {
        return this.text;
    }

    public boolean isNonChat() {
        return this.type == 1 || this.type == 2;
    }

    @Environment(EnvType.CLIENT)
    public byte getType() {
        return this.type;
    }
}

