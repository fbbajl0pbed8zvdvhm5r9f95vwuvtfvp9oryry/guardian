package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import java.util.Collections;
import java.util.List;
import net.minecraft.class_4531;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FindNearestEntityGoal extends Goal {
    private static final Logger LOGGER = LogManager.getLogger();
    private MobEntity mob;
    private final Predicate targetPredicate;
    private final class_929 field_11953;
    private LivingEntity target;
    private Class targetClass;

    public FindNearestEntityGoal(MobEntity var1, Class var2) {
        this.mob = var1;
        this.targetClass = var2;
        if (var1 instanceof PathAwareEntity) {
            LOGGER.warn("Use NearestAttackableTargetGoal.class for PathfinerMob mobs!");
        }

        this.targetPredicate = new class_4531(this);
        this.field_11953 = new class_929(var1);
    }

    @Override
    public boolean canStart() {
        double var1 = this.method_11019();
        List var3 = this.mob.world.getEntitiesInBox(this.targetClass, this.mob.getBoundingBox().expand(var1, 4.0, var1), this.targetPredicate);
        Collections.sort(var3, this.field_11953);
        if (var3.isEmpty()) {
            return false;
        }

        this.target = (LivingEntity)var3.get(0);
        return true;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity var1 = this.mob.getTarget();
        if (var1 == null) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        double var2 = this.method_11019();
        return this.mob.squaredDistanceTo(var1) > var2 * var2
            ? false
            : !(var1 instanceof ServerPlayerEntity) || !((ServerPlayerEntity)var1).interactionManager.isCreative();
    }

    @Override
    public void start() {
        this.mob.setTarget(this.target);
        super.start();
    }

    @Override
    public void stop() {
        this.mob.setTarget(null);
        super.start();
    }

    protected double method_11019() {
        EntityAttributeInstance var1 = this.mob.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE);
        return var1 == null ? 16.0 : var1.getValue();
    }
}

