package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;

public class AvoidSunlightGoal extends Goal {
    private PathAwareEntity entity;

    public AvoidSunlightGoal(PathAwareEntity var1) {
        this.entity = var1;
    }

    @Override
    public boolean canStart() {
        return this.entity.world.isDay();
    }

    @Override
    public void start() {
        this.entity.getNavigation().method_2786(true);
    }

    @Override
    public void stop() {
        this.entity.getNavigation().method_2786(false);
    }
}

