package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundSignUpdatePacket implements Packet<ServerGamePacketListener> {
    private BlockPos pos;
    private String[] lines;

    public ServerboundSignUpdatePacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundSignUpdatePacket(BlockPos pos, String line0, String line1, String line2, String line3) {
        this.pos = pos;
        this.lines = new String[]{line0, line1, line2, line3};
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.pos = friendlyByteBuf.readBlockPos();
        this.lines = new String[4];

        for (int i = 0; i < 4; i++) {
            this.lines[i] = friendlyByteBuf.readUtf(384);
        }
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeBlockPos(this.pos);

        for (int i = 0; i < 4; i++) {
            buffer.writeUtf(this.lines[i]);
        }
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleSignUpdate(this);
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public String[] getLines() {
        return this.lines;
    }
}

