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
        int var1 = MathHelper.floor(this.entity.x);
        int var2 = MathHelper.floor(this.entity.y);
        int var3 = MathHelper.floor(this.entity.z);
        if ((!this.entity.world.isDay() || this.entity.world.isRaining() || !this.entity.world.getBiome(var1, var3).method_3830())
            && !this.entity.world.dimension.hasNoSkylight) {
            if (this.entity.getRandom().nextInt(50) != 0) {
                return false;
            }

            if (this.x != -1 && this.entity.squaredDistanceTo(this.x, this.entity.y, this.y) < 4.0) {
                return false;
            }

            Village var4 = this.entity.world.villageState.method_2841(var1, var2, var3, 14);
            if (var4 == null) {
                return false;
            }

            this.door = var4.method_2823(var1, var2, var3);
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
                this.entity.world.method_22399().method_22408(this.door.method_2803() + 0.5, this.door.method_2805(), this.door.method_2807() + 0.5)
            );
            if (var1 != null) {
                this.entity.getNavigation().startMovingTo(var1.x, var1.y, var1.z, 1.0);
            }
        } else {
            this.entity.getNavigation().startMovingTo(this.door.method_2803() + 0.5, this.door.method_2805(), this.door.method_2807() + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        this.x = this.door.method_2803();
        this.y = this.door.method_2807();
        this.door = null;
    }
}

