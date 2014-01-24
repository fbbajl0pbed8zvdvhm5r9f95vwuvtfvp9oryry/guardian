package net.minecraft.network.packet.c2s.play;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import org.apache.commons.lang3.StringUtils;

public class CommandSuggestionsC2SPacket extends Packet {
    private String command;

    public CommandSuggestionsC2SPacket() {
    }

    public CommandSuggestionsC2SPacket(String var1) {
        this.command = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.command = var1.readString(32767);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(StringUtils.substring(this.command, 0, 32767));
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleCommandSuggestions(this);
    }

    public String getCommand() {
        return this.command;
    }

    @Override
    public String asString() {
        return String.format("message='%s'", this.command);
    }
}

