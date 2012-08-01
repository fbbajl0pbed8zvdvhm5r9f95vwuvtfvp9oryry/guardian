package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class ChatMessagePacket extends Packet {
    public static int MAX_LENGTH = 119;
    public String message;
    private boolean system = true;

    public ChatMessagePacket() {
    }

    public ChatMessagePacket(String var1) {
        this(var1, true);
    }

    public ChatMessagePacket(String var1, boolean var2) {
        if (var1.length() > MAX_LENGTH) {
            var1 = var1.substring(0, MAX_LENGTH);
        }

        this.message = var1;
        this.system = var2;
    }

    @Override
    public void read(DataInputStream var1) {
        this.message = readString(var1, MAX_LENGTH);
    }

    @Override
    public void write(DataOutputStream var1) {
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

    @Override
    public boolean canBeHandledOffMainThread() {
        return !this.message.startsWith("/");
    }
}

