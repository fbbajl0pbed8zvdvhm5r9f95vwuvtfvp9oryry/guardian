package net.minecraft.entity.ai.goal;

import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.VillageDoor;

public class StayIndoorsGoal extends Goal {
    private PathFinderMobEntity entity;
    private VillageDoor door;
    private int x = -1;
    private int y = -1;

    public StayIndoorsGoal(PathFinderMobEntity var1) {
        this.entity = var1;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        int var1 = MathHelper.floor(this.entity.x);
        int var2 = MathHelper.floor(this.entity.y);
        int var3 = MathHelper.floor(this.entity.z);
        if ((!this.entity.world.isSunny() || this.entity.world.isRaining() || !this.entity.world.getBiome(var1, var3).isRainy())
            && !this.entity.world.dimension.noSky) {
            if (this.entity.getRandom().nextInt(50) != 0) {
                return false;
            }

            if (this.x != -1 && this.entity.squaredDistanceTo(this.x, this.entity.y, this.y) < 4.0) {
                return false;
            }

            Village var4 = this.entity.world.villages.getNearestVillage(var1, var2, var3, 14);
            if (var4 == null) {
                return false;
            }

            this.door = var4.getNearestTickingDoor(var1, var2, var3);
            return this.door != null;
        } else {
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
        if (this.entity.squaredDistanceTo(this.door.getIndoorsX(), this.door.y, this.door.getIndoorsZ()) > 256.0) {
            Vec3d var1 = TargetFinder.getTargetAwayFromPosition(
                this.entity,
                14,
                3,
                this.entity.world.getVec3dPool().create(this.door.getIndoorsX() + 0.5, this.door.getIndoorsY(), this.door.getIndoorsZ() + 0.5)
            );
            if (var1 != null) {
                this.entity.getNavigation().moveTo(var1.x, var1.y, var1.z, 1.0);
            }
        } else {
            this.entity.getNavigation().moveTo(this.door.getIndoorsX() + 0.5, this.door.getIndoorsY(), this.door.getIndoorsZ() + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        this.x = this.door.getIndoorsX();
        this.y = this.door.getIndoorsZ();
        this.door = null;
    }
}

