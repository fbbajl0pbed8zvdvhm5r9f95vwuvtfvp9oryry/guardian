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

public class C_2593738 extends Goal {
    private final PathFinderMobEntity f_7992167;
    private final int f_4584833;
    @Nullable
    private BlockPos f_9397179;

    public C_2593738(PathFinderMobEntity pathFinderMobEntity, int i) {
        this.f_7992167 = pathFinderMobEntity;
        this.f_4584833 = i;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        if (this.f_7992167.hasPassengers()) {
            return false;
        }

        if (this.f_7992167.world.isSunny()) {
            return false;
        }

        if (this.f_7992167.getRandom().nextInt(this.f_4584833) != 0) {
            return false;
        }

        ServerWorld serverWorld = (ServerWorld)this.f_7992167.world;
        BlockPos blockPos = new BlockPos(this.f_7992167);
        if (!serverWorld.m_5492750(blockPos, 4)) {
            return false;
        }

        Vec3d vec3d = TargetFinder.m_6111688(this.f_7992167, 15, 7, blockPosx -> -serverWorld.m_9585678(SectionPos.of(blockPosx)));
        this.f_9397179 = vec3d == null ? null : new BlockPos(vec3d);
        return this.f_9397179 != null;
    }

    @Override
    public boolean shouldContinue() {
        return this.f_9397179 != null && !this.f_7992167.getNavigation().isDone() && this.f_7992167.getNavigation().getTarget().equals(this.f_9397179);
    }

    @Override
    public void tick() {
        if (this.f_9397179 != null) {
            PathNavigation pathNavigation = this.f_7992167.getNavigation();
            if (pathNavigation.isDone() && this.f_7992167.getSquaredDistanceTo(this.f_9397179) >= 100.0) {
                Vec3d vec3d = new Vec3d(this.f_9397179);
                Vec3d vec3d2 = new Vec3d(this.f_7992167.x, this.f_7992167.y, this.f_7992167.z);
                Vec3d vec3d3 = vec3d2.subtract(vec3d);
                vec3d = vec3d3.scale(0.4).add(vec3d);
                Vec3d vec3d4 = vec3d.subtract(vec3d2).normalize().scale(10.0).add(vec3d2);
                BlockPos blockPos = new BlockPos((int)vec3d4.x, (int)vec3d4.y, (int)vec3d4.z);
                blockPos = this.f_7992167.world.getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, blockPos);
                if (!pathNavigation.moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0)) {
                    this.m_2335767();
                }
            }
        }
    }

    private void m_2335767() {
        Random random = this.f_7992167.getRandom();
        BlockPos blockPos = this.f_7992167
            .world
            .getHeight(HeightMap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(this.f_7992167).add(-8 + random.nextInt(16), 0, -8 + random.nextInt(16)));
        this.f_7992167.getNavigation().moveTo(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0);
    }
}

