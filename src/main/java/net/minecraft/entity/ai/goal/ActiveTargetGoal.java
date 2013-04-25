package net.minecraft.entity.ai.goal;

import java.util.Collections;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;

public class ActiveTargetGoal extends TrackTargetGoal {
    LivingEntity target;
    Class targetType;
    int chanceToStartGoal;
    private final EntityFilter targetFilter;
    private ActiveTargetGoal__EntityDistanceComparator comparator;

    public ActiveTargetGoal(PathFinderMobEntity var1, Class var2, float var3, int var4, boolean var5) {
        this(var1, var2, var3, var4, var5, false);
    }

    public ActiveTargetGoal(PathFinderMobEntity var1, Class var2, float var3, int var4, boolean var5, boolean var6) {
        this(var1, var2, var3, var4, var5, var6, null);
    }

    public ActiveTargetGoal(PathFinderMobEntity var1, Class var2, float var3, int var4, boolean var5, boolean var6, EntityFilter var7) {
        super(var1, var3, var5, var6);
        this.targetType = var2;
        this.range = var3;
        this.chanceToStartGoal = var4;
        this.comparator = new ActiveTargetGoal__EntityDistanceComparator(this, var1);
        this.targetFilter = var7;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.chanceToStartGoal > 0 && this.mob.getRandom().nextInt(this.chanceToStartGoal) != 0) {
            return false;
        }

        if (this.targetType == PlayerEntity.class) {
            PlayerEntity var1 = this.mob.world.getNearestPlayerToAttack(this.mob, this.range);
            if (this.canTarget(var1, false)) {
                this.target = var1;
                return true;
            }
        } else {
            List var5 = this.mob.world.getEntitiesOfType(this.targetType, this.mob.shape.grown(this.range, 4.0, this.range), this.targetFilter);
            Collections.sort(var5, this.comparator);

            for (Entity var3 : var5) {
                LivingEntity var4 = (LivingEntity)var3;
                if (this.canTarget(var4, false)) {
                    this.target = var4;
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.target);
        super.start();
    }
}

