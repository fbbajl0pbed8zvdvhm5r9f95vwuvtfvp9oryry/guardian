package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class StopAttackingIfTargetInvalid<E extends Mob> extends Behavior<E> {
    private final Predicate<LivingEntity> stopAttackingWhen;

    public StopAttackingIfTargetInvalid(Predicate<LivingEntity> predicate) {
        super(
            ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED)
        );
        this.stopAttackingWhen = predicate;
    }

    public StopAttackingIfTargetInvalid() {
        this(livingEntity -> false);
    }

    protected void start(ServerLevel level, E entity, long gameTime) {
        if (isTiredOfTryingToReachTarget(entity)) {
            this.clearAttackTarget(entity);
        } else if (this.isCurrentTargetDeadOrRemoved(entity)) {
            this.clearAttackTarget(entity);
        } else if (this.isCurrentTargetInDifferentLevel(entity)) {
            this.clearAttackTarget(entity);
        } else if (!EntitySelector.ATTACK_ALLOWED.test(this.getAttackTarget(entity))) {
            this.clearAttackTarget(entity);
        } else if (this.stopAttackingWhen.test(this.getAttackTarget(entity))) {
            this.clearAttackTarget(entity);
        }
    }

    private boolean isCurrentTargetInDifferentLevel(E mob) {
        return this.getAttackTarget(mob).level != mob.level;
    }

    private LivingEntity getAttackTarget(E mob) {
        return mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
    }

    private static <E extends LivingEntity> boolean isTiredOfTryingToReachTarget(E livingEntity) {
        Optional<Long> optional = livingEntity.getBrain().getMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        return optional.isPresent() && livingEntity.level.getGameTime() - optional.get() > 200L;
    }

    private boolean isCurrentTargetDeadOrRemoved(E mob) {
        Optional<LivingEntity> optional = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        return optional.isPresent() && !optional.get().isAlive();
    }

    private void clearAttackTarget(E mob) {
        mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }
}

