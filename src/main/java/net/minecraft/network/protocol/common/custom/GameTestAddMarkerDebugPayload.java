package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record GameTestAddMarkerDebugPayload(BlockPos pos, int color, String text, int durationMs) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/game_test_add_marker");

    public GameTestAddMarkerDebugPayload(FriendlyByteBuf buffer) {
        this(buffer.readBlockPos(), buffer.readInt(), buffer.readUtf(), buffer.readInt());
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBlockPos(this.pos);
        buffer.writeInt(this.color);
        buffer.writeUtf(this.text);
        buffer.writeInt(this.durationMs);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }
}

