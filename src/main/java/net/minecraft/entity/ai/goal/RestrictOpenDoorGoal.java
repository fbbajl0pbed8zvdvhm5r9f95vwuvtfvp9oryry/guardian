package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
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

        BlockPos var1 = new BlockPos(this.entity);
        Village var2 = this.entity.world.getVillages().getNearestVillage(var1, 16);
        if (var2 == null) {
            return false;
        }

        this.door = var2.getNearestDoor(var1);
        return this.door == null ? false : this.door.squaredDistanceToIndoors(var1) < 2.25;
    }

    @Override
    public boolean shouldContinue() {
        return this.entity.world.isSunny() ? false : !this.door.isOutsideVillage() && this.door.isIndoors(new BlockPos(this.entity));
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

