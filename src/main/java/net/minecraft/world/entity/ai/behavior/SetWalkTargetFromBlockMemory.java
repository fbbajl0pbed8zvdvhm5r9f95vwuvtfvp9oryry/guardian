package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;

public class SetWalkTargetFromBlockMemory extends Behavior<Villager> {
    private final MemoryModuleType<GlobalPos> memoryType;
    private final float speedModifier;
    private final int closeEnoughDist;
    private final int tooFarDistance;
    private final int tooLongUnreachableDuration;

    public SetWalkTargetFromBlockMemory(
        MemoryModuleType<GlobalPos> memoryType, float speedModifier, int closeEnoughDist, int tooFarDistance, int tooLongUnreachableDuration
    ) {
        super(
            ImmutableMap.of(
                MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
                MemoryStatus.REGISTERED,
                MemoryModuleType.WALK_TARGET,
                MemoryStatus.VALUE_ABSENT,
                memoryType,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.memoryType = memoryType;
        this.speedModifier = speedModifier;
        this.closeEnoughDist = closeEnoughDist;
        this.tooFarDistance = tooFarDistance;
        this.tooLongUnreachableDuration = tooLongUnreachableDuration;
    }

    private void dropPOI(Villager villager, long time) {
        Brain<?> brain = villager.getBrain();
        villager.releasePoi(this.memoryType);
        brain.eraseMemory(this.memoryType);
        brain.setMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, time);
    }

    protected void start(ServerLevel level, Villager entity, long gameTime) {
        Brain<?> brain = entity.getBrain();
        brain.getMemory(this.memoryType).ifPresent(memory -> {
            if (this.wrongDimension(level, memory) || this.tiredOfTryingToFindTarget(level, entity)) {
                this.dropPOI(entity, gameTime);
            } else if (this.tooFar(entity, memory)) {
                Vec3 vec3 = null;
                int i = 0;
                int j = 1000;

                while (i < 1000 && (vec3 == null || this.tooFar(entity, GlobalPos.of(level.dimension(), new BlockPos(vec3))))) {
                    vec3 = DefaultRandomPos.getPosTowards(entity, 15, 7, Vec3.atBottomCenterOf(memory.pos()), (float) (Math.PI / 2));
                    i++;
                }

                if (i == 1000) {
                    this.dropPOI(entity, gameTime);
                    return;
                }

                brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(vec3, this.speedModifier, this.closeEnoughDist));
            } else if (!this.closeEnough(level, entity, memory)) {
                brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(memory.pos(), this.speedModifier, this.closeEnoughDist));
            }
        });
    }

    private boolean tiredOfTryingToFindTarget(ServerLevel level, Villager villager) {
        Optional<Long> optional = villager.getBrain().getMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        return optional.isPresent() ? level.getGameTime() - optional.get() > this.tooLongUnreachableDuration : false;
    }

    private boolean tooFar(Villager villager, GlobalPos memoryType) {
        return memoryType.pos().distManhattan(villager.blockPosition()) > this.tooFarDistance;
    }

    private boolean wrongDimension(ServerLevel level, GlobalPos memoryPos) {
        return memoryPos.dimension() != level.dimension();
    }

    private boolean closeEnough(ServerLevel level, Villager villager, GlobalPos memoryPos) {
        return memoryPos.dimension() == level.dimension() && memoryPos.pos().distManhattan(villager.blockPosition()) <= this.closeEnoughDist;
    }
}

