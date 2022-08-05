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
        this(canAttackPredicate, targetFinderFunction, 60);
    }

    public StartAttacking(Predicate<E> canAttackPredicate, Function<E, Optional<? extends LivingEntity>> targetFinderFunction, int i) {
        super(
            ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED),
            i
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
        this.targetFinderFunction.apply(entity).ifPresent(livingEntity -> setAttackTarget(entity, livingEntity));
    }

    public static <E extends Mob> void setAttackTarget(E mob, LivingEntity attackTarget) {
        mob.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, attackTarget);
        mob.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
    }
}

