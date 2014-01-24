package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public abstract class GoToBlockGoal extends Goal {
    private final PathFinderMobEntity entity;
    private final double speed;
    protected int cooldown;
    private int activeTicks;
    private int maxActiveTicks;
    protected BlockPos target = BlockPos.ORIGIN;
    private boolean reachedTarget;
    private int range;

    public GoToBlockGoal(PathFinderMobEntity var1, double var2, int var4) {
        this.entity = var1;
        this.speed = var2;
        this.range = var4;
        this.setControls(5);
    }

    @Override
    public boolean canStart() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        } else {
            this.cooldown = 200 + this.entity.getRandom().nextInt(200);
            return this.findNearestBlock();
        }
    }

    @Override
    public boolean shouldContinue() {
        return this.activeTicks >= -this.maxActiveTicks && this.activeTicks <= 1200 && this.isValidTarget(this.entity.world, this.target);
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.target.getX() + 0.5, this.target.getY() + 1, this.target.getZ() + 0.5, this.speed);
        this.activeTicks = 0;
        this.maxActiveTicks = this.entity.getRandom().nextInt(this.entity.getRandom().nextInt(1200) + 1200) + 1200;
    }

    @Override
    public void stop() {
    }

    @Override
    public void tick() {
        if (this.entity.getSquaredDistanceToCenter(this.target.up()) > 1.0) {
            this.reachedTarget = false;
            this.activeTicks++;
            if (this.activeTicks % 40 == 0) {
                this.entity.getNavigation().moveTo(this.target.getX() + 0.5, this.target.getY() + 1, this.target.getZ() + 0.5, this.speed);
            }
        } else {
            this.reachedTarget = true;
            this.activeTicks--;
        }
    }

    protected boolean hasReachedTarget() {
        return this.reachedTarget;
    }

    private boolean findNearestBlock() {
        int var1 = this.range;
        boolean var2 = true;
        BlockPos var3 = new BlockPos(this.entity);

        for (byte var4 = 0; var4 <= 1; var4 = (byte)(var4 > 0 ? -var4 : 1 - var4)) {
            for (int var5 = 0; var5 < var1; var5++) {
                for (byte var6 = 0; var6 <= var5; var6 = (byte)(var6 > 0 ? -var6 : 1 - var6)) {
                    for (byte var7 = (byte)(var6 < var5 && var6 > -var5 ? var5 : 0); var7 <= var5; var7 = (byte)(var7 > 0 ? -var7 : 1 - var7)) {
                        BlockPos var8 = var3.add(var6, var4 - 1, var7);
                        if (this.entity.isValidGoalTarget(var8) && this.isValidTarget(this.entity.world, var8)) {
                            this.target = var8;
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    protected abstract boolean isValidTarget(World world, BlockPos blockPos);
}

