package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoor;

public class RestrictOpenDoorGoal extends Goal {
    private PathAwareEntity entity;
    private VillageDoor door;

    public RestrictOpenDoorGoal(PathAwareEntity var1) {
        this.entity = var1;
    }

    @Override
    public boolean canStart() {
        if (this.entity.world.isDay()) {
            return false;
        }

        Village var1 = this.entity
            .world
            .villageState
            .method_2841(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z), 16);
        if (var1 == null) {
            return false;
        }

        this.door = var1.method_2819(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z));
        return this.door == null
            ? false
            : this.door.method_2808(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z)) < 2.25;
    }

    @Override
    public boolean shouldContinue() {
        return this.entity.world.isDay()
            ? false
            : !this.door.field_3667 && this.door.method_2804(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.z));
    }

    @Override
    public void start() {
        this.entity.getNavigation().method_2782(false);
        this.entity.getNavigation().method_2784(false);
    }

    @Override
    public void stop() {
        this.entity.getNavigation().method_2782(true);
        this.entity.getNavigation().method_2784(true);
        this.door = null;
    }

    @Override
    public void tick() {
        this.door.method_2810();
    }
}

