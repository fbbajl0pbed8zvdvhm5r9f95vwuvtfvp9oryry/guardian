package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.world.village.Village;

public class TrackIronGolemTargetGoal extends TrackTargetGoal {
    private final IronGolemEntity golem;
    private LivingEntity target;

    public TrackIronGolemTargetGoal(IronGolemEntity ironGolemEntity) {
        super(ironGolemEntity, false, true);
        this.golem = ironGolemEntity;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        Village village = this.golem.getVillage();
        if (village == null) {
            return false;
        } else {
            this.target = village.getNearestAttacker(this.golem);
            if (this.target instanceof CreeperEntity) {
                return false;
            } else if (this.canTarget(this.target, C_33411697.f_36661685)) {
                return true;
            } else if (this.mob.getRandom().nextInt(20) == 0) {
                this.target = village.getNearestPlayer(this.golem);
                return this.canTarget(this.target, C_33411697.f_36661685);
            } else {
                return false;
            }
        }
    }

    @Override
    public void start() {
        this.golem.setAttackTarget(this.target);
        super.start();
    }
}

