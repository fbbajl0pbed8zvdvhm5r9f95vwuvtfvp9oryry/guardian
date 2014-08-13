package net.minecraft.network.packet.c2s.play;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.StringUtils;

public class CommandSuggestionsC2SPacket implements Packet {
    private String command;
    private BlockPos pos;

    public CommandSuggestionsC2SPacket() {
    }

    public CommandSuggestionsC2SPacket(String var1) {
        this(var1, null);
    }

    public CommandSuggestionsC2SPacket(String var1, BlockPos var2) {
        this.command = var1;
        this.pos = var2;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.command = var1.readString(32767);
        boolean var2 = var1.readBoolean();
        if (var2) {
            this.pos = var1.readBlockPos();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(StringUtils.substring(this.command, 0, 32767));
        boolean var2 = this.pos != null;
        var1.writeBoolean(var2);
        if (var2) {
            var1.writeBlockPos(this.pos);
        }
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleCommandSuggestions(this);
    }

    public String getCommand() {
        return this.command;
    }

    public BlockPos getPos() {
        return this.pos;
    }
}

