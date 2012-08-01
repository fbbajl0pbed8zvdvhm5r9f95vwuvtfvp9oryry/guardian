package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ChatMessageS2CPacket extends Packet {
    public static int maxSize = 119;
    public String message;
    private boolean system = true;

    public ChatMessageS2CPacket() {
    }

    public ChatMessageS2CPacket(String var1) {
        this(var1, true);
    }

    public ChatMessageS2CPacket(String var1, boolean var2) {
        if (var1.length() > maxSize) {
            var1 = var1.substring(0, maxSize);
        }

        this.message = var1;
        this.system = var2;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.message = getString(var1, maxSize);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.message, var1);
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

    @Override
    public boolean canApplyAsync() {
        return !this.message.startsWith("/");
    }
}

