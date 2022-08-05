package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class StopAttackingIfTargetInvalid<E extends Mob> extends Behavior<E> {
    private static final int TIMEOUT_TO_GET_WITHIN_ATTACK_RANGE = 200;
    private final Predicate<LivingEntity> stopAttackingWhen;
    private final BiConsumer<E, LivingEntity> onTargetErased;
    private final boolean canGrowTiredOfTryingToReachTarget;

    public StopAttackingIfTargetInvalid(
        Predicate<LivingEntity> stopAttackingWhen, BiConsumer<E, LivingEntity> onTargetErased, boolean canGrowTiredOfTryingToReachTarget
    ) {
        super(
            ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT, MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE, MemoryStatus.REGISTERED)
        );
        this.stopAttackingWhen = stopAttackingWhen;
        this.onTargetErased = onTargetErased;
        this.canGrowTiredOfTryingToReachTarget = canGrowTiredOfTryingToReachTarget;
    }

    public StopAttackingIfTargetInvalid(Predicate<LivingEntity> stopAttackingWhen, BiConsumer<E, LivingEntity> onTargetErased) {
        this(stopAttackingWhen, onTargetErased, true);
    }

    public StopAttackingIfTargetInvalid(Predicate<LivingEntity> stopAttackingWhen) {
        this(stopAttackingWhen, (mob, livingEntity) -> {});
    }

    public StopAttackingIfTargetInvalid(BiConsumer<E, LivingEntity> onTargetErased) {
        this(target -> false, onTargetErased);
    }

    public StopAttackingIfTargetInvalid() {
        this(target -> false, (mob, livingEntity) -> {});
    }

    protected void start(ServerLevel level, E entity, long gameTime) {
        LivingEntity livingEntity = this.getAttackTarget(entity);
        if (!entity.canAttack(livingEntity)) {
            this.clearAttackTarget(entity);
        } else if (this.canGrowTiredOfTryingToReachTarget && isTiredOfTryingToReachTarget(entity)) {
            this.clearAttackTarget(entity);
        } else if (this.isCurrentTargetDeadOrRemoved(entity)) {
            this.clearAttackTarget(entity);
        } else if (this.isCurrentTargetInDifferentLevel(entity)) {
            this.clearAttackTarget(entity);
        } else if (this.stopAttackingWhen.test(this.getAttackTarget(entity))) {
            this.clearAttackTarget(entity);
        }
    }

    private boolean isCurrentTargetInDifferentLevel(E memoryHolder) {
        return this.getAttackTarget(memoryHolder).level != memoryHolder.level;
    }

    private LivingEntity getAttackTarget(E memoryHolder) {
        return memoryHolder.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get();
    }

    private static <E extends LivingEntity> boolean isTiredOfTryingToReachTarget(E memoryHolder) {
        Optional<Long> optional = memoryHolder.getBrain().getMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE);
        return optional.isPresent() && memoryHolder.level.getGameTime() - optional.get() > 200L;
    }

    private boolean isCurrentTargetDeadOrRemoved(E memoryHolder) {
        Optional<LivingEntity> optional = memoryHolder.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        return optional.isPresent() && !optional.get().isAlive();
    }

    protected void clearAttackTarget(E memoryHolder) {
        this.onTargetErased.accept(memoryHolder, this.getAttackTarget(memoryHolder));
        memoryHolder.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }
}

