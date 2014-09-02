package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class MoveToTargetPosGoal extends Goal {
    private final PathAwareEntity mob;
    private final double speed;
    protected int cooldown;
    private int tryingTime;
    private int safeWaitingTime;
    protected BlockPos targetPos = BlockPos.ORIGIN;
    private boolean reached;
    private int range;

    public MoveToTargetPosGoal(PathAwareEntity var1, double var2, int var4) {
        this.mob = var1;
        this.speed = var2;
        this.range = var4;
        this.setCategoryBits(5);
    }

    @Override
    public boolean canStart() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        } else {
            this.cooldown = 200 + this.mob.getRandom().nextInt(200);
            return this.findTargetPos();
        }
    }

    @Override
    public boolean shouldContinue() {
        return this.tryingTime >= -this.safeWaitingTime && this.tryingTime <= 1200 && this.isTargetPos(this.mob.world, this.targetPos);
    }

    @Override
    public void start() {
        this.mob.getNavigation().startMovingTo(this.targetPos.getX() + 0.5, this.targetPos.getY() + 1, this.targetPos.getZ() + 0.5, this.speed);
        this.tryingTime = 0;
        this.safeWaitingTime = this.mob.getRandom().nextInt(this.mob.getRandom().nextInt(1200) + 1200) + 1200;
    }

    @Override
    public void stop() {
    }

    @Override
    public void tick() {
        if (this.mob.squaredDistanceToCenter(this.targetPos.up()) > 1.0) {
            this.reached = false;
            this.tryingTime++;
            if (this.tryingTime % 40 == 0) {
                this.mob.getNavigation().startMovingTo(this.targetPos.getX() + 0.5, this.targetPos.getY() + 1, this.targetPos.getZ() + 0.5, this.speed);
            }
        } else {
            this.reached = true;
            this.tryingTime--;
        }
    }

    protected boolean hasReached() {
        return this.reached;
    }

    private boolean findTargetPos() {
        int var1 = this.range;
        boolean var2 = true;
        BlockPos var3 = new BlockPos(this.mob);

        for (byte var4 = 0; var4 <= 1; var4 = (byte)(var4 > 0 ? -var4 : 1 - var4)) {
            for (int var5 = 0; var5 < var1; var5++) {
                for (byte var6 = 0; var6 <= var5; var6 = (byte)(var6 > 0 ? -var6 : 1 - var6)) {
                    for (byte var7 = (byte)(var6 < var5 && var6 > -var5 ? var5 : 0); var7 <= var5; var7 = (byte)(var7 > 0 ? -var7 : 1 - var7)) {
                        BlockPos var8 = var3.add(var6, var4 - 1, var7);
                        if (this.mob.isInWalkTargetRange(var8) && this.isTargetPos(this.mob.world, var8)) {
                            this.targetPos = var8;
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    protected abstract boolean isTargetPos(World world, BlockPos pos);
}

