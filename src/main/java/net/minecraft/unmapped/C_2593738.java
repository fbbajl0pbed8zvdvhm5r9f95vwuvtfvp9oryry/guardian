package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.village.Village;

public class C_2593738 extends Goal {
    private final PathFinderMobEntity f_7992167;
    private final int f_4584833;
    private final int f_1969368;
    private BlockPos f_9397179 = BlockPos.ORIGIN;

    public C_2593738(PathFinderMobEntity pathFinderMobEntity, int i, int j) {
        this.f_7992167 = pathFinderMobEntity;
        this.f_4584833 = i;
        this.f_1969368 = j;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.f_7992167.hasPassengers()) {
            return false;
        } else if (this.f_7992167.world.isSunny()) {
            return false;
        } else if (this.f_7992167.getRandom().nextInt(this.f_1969368) != 0) {
            return false;
        } else if (this.f_7992167.world.getVillages() == null) {
            return false;
        } else {
            Village village = this.f_7992167.world.getVillages().getNearestVillage(new BlockPos(this.f_7992167), this.f_4584833);
            if (village != null && this.f_7992167.getSquaredDistanceTo(village.getCenter()) > village.getRadius()) {
                this.f_9397179 = village.getCenter();
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public boolean shouldContinue() {
        return !this.f_7992167.getNavigation().isDone() && this.f_7992167.getNavigation().getTarget().equals(this.f_9397179);
    }

    @Override
    public void tick() {
        PathNavigation pathNavigation = this.f_7992167.getNavigation();
        if (pathNavigation.isDone()) {
            double d = this.f_7992167.getSquaredDistanceTo(this.f_9397179);
            if (d >= 100.0) {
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

