package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class CommandSuggestionsPacket extends Packet {
    private String command;

    public CommandSuggestionsPacket() {
    }

    public CommandSuggestionsPacket(String var1) {
        this.command = var1;
    }

    @Override
    public void read(DataInputStream var1) {
        this.command = readString(var1, ChatMessagePacket.MAX_LENGTH);
    }

    @Override
    public void write(DataOutputStream var1) {
        writeString(this.command, var1);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleCommandSuggestions(this);
    }

    @Override
    public int getSize() {
        return 2 + this.command.length() * 2;
    }

    public String getCommand() {
        return this.command;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        return true;
    }
}

