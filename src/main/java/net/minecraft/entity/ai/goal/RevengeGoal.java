package net.minecraft.entity.ai.goal;

import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    boolean groupRevenge;

    public RevengeGoal(PathAwareEntity var1, boolean var2) {
        super(var1, false);
        this.groupRevenge = var2;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        return this.canTrack(this.mob.getAttacker(), false);
    }

    @Override
    public void start() {
        this.mob.setTarget(this.mob.getAttacker());
        if (this.groupRevenge) {
            double var1 = this.getFollowRange();

            for (PathAwareEntity var5 : this.mob
                .world
                .getEntitiesInBox(
                    this.mob.getClass(),
                    Box.getLocalPool()
                        .getOrCreate(this.mob.x, this.mob.y, this.mob.z, this.mob.x + 1.0, this.mob.y + 1.0, this.mob.z + 1.0)
                        .expand(var1, 10.0, var1)
                )) {
                if (this.mob != var5 && var5.getTarget() == null) {
                    var5.setTarget(this.mob.getAttacker());
                }
            }
        }

        super.start();
    }
}

