package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1983;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.text.Text;
import net.minecraft.util.PacketByteBuf;

public class ChatMessageS2CPacket extends Packet {
    private Text text;
    private boolean nonChat = true;

    public ChatMessageS2CPacket() {
    }

    public ChatMessageS2CPacket(Text var1) {
        this(var1, true);
    }

    public ChatMessageS2CPacket(Text var1, boolean var2) {
        this.text = var1;
        this.nonChat = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.text = class_1983.method_7479(var1.readString(32767));
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(class_1983.method_7476(this.text));
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onChatMessage(this);
    }

    @Override
    public String dataToString() {
        return String.format("message='%s'", this.text);
    }

    @Environment(EnvType.CLIENT)
    public Text getMessage() {
        return this.text;
    }

    public boolean isNonChat() {
        return this.nonChat;
    }
}

