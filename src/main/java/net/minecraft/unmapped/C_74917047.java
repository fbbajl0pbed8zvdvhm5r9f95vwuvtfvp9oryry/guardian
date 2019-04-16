package net.minecraft.unmapped;

import java.util.EnumSet;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;

public class C_74917047 extends Goal {
    private final PathFinderMobEntity f_09335690;
    private final int f_33741202;
    @Nullable
    private BlockPos f_22966078;

    public C_74917047(PathFinderMobEntity pathFinderMobEntity, int i) {
        this.f_09335690 = pathFinderMobEntity;
        this.f_33741202 = i;
        this.setControls(EnumSet.of(Goal.C_33472295.MOVE));
    }

    @Override
    public boolean canStart() {
        if (this.f_09335690.hasPassengers()) {
            return false;
        }

        if (this.f_09335690.world.isSunny()) {
            return false;
        }

        if (this.f_09335690.getRandom().nextInt(this.f_33741202) != 0) {
            return false;
        }

        ServerWorld serverWorld = (ServerWorld)this.f_09335690.world;
        BlockPos blockPos = new BlockPos(this.f_09335690);
        if (!serverWorld.m_50707307(blockPos, 6)) {
            return false;
        }

        Vec3d vec3d = TargetFinder.m_98601697(this.f_09335690, 15, 7, blockPosx -> -serverWorld.m_33207607(SectionPos.of(blockPosx)));
        this.f_22966078 = vec3d == null ? null : new BlockPos(vec3d);
        return this.f_22966078 != null;
    }

    @Override
    public boolean shouldContinue() {
        return this.f_22966078 != null && !this.f_09335690.getNavigation().isDone() && this.f_09335690.getNavigation().getTarget().equals(this.f_22966078);
    }

    @Override
    public void tick() {
        if (this.f_22966078 != null) {
            PathNavigation pathNavigation = this.f_09335690.getNavigation();
            if (pathNavigation.isDone() && !this.f_22966078.m_69706092(this.f_09335690.m_91583273(), 10.0)) {
                Vec3d vec3d = new Vec3d(this.f_22966078);
                Vec3d vec3d2 = new Vec3d(this.f_09335690.x, this.f_09335690.y, this.f_09335690.z);
                Vec3d vec3d3 = vec3d2.subtract(vec3d);
                vec3d = vec3d3.scale(0.4).add(vec3d);
                Vec3d vec3d4 = vec3d.subtract(vec3d2).normalize().scale(10.0).add(vec3d2);
                BlockPos blockPos = new BlockPos((int)vec3d4.x, (int)vec3d4.y, (int)vec3d4.z);
                blockPos = this.f_09335690.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, blockPos);
                if (!pathNavigation.moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0)) {
                    this.m_99183803();
                }
            }
        }
    }

    private void m_99183803() {
        Random random = this.f_09335690.getRandom();
        BlockPos blockPos = this.f_09335690
            .world
            .getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(this.f_09335690).add(-8 + random.nextInt(16), 0, -8 + random.nextInt(16)));
        this.f_09335690.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0);
    }
}

