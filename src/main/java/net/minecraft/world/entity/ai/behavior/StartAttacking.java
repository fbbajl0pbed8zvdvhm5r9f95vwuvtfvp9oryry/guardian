package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class StartAttacking<E extends Mob> extends Behavior<E> {
    private final Predicate<E> canAttackPredicate;
    private final Function<E, Optional<? extends LivingEntity>> targetFinderFunction;

    public StartAttacking(Predicate<E> canAttackPredicate, Function<E, Optional<? extends LivingEntity>> targetFinderFunction) {
        super(
            ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED)
        );
        this.canAttackPredicate = canAttackPredicate;
        this.targetFinderFunction = targetFinderFunction;
    }

    public StartAttacking(Function<E, Optional<? extends LivingEntity>> targetFinderFunction) {
        this(target -> true, targetFinderFunction);
    }

    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        if (!this.canAttackPredicate.test(owner)) {
            return false;
        }

        Optional<? extends LivingEntity> optional = this.targetFinderFunction.apply(owner);
        return optional.isPresent() ? owner.canAttack(optional.get()) : false;
    }

    protected void start(ServerLevel level, E entity, long gameTime) {
        this.targetFinderFunction.apply(entity).ifPresent(target -> this.setAttackTarget(entity, target));
    }

    private void setAttackTarget(E attackTarget, LivingEntity owner) {
        attackTarget.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, owner);
        attackTarget.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
    }
}

