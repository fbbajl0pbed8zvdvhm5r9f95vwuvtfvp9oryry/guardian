package net.minecraft.world.entity.ai.behavior.warden.Stages;

import com.google.common.collect.ImmutableMap;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.phys.Vec3;

public class StageTwo<E extends Warden> extends Behavior<E> {
    final Vec3 pathfindingOffset;
    final Pose pose;
    final float WALK_SPEED_MODIFIER = 0.7F;
    final int NEXT_STAGE = 3;
    public boolean hasSentWormMessage = false;

    public StageTwo(int i, Vec3 vec3, Pose pose) {
        super(ImmutableMap.of(), i);
        this.pathfindingOffset = vec3;
        this.pose = pose;
    }

    protected boolean checkExtraStartConditions(ServerLevel serverLevel, E warden) {
        return !warden.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent()
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == 2;
    }

    protected boolean canStillUse(ServerLevel serverLevel, E warden, long l) {
        if (serverLevel.players().size() > 0 && !this.hasSentWormMessage) {
            this.hasSentWormMessage = true;
            serverLevel.players().get(0).sendSystemMessage(Component.literal("IT'S DOING THE WORM! THE WORM!"), true);
        }

        return !warden.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent()
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == 2;
    }

    protected void start(ServerLevel serverLevel, E warden, long l) {
        warden.setPose(this.pose);
        warden.lookAt(EntityAnchorArgument.Anchor.EYES, warden.position().add(-1.0, 0.0, 0.0));
    }

    protected void stop(ServerLevel serverLevel, E warden, long l) {
        if (this.stageCleared(warden)) {
            WalkTarget walkTarget = new WalkTarget(warden.position().add(this.pathfindingOffset), 0.7F, 0);
            warden.getBrain().setMemory(MemoryModuleType.WALK_TARGET, walkTarget);
            warden.getBrain().setMemory(MemoryModuleType.ACTING_STAGE, 3);
        } else {
            warden.stopActing();
        }
    }

    protected void tick(ServerLevel serverLevel, E warden, long l) {
        if (!warden.getBrain().hasMemoryValue(MemoryModuleType.WALK_TARGET) && warden.getPose() == Pose.SLEEPING) {
            warden.setPose(Pose.STANDING);
        }

        super.tick(serverLevel, warden, l);
    }

    boolean stageCleared(E warden) {
        return warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent() && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == 3;
    }
}

