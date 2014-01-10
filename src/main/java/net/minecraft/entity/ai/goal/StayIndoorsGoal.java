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
    private int x = -1;
    private int y = -1;

    public StayIndoorsGoal(PathFinderMobEntity var1) {
        this.entity = var1;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        BlockPos var1 = new BlockPos(this.entity);
        if ((!this.entity.world.isSunny() || this.entity.world.isRaining() || !this.entity.world.getBiome(var1).isRainy())
            && !this.entity.world.dimension.hasNoSky()) {
            if (this.entity.getRandom().nextInt(50) != 0) {
                return false;
            }

            if (this.x != -1 && this.entity.squaredDistanceTo(this.x, this.entity.y, this.y) < 4.0) {
                return false;
            }

            Village var2 = this.entity.world.getVillages().getNearestVillage(var1, 14);
            if (var2 == null) {
                return false;
            }

            this.door = var2.getNearestTickingDoor(var1);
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
        int var1 = this.door.getIndoorsX();
        int var2 = this.door.getIndoorsY();
        int var3 = this.door.getIndoorsZ();
        if (this.entity.squaredDistanceTo(var1, this.door.pos.getY(), var3) > 256.0) {
            Vec3d var4 = TargetFinder.getTargetAwayFromPosition(this.entity, 14, 3, new Vec3d(var1 + 0.5, var2, var3 + 0.5));
            if (var4 != null) {
                this.entity.getNavigation().moveTo(var4.x, var4.y, var4.z, 1.0);
            }
        } else {
            this.entity.getNavigation().moveTo(var1 + 0.5, var2, var3 + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        this.x = this.door.getIndoorsX();
        this.y = this.door.getIndoorsZ();
        this.door = null;
    }
}

