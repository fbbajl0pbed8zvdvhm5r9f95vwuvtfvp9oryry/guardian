package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SpiderNavigation extends MobNavigation {
    private BlockPos targetPos;

    public SpiderNavigation(MobEntity var1, World var2) {
        super(var1, var2);
    }

    @Override
    public Path findPathTo(BlockPos var1) {
        this.targetPos = var1;
        return super.findPathTo(var1);
    }

    @Override
    public Path findPathTo(Entity var1) {
        this.targetPos = new BlockPos(var1);
        return super.findPathTo(var1);
    }

    @Override
    public boolean startMovingTo(Entity var1, double var2) {
        Path var4 = this.findPathTo(var1);
        if (var4 != null) {
            return this.startMovingAlong(var4, var2);
        }

        this.targetPos = new BlockPos(var1);
        this.speed = var2;
        return true;
    }

    @Override
    public void tick() {
        if (!this.isIdle()) {
            super.tick();
        } else {
            if (this.targetPos != null) {
                double var1 = this.mob.width * this.mob.width;
                if (!(this.mob.squaredDistanceToCenter(this.targetPos) < var1)
                    && (
                        !(this.mob.y > this.targetPos.getY())
                            || !(
                                this.mob.squaredDistanceToCenter(new BlockPos(this.targetPos.getX(), MathHelper.floor(this.mob.y), this.targetPos.getZ()))
                                    < var1
                            )
                    )) {
                    this.mob.getMotionHelper().moveTo(this.targetPos.getX(), this.targetPos.getY(), this.targetPos.getZ(), this.speed);
                } else {
                    this.targetPos = null;
                }
            }
        }
    }
}

