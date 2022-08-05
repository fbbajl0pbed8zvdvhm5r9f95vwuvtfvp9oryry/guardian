package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public class MoveToSkySeeingSpot extends Behavior<LivingEntity> {
    private final float speedModifier;

    public MoveToSkySeeingSpot(float speedModifier) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.speedModifier = speedModifier;
    }

    @Override
    protected void start(ServerLevel level, LivingEntity entity, long gameTime) {
        Optional<Vec3> optional = Optional.ofNullable(this.getOutdoorPosition(level, entity));
        if (optional.isPresent()) {
            entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, optional.map(pos -> new WalkTarget(pos, this.speedModifier, 0)));
        }
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, LivingEntity owner) {
        return !level.canSeeSky(owner.blockPosition());
    }

    @Nullable
    private Vec3 getOutdoorPosition(ServerLevel level, LivingEntity walker) {
        RandomSource randomSource = walker.getRandom();
        BlockPos blockPos = walker.blockPosition();

        for (int i = 0; i < 10; i++) {
            BlockPos blockPos2 = blockPos.offset(randomSource.nextInt(20) - 10, randomSource.nextInt(6) - 3, randomSource.nextInt(20) - 10);
            if (hasNoBlocksAbove(level, walker, blockPos2)) {
                return Vec3.atBottomCenterOf(blockPos2);
            }
        }

        return null;
    }

    public static boolean hasNoBlocksAbove(ServerLevel level, LivingEntity entity, BlockPos pos) {
        return level.canSeeSky(pos) && level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos).getY() <= entity.getY();
    }
}

