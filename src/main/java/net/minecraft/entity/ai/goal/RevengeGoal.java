package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    private boolean callOthersForRevenge;
    private int lastAttackedTime;
    private final Class[] ignoredTypes;

    public RevengeGoal(PathFinderMobEntity var1, boolean var2, Class... var3) {
        super(var1, false);
        this.callOthersForRevenge = var2;
        this.ignoredTypes = var3;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        int var1 = this.mob.getLastAttackedTime();
        return var1 != this.lastAttackedTime && this.canTarget(this.mob.getAttacker(), false);
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.mob.getAttacker());
        this.lastAttackedTime = this.mob.getLastAttackedTime();
        if (this.callOthersForRevenge) {
            double var1 = this.getFollowRange();

            for (PathFinderMobEntity var5 : this.mob
                .world
                .getEntitiesOfType(
                    this.mob.getClass(),
                    new Box(this.mob.x, this.mob.y, this.mob.z, this.mob.x + 1.0, this.mob.y + 1.0, this.mob.z + 1.0).grown(var1, 10.0, var1)
                )) {
                if (this.mob != var5 && var5.getAttackTarget() == null && !var5.isInSameTeam(this.mob.getAttacker())) {
                    boolean var6 = false;

                    for (Class var10 : this.ignoredTypes) {
                        if (var5.getClass() == var10) {
                            var6 = true;
                            break;
                        }
                    }

                    if (!var6) {
                        this.setMobEntityTarget(var5, this.mob.getAttacker());
                    }
                }
            }
        }

        super.start();
    }

    protected void setMobEntityTarget(PathFinderMobEntity var1, LivingEntity var2) {
        var1.setAttackTarget(var2);
    }
}

