package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.util.math.BlockPos;

public class CommandBlockC2SPacket implements Packet<ServerPlayPacketHandler> {
    private BlockPos pos;
    private String input;
    private boolean trackOutput;
    private boolean conditional;
    private boolean auto;
    private CommandBlockBlockEntity.Mode mode;

    public CommandBlockC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CommandBlockC2SPacket(BlockPos blockPos, String string, CommandBlockBlockEntity.Mode mode, boolean bl, boolean bl2, boolean bl3) {
        this.pos = blockPos;
        this.input = string;
        this.trackOutput = bl;
        this.conditional = bl2;
        this.auto = bl3;
        this.mode = mode;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.pos = packetByteBuf.readBlockPos();
        this.input = packetByteBuf.readString(32767);
        this.mode = packetByteBuf.readEnum(CommandBlockBlockEntity.Mode.class);
        int i = packetByteBuf.readByte();
        this.trackOutput = (i & 1) != 0;
        this.conditional = (i & 2) != 0;
        this.auto = (i & 4) != 0;
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeBlockPos(this.pos);
        packetByteBuf.writeString(this.input);
        packetByteBuf.writeEnum(this.mode);
        int i = 0;
        if (this.trackOutput) {
            i |= 1;
        }

        if (this.conditional) {
            i |= 2;
        }

        if (this.auto) {
            i |= 4;
        }

        packetByteBuf.writeByte(i);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleCommandBlock(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public String getInput() {
        return this.input;
    }

    public boolean getTrackOutput() {
        return this.trackOutput;
    }

    public boolean getConditional() {
        return this.conditional;
    }

    public boolean getAuto() {
        return this.auto;
    }

    public CommandBlockBlockEntity.Mode getMode() {
        return this.mode;
    }
}

