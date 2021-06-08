package net.minecraft.network.protocol.game;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundBlockEntityDataPacket implements Packet<ClientGamePacketListener> {
    public static final int TYPE_MOB_SPAWNER = 1;
    public static final int TYPE_ADV_COMMAND = 2;
    public static final int TYPE_BEACON = 3;
    public static final int TYPE_SKULL = 4;
    public static final int TYPE_CONDUIT = 5;
    public static final int TYPE_BANNER = 6;
    public static final int TYPE_STRUCT_COMMAND = 7;
    public static final int TYPE_END_GATEWAY = 8;
    public static final int TYPE_SIGN = 9;
    public static final int TYPE_BED = 11;
    public static final int TYPE_JIGSAW = 12;
    public static final int TYPE_CAMPFIRE = 13;
    public static final int TYPE_BEEHIVE = 14;
    private final BlockPos pos;
    /**
     * Used only for vanilla tile entities
     */
    private final int type;
    private final CompoundTag tag;

    public ClientboundBlockEntityDataPacket(BlockPos pos, int type, CompoundTag tag) {
        this.pos = pos;
        this.type = type;
        this.tag = tag;
    }

    public ClientboundBlockEntityDataPacket(FriendlyByteBuf buffer) {
        this.pos = buffer.readBlockPos();
        this.type = buffer.readUnsignedByte();
        this.tag = buffer.readNbt();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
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

    public BlockPos getPos() {
        return this.pos;
    }

    public int getType() {
        return this.type;
    }

    public CompoundTag getTag() {
        return this.tag;
    }
}

