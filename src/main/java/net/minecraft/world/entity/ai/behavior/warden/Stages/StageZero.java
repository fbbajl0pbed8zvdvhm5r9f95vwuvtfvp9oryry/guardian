package net.minecraft.world.entity.ai.behavior.warden.Stages;

import com.google.common.collect.ImmutableMap;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.phys.Vec3;

public class StageZero<E extends Warden> extends Behavior<E> {
    final Vec3 pathfindingOffset;
    final Pose pose;
    final float WALK_SPEED_MODIFIER = 0.7F;
    final int NEXT_STAGE = 1;

    public StageZero(int i, Vec3 vec3, Pose pose) {
        super(ImmutableMap.of(), i);
        this.pathfindingOffset = vec3;
        this.pose = pose;
    }

    protected boolean checkExtraStartConditions(ServerLevel serverLevel, E warden) {
        return !warden.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent()
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == 0;
    }

    protected boolean canStillUse(ServerLevel serverLevel, E warden, long l) {
        return !warden.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent()
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == 0;
    }

    protected void start(ServerLevel serverLevel, E warden, long l) {
        warden.setPose(this.pose);
        warden.lookAt(EntityAnchorArgument.Anchor.EYES, warden.position().add(-1.0, 0.0, 0.0));
        serverLevel.getLevel().playSound(null, serverLevel.getLevel().WARDEN_ARENA_POS, SoundEvents.VILLAGER_CROWD_START, SoundSource.MASTER, 10.0F, 1.0F);
    }

    protected void stop(ServerLevel serverLevel, E warden, long l) {
        if (this.stageCleared(warden)) {
            WalkTarget walkTarget = new WalkTarget(warden.position().add(this.pathfindingOffset), 0.7F, 0);
            warden.getBrain().setMemory(MemoryModuleType.WALK_TARGET, walkTarget);
            warden.getBrain().setMemory(MemoryModuleType.ACTING_STAGE, 1);
        } else {
            if (serverLevel.players().size() > 0) {
                serverLevel.players().get(0).sendSystemMessage(Component.literal("Even the Warden got too tired of waiting for the music to start..."), true);
            }

            warden.stopActing();
        }
    }

    boolean stageCleared(E warden) {
        return warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent() && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == 1;
    }
}

