package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class BabyFollowAdult<E extends AgeableMob> extends Behavior<E> {
    private final UniformInt followRange;
    private final Function<LivingEntity, Float> speedModifier;

    public BabyFollowAdult(UniformInt followRange, float speedModifier) {
        this(followRange, livingEntity -> speedModifier);
    }

    public BabyFollowAdult(UniformInt followRange, Function<LivingEntity, Float> speedModifier) {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_ADULT, MemoryStatus.VALUE_PRESENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.followRange = followRange;
        this.speedModifier = speedModifier;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        if (!owner.isBaby()) {
            return false;
        }

        AgeableMob ageableMob = this.getNearestAdult(owner);
        return owner.closerThan(ageableMob, this.followRange.getMaxValue() + 1) && !owner.closerThan(ageableMob, this.followRange.getMinValue());
    }

    protected void start(ServerLevel level, E entity, long gameTime) {
        BehaviorUtils.setWalkAndLookTargetMemories(entity, this.getNearestAdult(entity), this.speedModifier.apply(entity), this.followRange.getMinValue() - 1);
    }

    private AgeableMob getNearestAdult(E entity) {
        return entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_ADULT).get();
    }
}

