package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    boolean callOthersForRevenge;
    LivingEntity attacker;

    public RevengeGoal(PathFinderMobEntity var1, boolean var2) {
        super(var1, 16.0F, false);
        this.callOthersForRevenge = var2;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        return this.canTarget(this.mob.getAttacker(), true);
    }

    @Override
    public boolean shouldContinue() {
        return this.mob.getAttacker() != null && this.mob.getAttacker() != this.attacker;
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.mob.getAttacker());
        this.attacker = this.mob.getAttacker();
        if (this.callOthersForRevenge) {
            for (PathFinderMobEntity var3 : this.mob
                .world
                .getEntitiesOfType(
                    this.mob.getClass(),
                    Box.getPool()
                        .create(this.mob.x, this.mob.y, this.mob.z, this.mob.x + 1.0, this.mob.y + 1.0, this.mob.z + 1.0)
                        .grown(this.range, 10.0, this.range)
                )) {
                if (this.mob != var3 && var3.getAttackTarget() == null) {
                    var3.setAttackTarget(this.mob.getAttacker());
                }
            }
        }

        super.start();
    }

    @Override
    public void stop() {
        if (this.mob.getAttackTarget() != null
            && this.mob.getAttackTarget() instanceof PlayerEntity
            && ((PlayerEntity)this.mob.getAttackTarget()).abilities.invulnerable) {
            super.stop();
        }
    }
}

