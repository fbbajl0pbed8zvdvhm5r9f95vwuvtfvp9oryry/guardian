package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.shapes.CollisionContext;

public class TryFindLandNearWater extends Behavior<PathfinderMob> {
    private final int range;
    private final float speedModifier;
    private long nextOkStartTime;

    public TryFindLandNearWater(int range, float speedModifier) {
        super(
            ImmutableMap.of(
                MemoryModuleType.ATTACK_TARGET,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.WALK_TARGET,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.LOOK_TARGET,
                MemoryStatus.REGISTERED
            )
        );
        this.range = range;
        this.speedModifier = speedModifier;
    }

    protected void stop(ServerLevel level, PathfinderMob entity, long gameTime) {
        this.nextOkStartTime = gameTime + 40L;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        return !owner.level.getFluidState(owner.blockPosition()).is(FluidTags.WATER);
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        if (gameTime >= this.nextOkStartTime) {
            CollisionContext collisionContext = CollisionContext.of(entity);
            BlockPos blockPos = entity.blockPosition();
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

            for (BlockPos blockPos2 : BlockPos.withinManhattan(blockPos, this.range, this.range, this.range)) {
                if ((blockPos2.getX() != blockPos.getX() || blockPos2.getZ() != blockPos.getZ())
                    && level.getBlockState(blockPos2).getCollisionShape(level, blockPos2, collisionContext).isEmpty()
                    && !level.getBlockState(mutableBlockPos.setWithOffset(blockPos2, Direction.DOWN))
                        .getCollisionShape(level, blockPos2, collisionContext)
                        .isEmpty()) {
                    for (Direction direction : Direction.Plane.HORIZONTAL) {
                        mutableBlockPos.setWithOffset(blockPos2, direction);
                        if (level.getBlockState(mutableBlockPos).isAir() && level.getBlockState(mutableBlockPos.move(Direction.DOWN)).is(Blocks.WATER)) {
                            this.nextOkStartTime = gameTime + 40L;
                            BehaviorUtils.setWalkAndLookTargetMemories(entity, blockPos2, this.speedModifier, 0);
                            return;
                        }
                    }
                }
            }
        }
    }
}

