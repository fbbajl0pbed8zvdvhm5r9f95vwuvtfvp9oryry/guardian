package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundJigsawGeneratePacket implements Packet<ServerGamePacketListener> {
    private BlockPos pos;
    private int levels;
    private boolean keepJigsaws;

    public ServerboundJigsawGeneratePacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundJigsawGeneratePacket(BlockPos pos, int levels, boolean keepJigsaws) {
        this.pos = pos;
        this.levels = levels;
        this.keepJigsaws = keepJigsaws;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.pos = friendlyByteBuf.readBlockPos();
        this.levels = friendlyByteBuf.readVarInt();
        this.keepJigsaws = friendlyByteBuf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeBlockPos(this.pos);
        buffer.writeVarInt(this.levels);
        buffer.writeBoolean(this.keepJigsaws);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleJigsawGenerate(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public int levels() {
        return this.levels;
    }

    public boolean keepJigsaws() {
        return this.keepJigsaws;
    }
}

