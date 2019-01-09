package net.minecraft.entity.ai.goal;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.living.mob.PathFinderMobEntity;

public class AvoidSunlightGoal extends Goal {
    private final PathFinderMobEntity entity;

    public AvoidSunlightGoal(PathFinderMobEntity pathFinderMobEntity) {
        this.entity = pathFinderMobEntity;
    }

    @Override
    public boolean canStart() {
        return this.entity.world.isSunny()
            && this.entity.getEquipment(EquipmentSlot.HEAD).isEmpty()
            && this.entity.getNavigation() instanceof GroundPathNavigation;
    }

    @Override
    public void start() {
        ((GroundPathNavigation)this.entity.getNavigation()).setAvoidSunLight(true);
    }

    @Override
    public void stop() {
        ((GroundPathNavigation)this.entity.getNavigation()).setAvoidSunLight(false);
    }
}

