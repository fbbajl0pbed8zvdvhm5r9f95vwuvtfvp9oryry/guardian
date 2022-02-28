package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class TryFindWater extends Behavior<PathfinderMob> {
    private final int range;
    private final float speedModifier;
    private long nextOkStartTime;

    public TryFindWater(int range, float speedModifier) {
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
        this.nextOkStartTime = gameTime + 20L + 2L;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        return !owner.level.getFluidState(owner.blockPosition()).is(FluidTags.WATER);
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        if (gameTime >= this.nextOkStartTime) {
            BlockPos blockPos = null;
            BlockPos blockPos2 = null;
            BlockPos blockPos3 = entity.blockPosition();

            for (BlockPos blockPos4 : BlockPos.withinManhattan(blockPos3, this.range, this.range, this.range)) {
                if (blockPos4.getX() != blockPos3.getX() || blockPos4.getZ() != blockPos3.getZ()) {
                    BlockState blockState = entity.level.getBlockState(blockPos4.above());
                    BlockState blockState2 = entity.level.getBlockState(blockPos4);
                    if (blockState2.is(Blocks.WATER)) {
                        if (blockState.isAir()) {
                            blockPos = blockPos4.immutable();
                            break;
                        }

                        if (blockPos2 == null && !blockPos4.closerToCenterThan(entity.position(), 1.5)) {
                            blockPos2 = blockPos4.immutable();
                        }
                    }
                }
            }

            if (blockPos == null) {
                blockPos = blockPos2;
            }

            if (blockPos != null) {
                this.nextOkStartTime = gameTime + 40L;
                BehaviorUtils.setWalkAndLookTargetMemories(entity, blockPos, this.speedModifier, 0);
            }
        }
    }
}

