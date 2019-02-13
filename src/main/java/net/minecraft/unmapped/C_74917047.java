package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.village.Village;

public class C_74917047 extends Goal {
    private final PathFinderMobEntity f_09335690;
    private final int f_33741202;
    private final int f_15943699;
    private BlockPos f_22966078 = BlockPos.ORIGIN;

    public C_74917047(PathFinderMobEntity pathFinderMobEntity, int i, int j) {
        this.f_09335690 = pathFinderMobEntity;
        this.f_33741202 = i;
        this.f_15943699 = j;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.f_09335690.hasPassengers()) {
            return false;
        } else if (this.f_09335690.world.isSunny()) {
            return false;
        } else if (this.f_09335690.getRandom().nextInt(this.f_15943699) != 0) {
            return false;
        } else if (this.f_09335690.world.getVillages() == null) {
            return false;
        } else {
            Village village = this.f_09335690.world.getVillages().getNearestVillage(new BlockPos(this.f_09335690), this.f_33741202);
            if (village != null && this.f_09335690.getSquaredDistanceTo(village.getCenter()) > village.getRadius()) {
                this.f_22966078 = village.getCenter();
                return true;
            } else {
                return false;
            }
        }
    }

    @Override
    public boolean shouldContinue() {
        return !this.f_09335690.getNavigation().isDone() && this.f_09335690.getNavigation().getTarget().equals(this.f_22966078);
    }

    @Override
    public void tick() {
        PathNavigation pathNavigation = this.f_09335690.getNavigation();
        if (pathNavigation.isDone()) {
            double d = this.f_09335690.getSquaredDistanceTo(this.f_22966078);
            if (d >= 100.0) {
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

