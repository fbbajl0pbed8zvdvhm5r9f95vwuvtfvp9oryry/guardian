package net.minecraft.entity.ai.goal;

import com.google.common.base.Predicate;
import java.util.Collections;
import java.util.List;
import net.minecraft.class_4532;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.scoreboard.AbstractTeam;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FindPlayerGoal extends Goal {
    private static final Logger LOGGER = LogManager.getLogger();
    private MobEntity mob;
    private final Predicate targetPredicate;
    private final class_929 field_11960;
    private LivingEntity target;

    public FindPlayerGoal(MobEntity var1) {
        this.mob = var1;
        if (var1 instanceof PathAwareEntity) {
            LOGGER.warn("Use NearestAttackableTargetGoal.class for PathfinerMob mobs!");
        }

        this.targetPredicate = new class_4532(this);
        this.field_11960 = new class_929(var1);
    }

    @Override
    public boolean canStart() {
        double var1 = this.method_11022();
        List var3 = this.mob.world.getEntitiesInBox(PlayerEntity.class, this.mob.getBoundingBox().expand(var1, 4.0, var1), this.targetPredicate);
        Collections.sort(var3, this.field_11960);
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

        if (var1 instanceof PlayerEntity && ((PlayerEntity)var1).abilities.invulnerable) {
            return false;
        }

        AbstractTeam var2 = this.mob.getScoreboardTeam();
        AbstractTeam var3 = var1.getScoreboardTeam();
        if (var2 != null && var3 == var2) {
            return false;
        }

        double var4 = this.method_11022();
        return this.mob.squaredDistanceTo(var1) > var4 * var4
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

    protected double method_11022() {
        EntityAttributeInstance var1 = this.mob.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE);
        return var1 == null ? 16.0 : var1.getValue();
    }
}

