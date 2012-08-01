package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ChatSuggestionS2CPacket extends Packet {
    /**
     * The data of this suggestion.
     * 
     * <p>If the packet is from the client then this is the player's typed text,
     * else it's a list of suggestions separated by {@code '\u0000'}.
     */
    private String data;

    public ChatSuggestionS2CPacket() {
    }

    public ChatSuggestionS2CPacket(String var1) {
        this.data = var1;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.data = getString(var1, ChatMessageS2CPacket.maxSize);
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.data, var1);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onChatSuggestions(this);
    }

    @Override
    public int getSize() {
        return 2 + this.data.length() * 2;
    }

    public String getData() {
        return this.data;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        return true;
    }
}

