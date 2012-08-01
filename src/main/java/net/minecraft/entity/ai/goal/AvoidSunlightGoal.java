package net.minecraft.entity.ai.goal;

import net.minecraft.entity.mob.PathFinderMobEntity;

public class AvoidSunlightGoal extends Goal {
    private PathFinderMobEntity entity;

    public AvoidSunlightGoal(PathFinderMobEntity var1) {
        this.entity = var1;
    }

    @Override
    public boolean canStart() {
        return this.entity.world.isSunny();
    }

    @Override
    public void start() {
        this.entity.getPathNavigation().setAvoidSunlight(true);
    }

    @Override
    public void stop() {
        this.entity.getPathNavigation().setAvoidSunlight(false);
    }
}

