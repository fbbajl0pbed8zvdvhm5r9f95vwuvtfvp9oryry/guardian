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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

public class TryFindLand extends Behavior<PathfinderMob> {
    private static final int COOLDOWN_TICKS = 60;
    private final int range;
    private final float speedModifier;
    private long nextOkStartTime;

    public TryFindLand(int range, float speedModifier) {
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
        this.nextOkStartTime = gameTime + 60L;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        return owner.level.getFluidState(owner.blockPosition()).is(FluidTags.WATER);
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        if (gameTime >= this.nextOkStartTime) {
            BlockPos blockPos = entity.blockPosition();
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            CollisionContext collisionContext = CollisionContext.of(entity);

            for (BlockPos blockPos2 : BlockPos.withinManhattan(blockPos, this.range, this.range, this.range)) {
                if (blockPos2.getX() != blockPos.getX() || blockPos2.getZ() != blockPos.getZ()) {
                    BlockState blockState = level.getBlockState(blockPos2);
                    BlockState blockState2 = level.getBlockState(mutableBlockPos.setWithOffset(blockPos2, Direction.DOWN));
                    if (!blockState.is(Blocks.WATER)
                        && level.getFluidState(blockPos2).isEmpty()
                        && blockState.getCollisionShape(level, blockPos2, collisionContext).isEmpty()
                        && blockState2.isFaceSturdy(level, mutableBlockPos, Direction.UP)) {
                        this.nextOkStartTime = gameTime + 60L;
                        BehaviorUtils.setWalkAndLookTargetMemories(entity, blockPos2.immutable(), this.speedModifier, 1);
                        return;
                    }
                }
            }
        }
    }
}

