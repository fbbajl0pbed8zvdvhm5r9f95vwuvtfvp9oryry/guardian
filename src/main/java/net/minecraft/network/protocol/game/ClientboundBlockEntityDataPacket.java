package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundBlockEntityDataPacket implements Packet<ClientGamePacketListener> {
    private BlockPos pos;
    /**
     * Used only for vanilla tile entities
     */
    private int type;
    private CompoundTag tag;

    public ClientboundBlockEntityDataPacket() {
    }

    public ClientboundBlockEntityDataPacket(BlockPos pos, int type, CompoundTag tag) {
        this.pos = pos;
        this.type = type;
        this.tag = tag;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.pos = friendlyByteBuf.readBlockPos();
        this.type = friendlyByteBuf.readUnsignedByte();
        this.tag = friendlyByteBuf.readNbt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeBlockPos(this.pos);
        buffer.writeByte((byte)this.type);
        buffer.writeNbt(this.tag);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleBlockEntityData(this);
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPos() {
        return this.pos;
    }

    @Environment(EnvType.CLIENT)
    public int getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public CompoundTag getTag() {
        return this.tag;
    }
}

