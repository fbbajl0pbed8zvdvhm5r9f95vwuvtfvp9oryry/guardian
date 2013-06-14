package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.PacketHandler;
import org.apache.commons.lang3.StringUtils;

public class CommandSuggestionsPacket extends Packet {
    private String command;

    public CommandSuggestionsPacket() {
    }

    public CommandSuggestionsPacket(String var1) {
        this.command = var1;
    }

    @Override
    public void read(DataInput var1) {
        this.command = readString(var1, 32767);
    }

    @Override
    public void write(DataOutput var1) {
        writeString(StringUtils.substring(this.command, 0, 32767), var1);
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

