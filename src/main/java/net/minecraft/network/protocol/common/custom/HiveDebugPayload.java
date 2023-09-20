package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record HiveDebugPayload(HiveDebugPayload.HiveInfo hiveInfo) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/hive");

    public HiveDebugPayload(FriendlyByteBuf buffer) {
        this(new HiveDebugPayload.HiveInfo(buffer));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        this.hiveInfo.write(buffer);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public record HiveInfo(BlockPos pos, String hiveType, int occupantCount, int honeyLevel, boolean sedated) {
        public HiveInfo(FriendlyByteBuf buffer) {
            this(buffer.readBlockPos(), buffer.readUtf(), buffer.readInt(), buffer.readInt(), buffer.readBoolean());
        }

        public void write(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(this.pos);
            buffer.writeUtf(this.hiveType);
            buffer.writeInt(this.occupantCount);
            buffer.writeInt(this.honeyLevel);
            buffer.writeBoolean(this.sedated);
        }
    }
}

