package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.village.Village;
import net.minecraft.world.village.VillageDoor;

public class RestrictOpenDoorGoal extends Goal {
    private PathFinderMobEntity entity;
    private VillageDoor door;

    public RestrictOpenDoorGoal(PathFinderMobEntity var1) {
        this.entity = var1;
    }

    @Override
    public boolean canStart() {
        if (this.entity.world.isSunny()) {
            return false;
        }

        Village var1 = this.entity
            .world
            .villages
            .getNearestVillage(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z), 16);
        if (var1 == null) {
            return false;
        }

        this.door = var1.getNearestDoor(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z));
        return this.door == null
            ? false
            : this.door.squaredDistanceToIndoors(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z)) < 2.25;
    }

    @Override
    public boolean shouldContinue() {
        return this.entity.world.isSunny()
            ? false
            : !this.door.isOutsideVillage && this.door.isIndoors(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.z));
    }

    @Override
    public void start() {
        this.entity.getNavigation().setCanOpenDoors(false);
        this.entity.getNavigation().setCanWalkThroughDoors(false);
    }

    @Override
    public void stop() {
        this.entity.getNavigation().setCanOpenDoors(true);
        this.entity.getNavigation().setCanWalkThroughDoors(true);
        this.door = null;
    }

    @Override
    public void tick() {
        this.door.restrictOpening();
    }
}

