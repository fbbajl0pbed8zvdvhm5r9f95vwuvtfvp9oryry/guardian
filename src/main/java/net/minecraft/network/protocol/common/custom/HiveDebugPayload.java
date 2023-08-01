package net.minecraft.network.protocol.common.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record HiveDebugPayload(HiveInfo hiveInfo) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/hive");

    public HiveDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this(new HiveInfo(friendlyByteBuf));
    }

    public HiveDebugPayload(HiveInfo hiveInfo) {
        this.hiveInfo = hiveInfo;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        this.hiveInfo.write(friendlyByteBuf);
    }

    public ResourceLocation id() {
        return ID;
    }

    public HiveInfo hiveInfo() {
        return this.hiveInfo;
    }

    public static record HiveInfo(BlockPos pos, String hiveType, int occupantCount, int honeyLevel, boolean sedated) {
        public HiveInfo(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readBlockPos(), friendlyByteBuf.readUtf(), friendlyByteBuf.readInt(), friendlyByteBuf.readInt(), friendlyByteBuf.readBoolean());
        }

        public HiveInfo(BlockPos blockPos, String string, int i, int j, boolean bl) {
            this.pos = blockPos;
            this.hiveType = string;
            this.occupantCount = i;
            this.honeyLevel = j;
            this.sedated = bl;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeBlockPos(this.pos);
            friendlyByteBuf.writeUtf(this.hiveType);
            friendlyByteBuf.writeInt(this.occupantCount);
            friendlyByteBuf.writeInt(this.honeyLevel);
            friendlyByteBuf.writeBoolean(this.sedated);
        }

        public BlockPos pos() {
            return this.pos;
        }

        public String hiveType() {
            return this.hiveType;
        }

        public int occupantCount() {
            return this.occupantCount;
        }

        public int honeyLevel() {
            return this.honeyLevel;
        }

        public boolean sedated() {
            return this.sedated;
        }
    }
}

