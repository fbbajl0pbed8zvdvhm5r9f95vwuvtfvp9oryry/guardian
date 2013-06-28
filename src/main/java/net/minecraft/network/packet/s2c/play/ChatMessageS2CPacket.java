package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.text.ChatMessage;

public class ChatMessageS2CPacket extends Packet {
    public String message;
    private boolean system = true;

    public ChatMessageS2CPacket() {
    }

    public ChatMessageS2CPacket(ChatMessage var1) {
        this(var1.toJson());
    }

    public ChatMessageS2CPacket(ChatMessage var1, boolean var2) {
        this(var1.toJson(), var2);
    }

    public ChatMessageS2CPacket(String var1) {
        this(var1, true);
    }

    public ChatMessageS2CPacket(String var1, boolean var2) {
        if (var1.length() > 32767) {
            var1 = var1.substring(0, 32767);
        }

        this.message = var1;
        this.system = var2;
    }

    @Override
    public void read(DataInput var1) {
        this.message = readString(var1, 32767);
    }

    @Override
    public void write(DataOutput var1) {
        writeString(this.message, var1);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onChatMessage(this);
    }

    @Override
    public int getSize() {
        return 2 + this.message.length() * 2;
    }

    public boolean isSystemMessage() {
        return this.system;
    }
}

