package net.minecraft.network.protocol.common.custom;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public record GoalDebugPayload(int entityId, BlockPos pos, List<GoalDebugPayload.DebugGoal> goals) implements CustomPacketPayload {
    public static final ResourceLocation ID = new ResourceLocation("debug/goal_selector");

    public GoalDebugPayload(FriendlyByteBuf buffer) {
        this(buffer.readInt(), buffer.readBlockPos(), buffer.readList(GoalDebugPayload.DebugGoal::new));
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(this.entityId);
        buffer.writeBlockPos(this.pos);
        buffer.writeCollection(this.goals, (friendlyByteBuf, debugGoal) -> debugGoal.write(friendlyByteBuf));
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public record DebugGoal(int priority, boolean isRunning, String name) {
        public DebugGoal(FriendlyByteBuf buffer) {
            this(buffer.readInt(), buffer.readBoolean(), buffer.readUtf(255));
        }

        public void write(FriendlyByteBuf buffer) {
            buffer.writeInt(this.priority);
            buffer.writeBoolean(this.isRunning);
            buffer.writeUtf(this.name);
        }
    }
}

