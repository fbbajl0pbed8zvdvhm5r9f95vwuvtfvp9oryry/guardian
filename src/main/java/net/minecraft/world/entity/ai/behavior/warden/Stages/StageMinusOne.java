package net.minecraft.world.entity.ai.behavior.warden.Stages;

import com.google.common.collect.ImmutableMap;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.warden.Warden;

public class StageMinusOne<E extends Warden> extends Behavior<E> {
    final Pose pose;
    final int NEXT_STAGE = 0;

    public StageMinusOne(int i, Pose pose) {
        super(ImmutableMap.of(), i);
        this.pose = pose;
    }

    protected boolean checkExtraStartConditions(ServerLevel serverLevel, E warden) {
        return !warden.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent()
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == -1;
    }

    protected boolean canStillUse(ServerLevel serverLevel, E warden, long l) {
        return !warden.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET)
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent()
            && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == -1;
    }

    protected void start(ServerLevel serverLevel, E warden, long l) {
        warden.setPose(this.pose);
        warden.lookAt(EntityAnchorArgument.Anchor.EYES, warden.position().add(-1.0, 0.0, 0.0));
    }

    protected void stop(ServerLevel serverLevel, E warden, long l) {
        if (!this.stageCleared(warden)) {
            warden.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER).ifPresent(warden::setAttackTarget);
            warden.getBrain().eraseMemory(MemoryModuleType.ACTING_STAGE);
            warden.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            warden.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        }
    }

    boolean stageCleared(E warden) {
        return warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).isPresent() && warden.getBrain().getMemory(MemoryModuleType.ACTING_STAGE).get() == 0;
    }
}

