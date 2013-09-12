package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;

public class ChatMessagePacket extends Packet {
    public String message;
    private boolean system = true;

    public ChatMessagePacket() {
    }

    public ChatMessagePacket(Text var1) {
        this(Text__Serializer.toJson(var1));
    }

    public ChatMessagePacket(Text var1, boolean var2) {
        this(Text__Serializer.toJson(var1), var2);
    }

    public ChatMessagePacket(String var1) {
        this(var1, true);
    }

    public ChatMessagePacket(String var1, boolean var2) {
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
    public void handle(PacketHandler var1) {
        var1.handleChatMessage(this);
    }

    @Override
    public int getSize() {
        return 2 + this.message.length() * 2;
    }

    public boolean isSystemMessage() {
        return this.system;
    }
}

