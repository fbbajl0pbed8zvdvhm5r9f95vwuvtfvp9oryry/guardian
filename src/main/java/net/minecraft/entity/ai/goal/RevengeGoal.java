package net.minecraft.entity.ai.goal;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.util.math.Box;

public class RevengeGoal extends TrackTargetGoal {
    private boolean groupRevenge;
    private int lastAttackedTime;
    private final Class[] noRevengeTypes;

    public RevengeGoal(PathAwareEntity var1, boolean var2, Class... var3) {
        super(var1, false);
        this.groupRevenge = var2;
        this.noRevengeTypes = var3;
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
                    new Box(this.mob.x, this.mob.y, this.mob.z, this.mob.x + 1.0, this.mob.y + 1.0, this.mob.z + 1.0).expand(var1, 10.0, var1)
                )) {
                if (this.mob != var5 && var5.getTarget() == null && !var5.isInSameTeam(this.mob.getAttacker())) {
                    boolean var6 = false;

                    for (Class var10 : this.noRevengeTypes) {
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

    protected void setMobEntityTarget(PathAwareEntity var1, LivingEntity var2) {
        var1.setTarget(var2);
    }
}

