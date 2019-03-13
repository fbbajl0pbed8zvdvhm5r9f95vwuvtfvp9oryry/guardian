package net.minecraft.unmapped;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.GoToBlockGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class C_5137197 extends GoToBlockGoal {
    private final OcelotEntity f_4323940;

    public C_5137197(OcelotEntity ocelotEntity, double d, int i) {
        super(ocelotEntity, d, i, 6);
        this.f_4323940 = ocelotEntity;
        this.lowestY = -2;
        this.setControls(EnumSet.of(Goal.C_6614172.f_8551593, Goal.C_6614172.f_0740888));
    }

    @Override
    public boolean canStart() {
        return this.f_4323940.isTamed() && !this.f_4323940.isSitting() && !this.f_4323940.m_8925914() && super.canStart();
    }

    @Override
    public void start() {
        super.start();
        this.f_4323940.getSitGoal().setEnabledWithOwner(false);
    }

    @Override
    protected int m_6793978(PathFinderMobEntity pathFinderMobEntity) {
        return 40;
    }

    @Override
    public void stop() {
        super.stop();
        this.f_4323940.m_5521333(false);
    }

    @Override
    public void tick() {
        super.tick();
        this.f_4323940.getSitGoal().setEnabledWithOwner(false);
        if (!this.hasReachedTarget()) {
            this.f_4323940.m_5521333(false);
        } else if (!this.f_4323940.m_8925914()) {
            this.f_4323940.m_5521333(true);
        }
    }

    @Override
    protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
        return worldView.isAir(blockPos.up()) && worldView.getBlockState(blockPos).getBlock().is(BlockTags.f_9902330);
    }
}

