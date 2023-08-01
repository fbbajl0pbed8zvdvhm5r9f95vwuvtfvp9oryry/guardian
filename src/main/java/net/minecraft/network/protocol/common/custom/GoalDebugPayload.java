package net.minecraft.network.protocol.common.custom;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record GoalDebugPayload(int entityId, BlockPos pos, List<DebugGoal> goals) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/goal_selector");

    public GoalDebugPayload(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readInt(), friendlyByteBuf.readBlockPos(), friendlyByteBuf.readList(DebugGoal::new));
    }

    public GoalDebugPayload(int i, BlockPos blockPos, List<DebugGoal> list) {
        this.entityId = i;
        this.pos = blockPos;
        this.goals = list;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeInt(this.entityId);
        friendlyByteBuf.writeBlockPos(this.pos);
        friendlyByteBuf.writeCollection(this.goals, (friendlyByteBufx, debugGoal) -> {
            debugGoal.write(friendlyByteBufx);
        });
    }

    public ResourceLocation id() {
        return ID;
    }

    public int entityId() {
        return this.entityId;
    }

    public BlockPos pos() {
        return this.pos;
    }

    public List<DebugGoal> goals() {
        return this.goals;
    }

    public static record DebugGoal(int priority, boolean isRunning, String name) {
        public DebugGoal(FriendlyByteBuf friendlyByteBuf) {
            this(friendlyByteBuf.readInt(), friendlyByteBuf.readBoolean(), friendlyByteBuf.readUtf(255));
        }

        public DebugGoal(int i, boolean bl, String string) {
            this.priority = i;
            this.isRunning = bl;
            this.name = string;
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeInt(this.priority);
            friendlyByteBuf.writeBoolean(this.isRunning);
            friendlyByteBuf.writeUtf(this.name);
        }

        public int priority() {
            return this.priority;
        }

        public boolean isRunning() {
            return this.isRunning;
        }

        public String name() {
            return this.name;
        }
    }
}

