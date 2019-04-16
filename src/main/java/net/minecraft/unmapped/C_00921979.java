package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;

public class C_00921979 extends WanderAroundGoal {
    public C_00921979(PathFinderMobEntity pathFinderMobEntity, double d) {
        super(pathFinderMobEntity, d, 10);
    }

    @Override
    public boolean canStart() {
        ServerWorld serverWorld = (ServerWorld)this.entity.world;
        BlockPos blockPos = new BlockPos(this.entity);
        return serverWorld.m_26091050(blockPos) ? false : super.canStart();
    }

    @Nullable
    @Override
    protected Vec3d getTarget() {
        ServerWorld serverWorld = (ServerWorld)this.entity.world;
        BlockPos blockPos = new BlockPos(this.entity);
        SectionPos sectionPos = SectionPos.of(blockPos);
        SectionPos sectionPos2 = C_79291064.m_02393403(serverWorld, sectionPos, 2);
        if (sectionPos2 != sectionPos) {
            BlockPos blockPos2 = sectionPos2.center();
            return TargetFinder.getTargetAwayFromPosition(this.entity, 10, 7, new Vec3d(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ()));
        } else {
            return null;
        }
    }
}

