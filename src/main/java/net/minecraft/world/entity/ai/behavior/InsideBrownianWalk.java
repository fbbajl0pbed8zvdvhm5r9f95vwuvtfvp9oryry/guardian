package net.minecraft.world.entity.ai.behavior;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class InsideBrownianWalk {
    public static BehaviorControl<PathfinderMob> create(float f) {
        return BehaviorBuilder.create((instance) -> {
            return instance.group(instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance, (Function)((memoryAccessor) -> {
                return (serverLevel, pathfinderMob, l) -> {
                    if (serverLevel.canSeeSky(pathfinderMob.blockPosition())) {
                        return false;
                    } else {
                        BlockPos blockPos = pathfinderMob.blockPosition();
                        List<BlockPos> list = (List)BlockPos.betweenClosedStream(blockPos.offset(-1, -1, -1), blockPos.offset(1, 1, 1)).map(BlockPos::immutable).collect(Collectors.toList());
                        Collections.shuffle(list);
                        list.stream().filter((blockPosx) -> {
                            return !serverLevel.canSeeSky(blockPosx);
                        }).filter((blockPosx) -> {
                            return serverLevel.loadedAndEntityCanStandOn(blockPosx, pathfinderMob);
                        }).filter((blockPosx) -> {
                            return serverLevel.noCollision(pathfinderMob);
                        }).findFirst().ifPresent((blockPosx) -> {
                            memoryAccessor.set(new WalkTarget(blockPosx, f, 0));
                        });
                        return true;
                    }
                };
            }));
        });
    }
}

