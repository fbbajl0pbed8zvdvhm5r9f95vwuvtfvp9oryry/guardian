package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;

public class InsideBrownianWalk extends Behavior<PathfinderMob> {
    private final float speedModifier;

    public InsideBrownianWalk(float speedModifier) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.speedModifier = speedModifier;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        return !level.canSeeSky(owner.blockPosition());
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        BlockPos blockPos = entity.blockPosition();
        List<BlockPos> list = BlockPos.betweenClosedStream(blockPos.offset(-1, -1, -1), blockPos.offset(1, 1, 1))
            .map(BlockPos::immutable)
            .collect(Collectors.toList());
        Collections.shuffle(list);
        Optional<BlockPos> optional = list.stream()
            .filter(blockPosx -> !level.canSeeSky(blockPosx))
            .filter(blockPosx -> level.loadedAndEntityCanStandOn(blockPosx, entity))
            .filter(blockPosx -> level.noCollision(entity))
            .findFirst();
        optional.ifPresent(blockPosx -> entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(blockPosx, this.speedModifier, 0)));
    }
}

