package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundLevelEventPacket implements Packet<ClientGamePacketListener> {
    private int type;
    private BlockPos pos;
    /**
     * can be a block/item id or other depending on the soundtype
     */
    private int data;
    /**
     * If true the sound is played across the server
     */
    private boolean globalEvent;

    public ClientboundLevelEventPacket() {
    }

    public ClientboundLevelEventPacket(int type, BlockPos pos, int data, boolean globalEvent) {
        this.type = type;
        this.pos = pos.immutable();
        this.data = data;
        this.globalEvent = globalEvent;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.type = friendlyByteBuf.readInt();
        this.pos = friendlyByteBuf.readBlockPos();
        this.data = friendlyByteBuf.readInt();
        this.globalEvent = friendlyByteBuf.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeInt(this.type);
        buffer.writeBlockPos(this.pos);
        buffer.writeInt(this.data);
        buffer.writeBoolean(this.globalEvent);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleLevelEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public boolean isGlobalEvent() {
        return this.globalEvent;
    }

    @Environment(EnvType.CLIENT)
    public int getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public int getData() {
        return this.data;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }
}

