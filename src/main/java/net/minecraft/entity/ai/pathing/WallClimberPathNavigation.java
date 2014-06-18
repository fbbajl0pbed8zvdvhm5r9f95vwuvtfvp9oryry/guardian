package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class WallClimberPathNavigation extends GroundPathNavigation {
    private BlockPos target;

    public WallClimberPathNavigation(MobEntity var1, World var2) {
        super(var1, var2);
    }

    @Override
    public Path findPath(BlockPos var1) {
        this.target = var1;
        return super.findPath(var1);
    }

    @Override
    public Path findPath(Entity var1) {
        this.target = new BlockPos(var1);
        return super.findPath(var1);
    }

    @Override
    public boolean moveTo(Entity var1, double var2) {
        Path var4 = this.findPath(var1);
        if (var4 != null) {
            return this.moveAlong(var4, var2);
        }

        this.target = new BlockPos(var1);
        this.speed = var2;
        return true;
    }

    @Override
    public void tick() {
        if (!this.isDone()) {
            super.tick();
        } else {
            if (this.target != null) {
                double var1 = this.mob.width * this.mob.width;
                if (!(this.mob.getSquaredDistanceToCenter(this.target) < var1)
                    && (
                        !(this.mob.y > this.target.getY())
                            || !(this.mob.getSquaredDistanceToCenter(new BlockPos(this.target.getX(), MathHelper.floor(this.mob.y), this.target.getZ())) < var1)
                    )) {
                    this.mob.getMovementControl().update(this.target.getX(), this.target.getY(), this.target.getZ(), this.speed);
                } else {
                    this.target = null;
                }
            }
        }
    }
}

