package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class VillageBoundRandomStroll extends Behavior<PathfinderMob> {
    private static final int MAX_XZ_DIST = 10;
    private static final int MAX_Y_DIST = 7;
    private final float speedModifier;
    private final int maxXyDist;
    private final int maxYDist;

    public VillageBoundRandomStroll(float speedModifier) {
        this(speedModifier, 10, 7);
    }

    public VillageBoundRandomStroll(float speedModifier, int maxXyDist, int maxYDist) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT));
        this.speedModifier = speedModifier;
        this.maxXyDist = maxXyDist;
        this.maxYDist = maxYDist;
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        BlockPos blockPos = entity.blockPosition();
        if (level.isVillage(blockPos)) {
            this.setRandomPos(entity);
        } else {
            SectionPos sectionPos = SectionPos.of(blockPos);
            SectionPos sectionPos2 = BehaviorUtils.findSectionClosestToVillage(level, sectionPos, 2);
            if (sectionPos2 != sectionPos) {
                this.setTargetedPos(entity, sectionPos2);
            } else {
                this.setRandomPos(entity);
            }
        }
    }

    private void setTargetedPos(PathfinderMob pathfinder, SectionPos sectionPos) {
        Optional<Vec3> optional = Optional.ofNullable(
            DefaultRandomPos.getPosTowards(pathfinder, this.maxXyDist, this.maxYDist, Vec3.atBottomCenterOf(sectionPos.center()), (float) (Math.PI / 2))
        );
        pathfinder.getBrain().setMemory(MemoryModuleType.WALK_TARGET, optional.map(pos -> new WalkTarget(pos, this.speedModifier, 0)));
    }

    private void setRandomPos(PathfinderMob pathfinder) {
        Optional<Vec3> optional = Optional.ofNullable(LandRandomPos.getPos(pathfinder, this.maxXyDist, this.maxYDist));
        pathfinder.getBrain().setMemory(MemoryModuleType.WALK_TARGET, optional.map(pos -> new WalkTarget(pos, this.speedModifier, 0)));
    }
}

