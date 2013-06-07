package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    boolean callOthersForRevenge;
    LivingEntity attacker;

    public RevengeGoal(PathFinderMobEntity var1, boolean var2) {
        super(var1, false);
        this.callOthersForRevenge = var2;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        return this.canTarget(this.mob.getAttacker(), false);
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.mob.getAttacker());
        this.attacker = this.mob.getAttacker();
        if (this.callOthersForRevenge) {
            double var1 = this.getFollowRange();

            for (PathFinderMobEntity var5 : this.mob
                .world
                .getEntitiesOfType(
                    this.mob.getClass(),
                    Box.getPool().create(this.mob.x, this.mob.y, this.mob.z, this.mob.x + 1.0, this.mob.y + 1.0, this.mob.z + 1.0).grown(var1, 10.0, var1)
                )) {
                if (this.mob != var5 && var5.getAttackTarget() == null) {
                    var5.setAttackTarget(this.mob.getAttacker());
                }
            }
        }

        super.start();
    }

    @Override
    public void tick() {
        if (this.mob.getAttacker() != null && this.mob.getAttacker() != this.attacker) {
            this.start();
        }
    }
}

