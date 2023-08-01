package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record GameTestAddMarkerDebugPayload(BlockPos pos, int color, String text, int durationMs) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/game_test_add_marker");

    public GameTestAddMarkerDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readBlockPos(), friendlyByteBuf.readInt(), friendlyByteBuf.readUtf(), friendlyByteBuf.readInt());
    }

    public GameTestAddMarkerDebugPayload(BlockPos blockPos, int i, String string, int j) {
        this.pos = blockPos;
        this.color = i;
        this.text = string;
        this.durationMs = j;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeBlockPos(this.pos);
        friendlyByteBuf.writeInt(this.color);
        friendlyByteBuf.writeUtf(this.text);
        friendlyByteBuf.writeInt(this.durationMs);
    }

    public ResourceLocation id() {
        return ID;
    }

    public BlockPos pos() {
        return this.pos;
    }

    public int color() {
        return this.color;
    }

    public String text() {
        return this.text;
    }

    public int durationMs() {
        return this.durationMs;
    }
}

