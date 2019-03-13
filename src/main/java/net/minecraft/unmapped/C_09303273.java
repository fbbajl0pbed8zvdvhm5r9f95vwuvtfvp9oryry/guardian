package net.minecraft.unmapped;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.GoToBlockGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class C_09303273 extends GoToBlockGoal {
    private final OcelotEntity f_90512757;

    public C_09303273(OcelotEntity ocelotEntity, double d, int i) {
        super(ocelotEntity, d, i, 6);
        this.f_90512757 = ocelotEntity;
        this.lowestY = -2;
        this.setControls(EnumSet.of(Goal.C_33472295.JUMP, Goal.C_33472295.MOVE));
    }

    @Override
    public boolean canStart() {
        return this.f_90512757.isTamed() && !this.f_90512757.isSitting() && !this.f_90512757.m_45950047() && super.canStart();
    }

    @Override
    public void start() {
        super.start();
        this.f_90512757.getSitGoal().setEnabledWithOwner(false);
    }

    @Override
    protected int m_60719607(PathFinderMobEntity pathFinderMobEntity) {
        return 40;
    }

    @Override
    public void stop() {
        super.stop();
        this.f_90512757.m_55288459(false);
    }

    @Override
    public void tick() {
        super.tick();
        this.f_90512757.getSitGoal().setEnabledWithOwner(false);
        if (!this.hasReachedTarget()) {
            this.f_90512757.m_55288459(false);
        } else if (!this.f_90512757.m_45950047()) {
            this.f_90512757.m_55288459(true);
        }
    }

    @Override
    protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
        return worldView.isAir(blockPos.up()) && worldView.getBlockState(blockPos).getBlock().is(BlockTags.BEDS);
    }
}

