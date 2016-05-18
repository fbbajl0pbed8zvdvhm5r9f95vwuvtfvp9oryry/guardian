package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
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
    private final MobEntity mob;
    private final Predicate<LivingEntity> targetFilter;
    private final ActiveTargetGoal.EntityDistanceComparator entityDistanceComparator;
    private LivingEntity target;
    private final Class<? extends LivingEntity> targetType;

    public MobEntityActiveTargetGoal(MobEntity mobEntity, Class<? extends LivingEntity> class_) {
        this.mob = mobEntity;
        this.targetType = class_;
        if (mobEntity instanceof PathFinderMobEntity) {
            LOGGER.warn("Use NearestAttackableTargetGoal.class for PathfinerMob mobs!");
        }

        this.targetFilter = new Predicate<LivingEntity>() {
            public boolean apply(@Nullable LivingEntity livingEntity) {
                double d = MobEntityActiveTargetGoal.this.getFollowRange();
                if (livingEntity.isSneaking()) {
                    d *= 0.8F;
                }

                if (livingEntity.isInvisible()) {
                    return false;
                } else {
                    return livingEntity.distanceTo(MobEntityActiveTargetGoal.this.mob) > d
                        ? false
                        : TrackTargetGoal.isTarget(MobEntityActiveTargetGoal.this.mob, livingEntity, false, true);
                }
            }
        };
        this.entityDistanceComparator = new ActiveTargetGoal.EntityDistanceComparator(mobEntity);
    }

    @Override
    public boolean canStart() {
        double d = this.getFollowRange();
        List<LivingEntity> list = this.mob.world.getEntitiesOfType(this.targetType, this.mob.getShape().grown(d, 4.0, d), this.targetFilter);
        Collections.sort(list, this.entityDistanceComparator);
        if (list.isEmpty()) {
            return false;
        }

        this.target = list.get(0);
        return true;
    }

    @Override
    public boolean shouldContinue() {
        LivingEntity livingEntity = this.mob.getAttackTarget();
        if (livingEntity == null) {
            return false;
        }

        if (!livingEntity.isAlive()) {
            return false;
        }

        double d = this.getFollowRange();
        return this.mob.squaredDistanceTo(livingEntity) > d * d
            ? false
            : !(livingEntity instanceof ServerPlayerEntity) || !((ServerPlayerEntity)livingEntity).interactionManager.isCreative();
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
        EntityAttributeInstance entityAttributeInstance = this.mob.getAttribute(EntityAttributes.FOLLOW_RANGE);
        return entityAttributeInstance == null ? 16.0 : entityAttributeInstance.get();
    }
}

