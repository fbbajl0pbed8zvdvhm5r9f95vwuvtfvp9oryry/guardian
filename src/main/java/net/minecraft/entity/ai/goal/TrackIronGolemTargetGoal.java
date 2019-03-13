package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;

public class TrackIronGolemTargetGoal extends TrackTargetGoal {
    private final IronGolemEntity golem;
    private LivingEntity target;

    public TrackIronGolemTargetGoal(IronGolemEntity ironGolemEntity) {
        super(ironGolemEntity, false, true);
        this.golem = ironGolemEntity;
        this.setControls(EnumSet.of(Goal.C_6614172.f_7351205));
    }

    @Override
    public boolean canStart() {
        return false;
    }

    @Override
    public void start() {
        this.golem.setAttackTarget(this.target);
        super.start();
    }
}

