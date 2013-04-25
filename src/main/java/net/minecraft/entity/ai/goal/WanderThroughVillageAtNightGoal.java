package net.minecraft.entity.ai.goal;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.VillageDoor;

public class WanderThroughVillageAtNightGoal extends Goal {
    private PathFinderMobEntity entity;
    private double speed;
    private Path path;
    private VillageDoor villageDoor;
    private boolean friendly;
    private List doors = new ArrayList();

    public WanderThroughVillageAtNightGoal(PathFinderMobEntity var1, double var2, boolean var4) {
        this.entity = var1;
        this.speed = var2;
        this.friendly = var4;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        this.clampDoorsListSize();
        if (this.friendly && this.entity.world.isSunny()) {
            return false;
        }

        Village var1 = this.entity
            .world
            .villages
            .getNearestVillage(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z), 0);
        if (var1 == null) {
            return false;
        }

        this.villageDoor = this.findDoor(var1);
        if (this.villageDoor == null) {
            return false;
        }

        boolean var2 = this.entity.getNavigation().canOpenDoors();
        this.entity.getNavigation().setCanOpenDoors(false);
        this.path = this.entity.getNavigation().findPath(this.villageDoor.x, this.villageDoor.y, this.villageDoor.z);
        this.entity.getNavigation().setCanOpenDoors(var2);
        if (this.path != null) {
            return true;
        }

        Vec3d var3 = TargetFinder.getTargetAwayFromPosition(
            this.entity, 10, 7, this.entity.world.getVec3dPool().create(this.villageDoor.x, this.villageDoor.y, this.villageDoor.z)
        );
        if (var3 == null) {
            return false;
        }

        this.entity.getNavigation().setCanOpenDoors(false);
        this.path = this.entity.getNavigation().findPath(var3.x, var3.y, var3.z);
        this.entity.getNavigation().setCanOpenDoors(var2);
        return this.path != null;
    }

    @Override
    public boolean shouldContinue() {
        if (this.entity.getNavigation().isDone()) {
            return false;
        }

        float var1 = this.entity.width + 4.0F;
        return this.entity.squaredDistanceTo(this.villageDoor.x, this.villageDoor.y, this.villageDoor.z) > var1 * var1;
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveAlong(this.path, this.speed);
    }

    @Override
    public void stop() {
        if (this.entity.getNavigation().isDone() || this.entity.squaredDistanceTo(this.villageDoor.x, this.villageDoor.y, this.villageDoor.z) < 16.0) {
            this.doors.add(this.villageDoor);
        }
    }

    private VillageDoor findDoor(Village var1) {
        VillageDoor var2 = null;
        int var3 = Integer.MAX_VALUE;

        for (VillageDoor var6 : var1.getDoors()) {
            int var7 = var6.squaredDistanceTo(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z));
            if (var7 < var3 && !this.isDoorInRange(var6)) {
                var2 = var6;
                var3 = var7;
            }
        }

        return var2;
    }

    private boolean isDoorInRange(VillageDoor var1) {
        for (VillageDoor var3 : this.doors) {
            if (var1.x == var3.x && var1.y == var3.y && var1.z == var3.z) {
                return true;
            }
        }

        return false;
    }

    private void clampDoorsListSize() {
        if (this.doors.size() > 15) {
            this.doors.remove(0);
        }
    }
}

