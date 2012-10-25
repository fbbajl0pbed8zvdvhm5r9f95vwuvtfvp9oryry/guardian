package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoor;

public class StayIndoorsGoal extends Goal {
    private PathAwareEntity entity;
    private VillageDoor door;
    private int x = -1;
    private int y = -1;

    public StayIndoorsGoal(PathAwareEntity var1) {
        this.entity = var1;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if ((!this.entity.world.isDay() || this.entity.world.isRaining()) && !this.entity.world.dimension.hasNoSkylight) {
            if (this.entity.method_2618().nextInt(50) != 0) {
                return false;
            }

            if (this.x != -1 && this.entity.squaredDistanceTo(this.x, this.entity.y, this.y) < 4.0) {
                return false;
            }

            Village var1 = this.entity
                .world
                .villageState
                .method_2841(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z), 14);
            if (var1 == null) {
                return false;
            }

            this.door = var1.method_2823(MathHelper.floor(this.entity.x), MathHelper.floor(this.entity.y), MathHelper.floor(this.entity.z));
            return this.door != null;
        } else {
            return false;
        }
    }

    @Override
    public boolean shouldContinue() {
        return !this.entity.getNavigation().isIdle();
    }

    @Override
    public void start() {
        this.x = -1;
        if (this.entity.squaredDistanceTo(this.door.method_2803(), this.door.field_3662, this.door.method_2807()) > 256.0) {
            Vec3d var1 = RandomVectorGenerator.method_2800(
                this.entity,
                14,
                3,
                this.entity.world.getVectorPool().getOrCreate(this.door.method_2803() + 0.5, this.door.method_2805(), this.door.method_2807() + 0.5)
            );
            if (var1 != null) {
                this.entity.getNavigation().method_2773(var1.x, var1.y, var1.z, 0.3F);
            }
        } else {
            this.entity.getNavigation().method_2773(this.door.method_2803() + 0.5, this.door.method_2805(), this.door.method_2807() + 0.5, 0.3F);
        }
    }

    @Override
    public void stop() {
        this.x = this.door.method_2803();
        this.y = this.door.method_2807();
        this.door = null;
    }
}

