package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.world.Difficulty;

public class BreakDoorGoal extends DoorInteractGoal {
    private int breakProgress;
    private int prevBreakProgress = -1;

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
                : !this.doorBlock.method_303(this.mob.world, this.field_3475, this.field_3476, this.field_3477);
        }
    }

    @Override
    public void start() {
        super.start();
        this.breakProgress = 0;
    }

    @Override
    public boolean shouldContinue() {
        double var1 = this.mob.squaredDistanceTo(this.field_3475, this.field_3476, this.field_3477);
        return this.breakProgress <= 240 && !this.doorBlock.method_303(this.mob.world, this.field_3475, this.field_3476, this.field_3477) && var1 < 4.0;
    }

    @Override
    public void stop() {
        super.stop();
        this.mob.world.method_3698(this.mob.getEntityId(), this.field_3475, this.field_3476, this.field_3477, -1);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.mob.getRandom().nextInt(20) == 0) {
            this.mob.world.dispatchEvent(1010, this.field_3475, this.field_3476, this.field_3477, 0);
        }

        this.breakProgress++;
        int var1 = (int)(this.breakProgress / 240.0F * 10.0F);
        if (var1 != this.prevBreakProgress) {
            this.mob.world.method_3698(this.mob.getEntityId(), this.field_3475, this.field_3476, this.field_3477, var1);
            this.prevBreakProgress = var1;
        }

        if (this.breakProgress == 240 && this.mob.world.difficulty == Difficulty.HARD) {
            this.mob.world.method_4722(this.field_3475, this.field_3476, this.field_3477);
            this.mob.world.dispatchEvent(1012, this.field_3475, this.field_3476, this.field_3477, 0);
            this.mob.world.dispatchEvent(2001, this.field_3475, this.field_3476, this.field_3477, Block.getIdByBlock(this.doorBlock));
        }
    }
}

