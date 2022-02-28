package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class RandomStroll extends Behavior<PathfinderMob> {
    private static final int MAX_XZ_DIST = 10;
    private static final int MAX_Y_DIST = 7;
    private final float speedModifier;
    protected final int maxHorizontalDistance;
    protected final int maxVerticalDistance;
    private final boolean mayStrollFromWater;

    public RandomStroll(float speedModifier) {
        this(speedModifier, true);
    }

    public RandomStroll(float speedModifier, boolean mayStrollFromWater) {
        this(speedModifier, 10, 7, mayStrollFromWater);
    }

    public RandomStroll(float speedModifier, int maxHorizontalDistance, int maxVerticalDistance) {
        this(speedModifier, maxHorizontalDistance, maxVerticalDistance, true);
    }

    public RandomStroll(float speedModifier, int maxHorizontalDistance, int maxVerticalDistance, boolean mayStrollFromWater) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.speedModifier = speedModifier;
        this.maxHorizontalDistance = maxHorizontalDistance;
        this.maxVerticalDistance = maxVerticalDistance;
        this.mayStrollFromWater = mayStrollFromWater;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        return this.mayStrollFromWater || !owner.isInWaterOrBubble();
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        Optional<Vec3> optional = Optional.ofNullable(this.getTargetPos(entity));
        entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, optional.map(pos -> new WalkTarget(pos, this.speedModifier, 0)));
    }

    @Nullable
    protected Vec3 getTargetPos(PathfinderMob pathfinder) {
        return LandRandomPos.getPos(pathfinder, this.maxHorizontalDistance, this.maxVerticalDistance);
    }
}

