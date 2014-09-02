package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.pathing.MobNavigation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoor;

public class RestrictOpenDoorGoal extends Goal {
    private PathAwareEntity entity;
    private VillageDoor door;

    public RestrictOpenDoorGoal(PathAwareEntity var1) {
        this.entity = var1;
        if (!(var1.getNavigation() instanceof MobNavigation)) {
            throw new IllegalArgumentException("Unsupported mob type for RestrictOpenDoorGoal");
        }
    }

    @Override
    public boolean canStart() {
        if (this.entity.world.isDay()) {
            return false;
        }

        BlockPos var1 = new BlockPos(this.entity);
        Village var2 = this.entity.world.getVillageState().method_11062(var1, 16);
        if (var2 == null) {
            return false;
        }

        this.door = var2.method_11055(var1);
        return this.door == null ? false : this.door.method_11045(var1) < 2.25;
    }

    @Override
    public boolean shouldContinue() {
        return this.entity.world.isDay() ? false : !this.door.method_11051() && this.door.method_11046(new BlockPos(this.entity));
    }

    @Override
    public void start() {
        ((MobNavigation)this.entity.getNavigation()).setCanPathThroughDoors(false);
        ((MobNavigation)this.entity.getNavigation()).setCanEnterOpenDoors(false);
    }

    @Override
    public void stop() {
        ((MobNavigation)this.entity.getNavigation()).setCanPathThroughDoors(true);
        ((MobNavigation)this.entity.getNavigation()).setCanEnterOpenDoors(true);
        this.door = null;
    }

    @Override
    public void tick() {
        this.door.method_2810();
    }
}

