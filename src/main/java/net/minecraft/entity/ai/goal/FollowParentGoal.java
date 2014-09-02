package net.minecraft.entity.ai.goal;

import java.util.List;
import net.minecraft.entity.passive.AnimalEntity;

public class FollowParentGoal extends Goal {
    AnimalEntity animal;
    AnimalEntity parent;
    double speed;
    private int delay;

    public FollowParentGoal(AnimalEntity var1, double var2) {
        this.animal = var1;
        this.speed = var2;
    }

    @Override
    public boolean canStart() {
        if (this.animal.age() >= 0) {
            return false;
        }

        List var1 = this.animal.world.getEntitiesInBox(this.animal.getClass(), this.animal.getBoundingBox().expand(8.0, 4.0, 8.0));
        AnimalEntity var2 = null;
        double var3 = Double.MAX_VALUE;

        for (AnimalEntity var6 : var1) {
            if (var6.age() >= 0) {
                double var7 = this.animal.squaredDistanceTo(var6);
                if (!(var7 > var3)) {
                    var3 = var7;
                    var2 = var6;
                }
            }
        }

        if (var2 == null) {
            return false;
        }

        if (var3 < 9.0) {
            return false;
        }

        this.parent = var2;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        if (this.animal.age() >= 0) {
            return false;
        }

        if (!this.parent.isAlive()) {
            return false;
        }

        double var1 = this.animal.squaredDistanceTo(this.parent);
        return !(var1 < 9.0) && !(var1 > 256.0);
    }

    @Override
    public void start() {
        this.delay = 0;
    }

    @Override
    public void stop() {
        this.parent = null;
    }

    @Override
    public void tick() {
        if (--this.delay <= 0) {
            this.delay = 10;
            this.animal.getNavigation().startMovingTo(this.parent, this.speed);
        }
    }
}

