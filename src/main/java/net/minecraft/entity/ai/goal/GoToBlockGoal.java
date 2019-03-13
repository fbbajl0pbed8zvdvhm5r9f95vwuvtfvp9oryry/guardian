package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public abstract class GoToBlockGoal extends Goal {
    protected final PathFinderMobEntity entity;
    public final double speed;
    protected int cooldown;
    protected int activeTicks;
    private int maxActiveTicks;
    protected BlockPos target = BlockPos.ORIGIN;
    private boolean reachedTarget;
    private final int f_0269634;
    private final int range;
    public int lowestY;

    public GoToBlockGoal(PathFinderMobEntity pathFinderMobEntity, double d, int i) {
        this(pathFinderMobEntity, d, i, 1);
    }

    public GoToBlockGoal(PathFinderMobEntity pathFinderMobEntity, double d, int i, int j) {
        this.entity = pathFinderMobEntity;
        this.speed = d;
        this.f_0269634 = i;
        this.lowestY = 0;
        this.range = j;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_8551593));
    }

    @Override
    public boolean canStart() {
        if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        } else {
            this.cooldown = this.m_6793978(this.entity);
            return this.findNearestBlock();
        }
    }

    protected int m_6793978(PathFinderMobEntity pathFinderMobEntity) {
        return 200 + pathFinderMobEntity.getRandom().nextInt(200);
    }

    @Override
    public boolean shouldContinue() {
        return this.activeTicks >= -this.maxActiveTicks && this.activeTicks <= 1200 && this.isValidTarget(this.entity.world, this.target);
    }

    @Override
    public void start() {
        this.m_9185356();
        this.activeTicks = 0;
        this.maxActiveTicks = this.entity.getRandom().nextInt(this.entity.getRandom().nextInt(1200) + 1200) + 1200;
    }

    protected void m_9185356() {
        this.entity.getNavigation().moveTo(this.target.getX() + 0.5, this.target.getY() + 1, this.target.getZ() + 0.5, this.speed);
    }

    public double getDesiredDistanceToTarget() {
        return 1.0;
    }

    @Override
    public void tick() {
        if (this.entity.getSquaredDistanceToCenter(this.target.up()) > this.getDesiredDistanceToTarget()) {
            this.reachedTarget = false;
            this.activeTicks++;
            if (this.shouldResetPath()) {
                this.entity.getNavigation().moveTo(this.target.getX() + 0.5, this.target.getY() + 1, this.target.getZ() + 0.5, this.speed);
            }
        } else {
            this.reachedTarget = true;
            this.activeTicks--;
        }
    }

    public boolean shouldResetPath() {
        return this.activeTicks % 40 == 0;
    }

    protected boolean hasReachedTarget() {
        return this.reachedTarget;
    }

    protected boolean findNearestBlock() {
        int i = this.f_0269634;
        int j = this.range;
        BlockPos blockPos = new BlockPos(this.entity);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k = this.lowestY; k <= j; k = k > 0 ? -k : 1 - k) {
            for (int l = 0; l < i; l++) {
                for (int m = 0; m <= l; m = m > 0 ? -m : 1 - m) {
                    for (int n = m < l && m > -l ? l : 0; n <= l; n = n > 0 ? -n : 1 - n) {
                        mutable.set(blockPos).move(m, k - 1, n);
                        if (this.entity.m_4210161(mutable) && this.isValidTarget(this.entity.world, mutable)) {
                            this.target = mutable;
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    protected abstract boolean isValidTarget(WorldView worldView, BlockPos blockPos);
}

