package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MobEntityPlayerTargetGoal extends Goal {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MobEntity mob;
    private final Predicate<Entity> targetFilter;
    private final ActiveTargetGoal.EntityDistanceComparator comparator;
    private LivingEntity target;

    public MobEntityPlayerTargetGoal(MobEntity mobEntity) {
        this.mob = mobEntity;
        if (mobEntity instanceof PathFinderMobEntity) {
            LOGGER.warn("Use NearestAttackableTargetGoal.class for PathfinerMob mobs!");
        }

        this.targetFilter = new Predicate<Entity>() {
            public boolean apply(@Nullable Entity entity) {
                if (!(entity instanceof PlayerEntity)) {
                    return false;
                }

                if (((PlayerEntity)entity).abilities.invulnerable) {
                    return false;
                }

                double d = MobEntityPlayerTargetGoal.this.getFollowRange();
                if (entity.isSneaking()) {
                    d *= 0.8F;
                }

                if (entity.isInvisible()) {
                    float f = ((PlayerEntity)entity).getArmorEquippedRatio();
                    if (f < 0.1F) {
                        f = 0.1F;
                    }

                    d *= 0.7F * f;
                }

                return entity.distanceTo(MobEntityPlayerTargetGoal.this.mob) > d
                    ? false
                    : TrackTargetGoal.isTarget(MobEntityPlayerTargetGoal.this.mob, (LivingEntity)entity, false, true);
            }
        };
        this.comparator = new ActiveTargetGoal.EntityDistanceComparator(mobEntity);
    }

    @Override
    public boolean canStart() {
        double d = this.getFollowRange();
        List<PlayerEntity> list = this.mob.world.getEntitiesOfType(PlayerEntity.class, this.mob.getShape().grown(d, 4.0, d), this.targetFilter);
        Collections.sort(list, this.comparator);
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

        if (livingEntity instanceof PlayerEntity && ((PlayerEntity)livingEntity).abilities.invulnerable) {
            return false;
        }

        AbstractTeam abstractTeam = this.mob.getTeam();
        AbstractTeam abstractTeam2 = livingEntity.getTeam();
        if (abstractTeam != null && abstractTeam2 == abstractTeam) {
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

