package net.minecraft.entity.ai.goal;

import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;

public class BreakDoorGoal extends AbstractDoorInteractGoal {
    private final Predicate<Difficulty> f_10505168;
    protected int breakProgress;
    protected int previousBreakProgress = -1;
    protected int f_83302280 = -1;

    public BreakDoorGoal(MobEntity mobEntity, Predicate<Difficulty> predicate) {
        super(mobEntity);
        this.f_10505168 = predicate;
    }

    public BreakDoorGoal(MobEntity mobEntity, int i, Predicate<Difficulty> predicate) {
        this(mobEntity, predicate);
        this.f_83302280 = i;
    }

    protected int m_43609768() {
        return Math.max(240, this.f_83302280);
    }

    @Override
    public boolean canStart() {
        if (!super.canStart()) {
            return false;
        } else {
            return !this.mob.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)
                ? false
                : this.m_55976627(this.mob.world.getDifficulty()) && !this.m_98408320();
        }
    }

    @Override
    public void start() {
        super.start();
        this.breakProgress = 0;
    }

    @Override
    public boolean shouldContinue() {
        return this.breakProgress <= this.m_43609768()
            && !this.m_98408320()
            && this.doorPos.m_69706092(this.mob.m_91583273(), 2.0)
            && this.m_55976627(this.mob.world.getDifficulty());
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
            this.mob.world.m_19194712(1019, this.doorPos, 0);
            if (!this.mob.armSwinging) {
                this.mob.swingArm(this.mob.getHandInUse());
            }
        }

        this.breakProgress++;
        int i = (int)((float)this.breakProgress / this.m_43609768() * 10.0F);
        if (i != this.previousBreakProgress) {
            this.mob.world.updateBlockMiningProgress(this.mob.getNetworkId(), this.doorPos, i);
            this.previousBreakProgress = i;
        }

        if (this.breakProgress == this.m_43609768() && this.m_55976627(this.mob.world.getDifficulty())) {
            this.mob.world.removeBlock(this.doorPos, false);
            this.mob.world.m_19194712(1021, this.doorPos, 0);
            this.mob.world.m_19194712(2001, this.doorPos, Block.serialize(this.mob.world.getBlockState(this.doorPos)));
        }
    }

    private boolean m_55976627(Difficulty difficulty) {
        return this.f_10505168.test(difficulty);
    }
}

