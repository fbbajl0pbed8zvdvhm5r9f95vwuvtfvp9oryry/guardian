package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Iterator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.Tag;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class TryFindWater extends Behavior<PathfinderMob> {
    private final int range;
    private final float speedModifier;
    private long nextOkStartTime;

    public TryFindWater(int i, float f) {
        super(ImmutableMap.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT, MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED));
        this.range = i;
        this.speedModifier = f;
    }

    protected void stop(ServerLevel serverLevel, PathfinderMob pathfinderMob, long l) {
        this.nextOkStartTime = l + 20L + 2L;
    }

    protected boolean checkExtraStartConditions(ServerLevel serverLevel, PathfinderMob pathfinderMob) {
        return !pathfinderMob.level.getFluidState(pathfinderMob.blockPosition()).is((Tag)FluidTags.WATER);
    }

    protected void start(ServerLevel serverLevel, PathfinderMob pathfinderMob, long l) {
        if (l >= this.nextOkStartTime) {
            BlockPos blockPos = null;
            BlockPos blockPos2 = null;
            BlockPos blockPos3 = pathfinderMob.blockPosition();
            Iterable<BlockPos> iterable = BlockPos.withinManhattan(blockPos3, this.range, this.range, this.range);
            Iterator var9 = iterable.iterator();

            while(var9.hasNext()) {
                BlockPos blockPos4 = (BlockPos)var9.next();
                if (blockPos4.getX() != blockPos3.getX() || blockPos4.getZ() != blockPos3.getZ()) {
                    BlockState blockState = pathfinderMob.level.getBlockState(blockPos4.above());
                    BlockState blockState2 = pathfinderMob.level.getBlockState(blockPos4);
                    if (blockState2.is(Blocks.WATER)) {
                        if (blockState.isAir()) {
                            blockPos = blockPos4.immutable();
                            break;
                        }

                        if (blockPos2 == null && !blockPos4.closerToCenterThan(pathfinderMob.position(), 1.5)) {
                            blockPos2 = blockPos4.immutable();
                        }
                    }
                }
            }

            if (blockPos == null) {
                blockPos = blockPos2;
            }

            if (blockPos != null) {
                this.nextOkStartTime = l + 40L;
                BehaviorUtils.setWalkAndLookTargetMemories(pathfinderMob, (BlockPos)blockPos, this.speedModifier, 0);
            }

        }
    }
}

