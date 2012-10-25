package net.minecraft.entity.ai.goal;

import java.util.Collections;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;

public class FollowTargetGoal extends TrackTargetGoal {
    MobEntity field_3626;
    Class targetClass;
    int reciprocalChance;
    private final EntityPredicate field_5362;
    private class_929 field_3629;

    public FollowTargetGoal(MobEntity var1, Class var2, float var3, int var4, boolean var5) {
        this(var1, var2, var3, var4, var5, false);
    }

    public FollowTargetGoal(MobEntity var1, Class var2, float var3, int var4, boolean var5, boolean var6) {
        this(var1, var2, var3, var4, var5, var6, null);
    }

    public FollowTargetGoal(MobEntity var1, Class var2, float var3, int var4, boolean var5, boolean var6, EntityPredicate var7) {
        super(var1, var3, var5, var6);
        this.targetClass = var2;
        this.field_3641 = var3;
        this.reciprocalChance = var4;
        this.field_3629 = new class_929(this, var1);
        this.field_5362 = var7;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        if (this.reciprocalChance > 0 && this.field_3640.method_2618().nextInt(this.reciprocalChance) != 0) {
            return false;
        }

        if (this.targetClass == PlayerEntity.class) {
            PlayerEntity var1 = this.field_3640.world.getClosestVisiblePlayer(this.field_3640, this.field_3641);
            if (this.method_2770(var1, false)) {
                this.field_3626 = var1;
                return true;
            }
        } else {
            List var5 = this.field_3640
                .world
                .getEntitiesInBox(this.targetClass, this.field_3640.boundingBox.expand(this.field_3641, 4.0, this.field_3641), this.field_5362);
            Collections.sort(var5, this.field_3629);

            for (Entity var3 : var5) {
                MobEntity var4 = (MobEntity)var3;
                if (this.method_2770(var4, false)) {
                    this.field_3626 = var4;
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void start() {
        this.field_3640.method_2629(this.field_3626);
        super.start();
    }
}

