package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.RandomVectorGenerator;
import net.minecraft.util.math.BlockPos;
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
        BlockPos var1 = new BlockPos(this.entity);
        if ((!this.entity.world.isDay() || this.entity.world.isRaining() && !this.entity.world.getBiome(var1).method_3830())
            && !this.entity.world.dimension.hasNoSkylight()) {
            if (this.entity.getRandom().nextInt(50) != 0) {
                return false;
            }

            if (this.x != -1 && this.entity.squaredDistanceTo(this.x, this.entity.y, this.y) < 4.0) {
                return false;
            }

            Village var2 = this.entity.world.getVillageState().method_11062(var1, 14);
            if (var2 == null) {
                return false;
            }

            this.door = var2.method_11056(var1);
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
        BlockPos var1 = this.door.getPos2();
        int var2 = var1.getX();
        int var3 = var1.getY();
        int var4 = var1.getZ();
        if (this.entity.squaredDistanceTo(var1) > 256.0) {
            Vec3d var5 = RandomVectorGenerator.method_2800(this.entity, 14, 3, new Vec3d(var2 + 0.5, var3, var4 + 0.5));
            if (var5 != null) {
                this.entity.getNavigation().startMovingTo(var5.x, var5.y, var5.z, 1.0);
            }
        } else {
            this.entity.getNavigation().startMovingTo(var2 + 0.5, var3, var4 + 0.5, 1.0);
        }
    }

    @Override
    public void stop() {
        this.x = this.door.getPos2().getX();
        this.y = this.door.getPos2().getZ();
        this.door = null;
    }
}

