package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import java.util.Collections;
import java.util.List;
import net.minecraft.class_4533;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.predicate.EntityPredicate;

public class FollowTargetGoal extends TrackTargetGoal {
    protected final Class targetClass;
    private final int reciprocalChance;
    protected final class_929 field_3629;
    protected Predicate targetPredicate;
    protected LivingEntity target;

    public FollowTargetGoal(PathAwareEntity var1, Class var2, boolean var3) {
        this(var1, var2, var3, false);
    }

    public FollowTargetGoal(PathAwareEntity var1, Class var2, boolean var3, boolean var4) {
        this(var1, var2, 10, var3, var4, null);
    }

    public FollowTargetGoal(PathAwareEntity var1, Class var2, int var3, boolean var4, boolean var5, Predicate var6) {
        super(var1, var4, var5);
        this.targetClass = var2;
        this.reciprocalChance = var3;
        this.field_3629 = new class_929(var1);
        this.setCategoryBits(1);
        this.targetPredicate = new class_4533(this, var6);
    }

    @Override
    public boolean canStart() {
        if (this.reciprocalChance > 0 && this.mob.getRandom().nextInt(this.reciprocalChance) != 0) {
            return false;
        }

        double var1 = this.getFollowRange();
        List var3 = this.mob
            .world
            .getEntitiesInBox(
                this.targetClass, this.mob.getBoundingBox().expand(var1, 4.0, var1), Predicates.and(this.targetPredicate, EntityPredicate.EXCEPT_SPECTATOR)
            );
        Collections.sort(var3, this.field_3629);
        if (var3.isEmpty()) {
            return false;
        }

        this.target = (LivingEntity)var3.get(0);
        return true;
    }

    @Override
    public void start() {
        this.mob.setTarget(this.target);
        super.start();
    }
}

