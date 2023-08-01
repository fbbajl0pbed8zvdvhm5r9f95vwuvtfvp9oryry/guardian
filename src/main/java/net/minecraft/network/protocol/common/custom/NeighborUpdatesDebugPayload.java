package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record NeighborUpdatesDebugPayload(long time, BlockPos pos) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/neighbors_update");

    public NeighborUpdatesDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readVarLong(), friendlyByteBuf.readBlockPos());
    }

    public NeighborUpdatesDebugPayload(long l, BlockPos blockPos) {
        this.time = l;
        this.pos = blockPos;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeVarLong(this.time);
        friendlyByteBuf.writeBlockPos(this.pos);
    }

    public ResourceLocation id() {
        return ID;
    }

    public long time() {
        return this.time;
    }

    public BlockPos pos() {
        return this.pos;
    }
}

