package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;
import org.apache.commons.lang3.StringUtils;

public class CommandSuggestionsC2SPacket implements Packet<ServerPlayPacketHandler> {
    private String command;
    private boolean requireLeadingSlash;
    @Nullable
    private BlockPos pos;

    public CommandSuggestionsC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CommandSuggestionsC2SPacket(String string, @Nullable BlockPos blockPos, boolean bl) {
        this.command = string;
        this.pos = blockPos;
        this.requireLeadingSlash = bl;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.command = packetByteBuf.readString(32767);
        this.requireLeadingSlash = packetByteBuf.readBoolean();
        boolean bl = packetByteBuf.readBoolean();
        if (bl) {
            this.pos = packetByteBuf.readBlockPos();
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(StringUtils.substring(this.command, 0, 32767));
        packetByteBuf.writeBoolean(this.requireLeadingSlash);
        boolean bl = this.pos != null;
        packetByteBuf.writeBoolean(bl);
        if (bl) {
            packetByteBuf.writeBlockPos(this.pos);
        }
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleCommandSuggestions(this);
    }

    public String getCommand() {
        return this.command;
    }

    @Nullable
    public BlockPos getPos() {
        return this.pos;
    }

    public boolean requireLeadingSlash() {
        return this.requireLeadingSlash;
    }
}

