package net.minecraft.entity.ai.goal;

import java.util.Collections;
import java.util.List;
import net.minecraft.entity.ChainedEntityFilter;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;

public class ActiveTargetGoal extends TrackTargetGoal {
    protected final Class targetType;
    private final int chanceToStartGoal;
    protected final ActiveTargetGoal__EntityDistanceComparator comparator;
    protected final EntityFilter targetFilter;
    protected LivingEntity target;

    public ActiveTargetGoal(PathFinderMobEntity var1, Class var2, boolean var3) {
        this(var1, var2, var3, false);
    }

    public ActiveTargetGoal(PathFinderMobEntity var1, Class var2, boolean var3, boolean var4) {
        this(var1, var2, 10, var3, var4, null);
    }

    public ActiveTargetGoal(PathFinderMobEntity var1, Class var2, int var3, boolean var4, boolean var5, EntityFilter var6) {
        super(var1, var4, var5);
        this.targetType = var2;
        this.chanceToStartGoal = var3;
        this.comparator = new ActiveTargetGoal__EntityDistanceComparator(var1);
        this.setControls(1);
        this.targetFilter = new ActiveTargetGoal__87413105(this, var6);
    }

    @Override
    public boolean canStart() {
        if (this.chanceToStartGoal > 0 && this.mob.getRandom().nextInt(this.chanceToStartGoal) != 0) {
            return false;
        }

        double var1 = this.getFollowRange();
        List var3 = this.mob
            .world
            .getEntitiesOfType(
                this.targetType, this.mob.getShape().grown(var1, 4.0, var1), ChainedEntityFilter.and(this.targetFilter, EntityFilter.NOT_SPECTATOR)
            );
        Collections.sort(var3, this.comparator);
        if (var3.isEmpty()) {
            return false;
        }

        this.target = (LivingEntity)var3.get(0);
        return true;
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.target);
        super.start();
    }
}

