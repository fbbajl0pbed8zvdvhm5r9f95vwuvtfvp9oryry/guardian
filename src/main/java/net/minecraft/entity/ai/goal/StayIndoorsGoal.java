package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.VillageDoor;

public class StayIndoorsGoal extends Goal {
    private PathFinderMobEntity entity;
    private VillageDoor door;
    private boolean f_31049453;
    private int x = -1;
    private int y = -1;

    public StayIndoorsGoal(PathFinderMobEntity pathFinderMobEntity) {
        this.entity = pathFinderMobEntity;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        BlockPos blockPos = new BlockPos(this.entity);
        if ((!this.entity.world.isSunny() || this.entity.world.isRaining() && !this.entity.world.getBiome(blockPos).isRainy())
            && !this.entity.world.dimension.hasNoSky()) {
            if (!this.f_31049453 && this.entity.getRandom().nextInt(50) != 0) {
                this.f_31049453 = false;
                return false;
            } else if (this.x != -1 && this.entity.squaredDistanceTo(this.x, this.entity.y, this.y) < 4.0) {
                this.f_31049453 = false;
                return false;
            } else {
                Village village = this.entity.world.getVillages().getNearestVillage(blockPos, 14);
                if (village == null) {
                    this.f_31049453 = false;
                    return false;
                } else {
                    this.door = village.getNearestTickingDoor(blockPos);
                    this.f_31049453 = this.door != null;
                    return this.f_31049453;
                }
            }
        } else {
            this.f_31049453 = false;
            return false;
        }
    }

    @Override
    public boolean shouldContinue() {
        return !this.entity.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.x = -1;
        BlockPos blockPos = this.door.getIndoorsPos();
        int i = blockPos.getX();
        int j = blockPos.getY();
        int k = blockPos.getZ();
        if (this.entity.getSquaredDistanceTo(blockPos) > 256.0) {
            Vec3d vec3d = TargetFinder.getTargetAwayFromPosition(this.entity, 14, 3, new Vec3d(i + 0.5, j, k + 0.5));
            if (vec3d != null) {
                this.entity.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, 1.0);
            }
        } else {
            this.entity.getNavigation().moveTo(i + 0.5, j, k + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        this.x = this.door.getIndoorsPos().getX();
        this.y = this.door.getIndoorsPos().getZ();
        this.door = null;
    }
}

