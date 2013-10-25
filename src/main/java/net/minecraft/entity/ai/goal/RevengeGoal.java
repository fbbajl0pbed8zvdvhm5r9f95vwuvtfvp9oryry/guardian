package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    boolean groupRevenge;
    private int lastAttackedTime;

    public RevengeGoal(PathAwareEntity var1, boolean var2) {
        super(var1, false);
        this.groupRevenge = var2;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        int var1 = this.mob.getLastHurtTimestamp();
        return var1 != this.lastAttackedTime && this.canTrack(this.mob.getAttacker(), false);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.mob.getAttacker());
        this.lastAttackedTime = this.mob.getLastHurtTimestamp();
        if (this.groupRevenge) {
            double var1 = this.getFollowRange();

            for (PathAwareEntity var5 : this.mob
                .world
                .getEntitiesInBox(
                    this.mob.getClass(),
                    Box.method_22400()
                        .method_22403(this.mob.x, this.mob.y, this.mob.z, this.mob.x + 1.0, this.mob.y + 1.0, this.mob.z + 1.0)
                        .expand(var1, 10.0, var1)
                )) {
                if (this.mob != var5 && var5.getTarget() == null && !var5.isInSameTeam(this.mob.getAttacker())) {
                    var5.setTarget(this.mob.getAttacker());
                }
            }
        }

        super.start();
    }
}

