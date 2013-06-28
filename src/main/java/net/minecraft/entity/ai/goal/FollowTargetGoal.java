package net.minecraft.entity.ai.goal;

import java.util.Collections;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.entity.predicate.class_1711;

public class FollowTargetGoal extends TrackTargetGoal {
    private final Class targetClass;
    private final int reciprocalChance;
    private final class_929 field_3629;
    private final EntityPredicate field_5362;
    private LivingEntity target;

    public FollowTargetGoal(PathAwareEntity var1, Class var2, int var3, boolean var4) {
        this(var1, var2, var3, var4, false);
    }

    public FollowTargetGoal(PathAwareEntity var1, Class var2, int var3, boolean var4, boolean var5) {
        this(var1, var2, var3, var4, var5, null);
    }

    public FollowTargetGoal(PathAwareEntity var1, Class var2, int var3, boolean var4, boolean var5, EntityPredicate var6) {
        super(var1, var4, var5);
        this.targetClass = var2;
        this.reciprocalChance = var3;
        this.field_3629 = new class_929(var1);
        this.setCategoryBits(1);
        this.field_5362 = new class_1711(this, var6);
    }

    @Override
    public boolean canStart() {
        if (this.reciprocalChance > 0 && this.mob.getRandom().nextInt(this.reciprocalChance) != 0) {
            return false;
        }

        double var1 = this.getFollowRange();
        List var3 = this.mob.world.getEntitiesInBox(this.targetClass, this.mob.boundingBox.expand(var1, 4.0, var1), this.field_5362);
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

