package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import java.util.Collections;
import java.util.List;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MobEntityActiveTargetGoal extends Goal {
    private static final Logger LOGGER = LogManager.getLogger();
    private MobEntity mob;
    private final Predicate targetFilter;
    private final ActiveTargetGoal__EntityDistanceComparator entityDistanceComparator;
    private LivingEntity target;
    private Class targetType;

    public MobEntityActiveTargetGoal(MobEntity var1, Class var2) {
        this.mob = var1;
        this.targetType = var2;
        if (var1 instanceof PathFinderMobEntity) {
            LOGGER.warn("Use NearestAttackableTargetGoal.class for PathfinerMob mobs!");
        }

        this.targetFilter = new MobEntityActiveTargetGoal__47458371(this);
        this.entityDistanceComparator = new ActiveTargetGoal__EntityDistanceComparator(var1);
    }

    @Override
    public boolean canStart() {
        double var1 = this.getFollowRange();
        List var3 = this.mob.world.getEntitiesOfType(this.targetType, this.mob.getShape().grown(var1, 4.0, var1), this.targetFilter);
        Collections.sort(var3, this.entityDistanceComparator);
        if (var3.isEmpty()) {
            return false;
        }

        this.target = (LivingEntity)var3.get(0);
        return true;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity var1 = this.mob.getAttackTarget();
        if (var1 == null) {
            return false;
        }

        if (!var1.isAlive()) {
            return false;
        }

        double var2 = this.getFollowRange();
        return this.mob.squaredDistanceTo(var1) > var2 * var2
            ? false
            : !(var1 instanceof ServerPlayerEntity) || !((ServerPlayerEntity)var1).interactionManager.isCreative();
    }

    @Override
    public void start() {
        this.mob.setAttackTarget(this.target);
        super.start();
    }

    @Override
    public void stop() {
        this.mob.setAttackTarget(null);
        super.start();
    }

    protected double getFollowRange() {
        EntityAttributeInstance var1 = this.mob.getAttribute(EntityAttributes.FOLLOW_RANGE);
        return var1 == null ? 16.0 : var1.get();
    }
}

