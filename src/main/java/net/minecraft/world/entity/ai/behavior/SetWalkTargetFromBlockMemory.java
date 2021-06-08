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

    public SetWalkTargetFromBlockMemory(MemoryModuleType<GlobalPos> memoryModuleType, float f, int i, int j, int k) {
        super(
            ImmutableMap.of(
                MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
                MemoryStatus.REGISTERED,
                MemoryModuleType.WALK_TARGET,
                MemoryStatus.VALUE_ABSENT,
                memoryModuleType,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.memoryType = memoryModuleType;
        this.speedModifier = f;
        this.closeEnoughDist = i;
        this.tooFarDistance = j;
        this.tooLongUnreachableDuration = k;
    }

    private void dropPOI(Villager villager, long l) {
        Brain<?> brain = villager.getBrain();
        villager.releasePoi(this.memoryType);
        brain.eraseMemory(this.memoryType);
        brain.setMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, l);
    }

    protected void start(ServerLevel level, Villager entity, long gameTime) {
        Brain<?> brain = entity.getBrain();
        brain.getMemory(this.memoryType).ifPresent(globalPos -> {
            if (this.wrongDimension(level, globalPos) || this.tiredOfTryingToFindTarget(level, entity)) {
                this.dropPOI(entity, gameTime);
            } else if (this.tooFar(entity, globalPos)) {
                Vec3 vec3 = null;
                int i = 0;
                int j = 1000;

                while (i < 1000 && (vec3 == null || this.tooFar(entity, GlobalPos.of(level.dimension(), new BlockPos(vec3))))) {
                    vec3 = DefaultRandomPos.getPosTowards(entity, 15, 7, Vec3.atBottomCenterOf(globalPos.pos()), (float) (Math.PI / 2));
                    i++;
                }

                if (i == 1000) {
                    this.dropPOI(entity, gameTime);
                    return;
                }

                brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(vec3, this.speedModifier, this.closeEnoughDist));
            } else if (!this.closeEnough(level, entity, globalPos)) {
                brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(globalPos.pos(), this.speedModifier, this.closeEnoughDist));
            }
        });
    }

    private boolean tiredOfTryingToFindTarget(ServerLevel serverLevel, Villager villager) {
        Optional<Long> optional = villager.getBrain().getMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        return optional.isPresent() ? serverLevel.getGameTime() - optional.get() > this.tooLongUnreachableDuration : false;
    }

    private boolean tooFar(Villager villager, GlobalPos globalPos) {
        return globalPos.pos().distManhattan(villager.blockPosition()) > this.tooFarDistance;
    }

    private boolean wrongDimension(ServerLevel serverLevel, GlobalPos globalPos) {
        return globalPos.dimension() != serverLevel.dimension();
    }

    private boolean closeEnough(ServerLevel serverLevel, Villager villager, GlobalPos globalPos) {
        return globalPos.dimension() == serverLevel.dimension() && globalPos.pos().distManhattan(villager.blockPosition()) <= this.closeEnoughDist;
    }
}

