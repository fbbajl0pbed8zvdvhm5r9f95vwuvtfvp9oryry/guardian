package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.world.Difficulty;

public class BreakDoorGoal extends AbstractDoorInteractGoal {
    private int breakProgress;
    private int previousBreakProgress = -1;

    public BreakDoorGoal(MobEntity var1) {
        super(var1);
    }

    @Override
    public boolean canStart() {
        if (!super.canStart()) {
            return false;
        } else {
            return !this.mob.world.getGameRules().getBoolean("mobGriefing")
                ? false
                : !this.doorBlock.getOpen(this.mob.world, this.doorX, this.doorY, this.doorZ);
        }
    }

    @Override
    public void start() {
        super.start();
        this.breakProgress = 0;
    }

    @Override
    public boolean shouldContinue() {
        double var1 = this.mob.squaredDistanceTo(this.doorX, this.doorY, this.doorZ);
        return this.breakProgress <= 240 && !this.doorBlock.getOpen(this.mob.world, this.doorX, this.doorY, this.doorZ) && var1 < 4.0;
    }

    @Override
    public void stop() {
        super.stop();
        this.mob.world.updateBlockMiningProgress(this.mob.getNetworkId(), this.doorX, this.doorY, this.doorZ, -1);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.mob.getRandom().nextInt(20) == 0) {
            this.mob.world.doEvent(1010, this.doorX, this.doorY, this.doorZ, 0);
        }

        this.breakProgress++;
        int var1 = (int)(this.breakProgress / 240.0F * 10.0F);
        if (var1 != this.previousBreakProgress) {
            this.mob.world.updateBlockMiningProgress(this.mob.getNetworkId(), this.doorX, this.doorY, this.doorZ, var1);
            this.previousBreakProgress = var1;
        }

        if (this.breakProgress == 240 && this.mob.world.difficulty == Difficulty.HARD) {
            this.mob.world.removeBlock(this.doorX, this.doorY, this.doorZ);
            this.mob.world.doEvent(1012, this.doorX, this.doorY, this.doorZ, 0);
            this.mob.world.doEvent(2001, this.doorX, this.doorY, this.doorZ, Block.getId(this.doorBlock));
        }
    }
}

