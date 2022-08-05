package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;

public class TryLaySpawnOnWaterNearLand extends Behavior<Frog> {
    private final Block spawnBlock;
    private final MemoryModuleType<?> memoryModule;

    public TryLaySpawnOnWaterNearLand(Block spawnBlock, MemoryModuleType<?> memoryModule) {
        super(
            ImmutableMap.of(
                MemoryModuleType.ATTACK_TARGET,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.WALK_TARGET,
                MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.IS_PREGNANT,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.spawnBlock = spawnBlock;
        this.memoryModule = memoryModule;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, Frog owner) {
        return !owner.isInWater() && owner.isOnGround();
    }

    protected void start(ServerLevel level, Frog entity, long gameTime) {
        BlockPos blockPos = entity.blockPosition().below();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.relative(direction);
            if (level.getBlockState(blockPos2).getCollisionShape(level, blockPos2).getFaceShape(Direction.UP).isEmpty()
                && level.getFluidState(blockPos2).is(Fluids.WATER)) {
                BlockPos blockPos3 = blockPos2.above();
                if (level.getBlockState(blockPos3).isAir()) {
                    level.setBlock(blockPos3, this.spawnBlock.defaultBlockState(), 3);
                    level.playSound(null, entity, SoundEvents.FROG_LAY_SPAWN, SoundSource.BLOCKS, 1.0F, 1.0F);
                    entity.getBrain().eraseMemory(this.memoryModule);
                    return;
                }
            }
        }
    }
}

