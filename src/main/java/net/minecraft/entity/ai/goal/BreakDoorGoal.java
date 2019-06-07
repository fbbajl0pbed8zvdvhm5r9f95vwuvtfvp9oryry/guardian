package net.minecraft.entity.ai.goal;

import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;

public class BreakDoorGoal extends AbstractDoorInteractGoal {
    private final Predicate<Difficulty> f_5113094;
    protected int breakProgress;
    protected int previousBreakProgress = -1;
    protected int f_3072733 = -1;

    public BreakDoorGoal(MobEntity mobEntity, Predicate<Difficulty> predicate) {
        super(mobEntity);
        this.f_5113094 = predicate;
    }

    public BreakDoorGoal(MobEntity mobEntity, int i, Predicate<Difficulty> predicate) {
        this(mobEntity, predicate);
        this.f_3072733 = i;
    }

    protected int m_8351522() {
        return Math.max(240, this.f_3072733);
    }

    @Override
    public boolean canStart() {
        if (!super.canStart()) {
            return false;
        } else {
            return !this.mob.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)
                ? false
                : this.m_6428639(this.mob.world.getDifficulty()) && !this.m_7526704();
        }
    }

    @Override
    public void start() {
        super.start();
        this.breakProgress = 0;
    }

    @Override
    public boolean shouldContinue() {
        return this.breakProgress <= this.m_8351522()
            && !this.m_7526704()
            && this.doorPos.m_6350174(this.mob.m_1784731(), 2.0)
            && this.m_6428639(this.mob.world.getDifficulty());
    }

    @Override
    public void stop() {
        super.stop();
        this.mob.world.updateBlockMiningProgress(this.mob.getNetworkId(), this.doorPos, -1);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.mob.getRandom().nextInt(20) == 0) {
            this.mob.world.m_5097261(1019, this.doorPos, 0);
            if (!this.mob.armSwinging) {
                this.mob.swingArm(this.mob.getHandInUse());
            }
        }

        this.breakProgress++;
        int i = (int)((float)this.breakProgress / this.m_8351522() * 10.0F);
        if (i != this.previousBreakProgress) {
            this.mob.world.updateBlockMiningProgress(this.mob.getNetworkId(), this.doorPos, i);
            this.previousBreakProgress = i;
        }

        if (this.breakProgress == this.m_8351522() && this.m_6428639(this.mob.world.getDifficulty())) {
            this.mob.world.removeBlock(this.doorPos, false);
            this.mob.world.m_5097261(1021, this.doorPos, 0);
            this.mob.world.m_5097261(2001, this.doorPos, Block.serialize(this.mob.world.getBlockState(this.doorPos)));
        }
    }

    private boolean m_6428639(Difficulty difficulty) {
        return this.f_5113094.test(difficulty);
    }
}

