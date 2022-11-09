package net.minecraft.world.entity.ai.behavior;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class RingBell {
    private static final float BELL_RING_CHANCE = 0.95F;
    public static final int RING_BELL_FROM_DISTANCE = 3;

    public static BehaviorControl<LivingEntity> create() {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.present(MemoryModuleType.MEETING_POINT)).apply(instance, (Function)((memoryAccessor) -> {
                return (serverLevel, livingEntity, l) -> {
                    if (serverLevel.random.nextFloat() <= 0.95F) {
                        return false;
                    } else {
                        BlockPos blockPos = ((GlobalPos)instance.get(memoryAccessor)).pos();
                        if (blockPos.closerThan(livingEntity.blockPosition(), 3.0)) {
                            BlockState blockState = serverLevel.getBlockState(blockPos);
                            if (blockState.is(Blocks.BELL)) {
                                BellBlock bellBlock = (BellBlock)blockState.getBlock();
                                bellBlock.attemptToRing(livingEntity, serverLevel, blockPos, (Direction)null);
                            }
                        }

                        return true;
                    }
                };
            }));
        });
    }
}

