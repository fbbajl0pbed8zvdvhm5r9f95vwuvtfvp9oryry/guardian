package net.minecraft.entity;

import com.google.common.base.Predicates;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.team.AbstractTeam;

public final class EntityFilter {
    public static final Predicate<Entity> ALIVE = Entity::isAlive;
    public static final Predicate<LivingEntity> f_36795039 = LivingEntity::isAlive;
    public static final Predicate<Entity> NOT_RIDING = entity -> entity.isAlive() && !entity.hasPassengers() && !entity.isRiding();
    public static final Predicate<Entity> INVENTORY = entity -> entity instanceof Inventory && entity.isAlive();
    public static final Predicate<Entity> NOT_SPECTATOR_NOT_CREATIVE = entity -> !(entity instanceof PlayerEntity)
        || !((PlayerEntity)entity).isSpectator() && !((PlayerEntity)entity).isCreative();
    public static final Predicate<Entity> NOT_SPECTATOR = entity -> !(entity instanceof PlayerEntity) || !((PlayerEntity)entity).isSpectator();

    public static Predicate<Entity> withinRange(double d, double e, double f, double g) {
        double h = g * g;
        return entity -> entity != null && entity.squaredDistanceTo(d, e, f) <= h;
    }

    public static Predicate<Entity> canBePushedBy(Entity entity) {
        AbstractTeam abstractTeam = entity.getTeam();
        AbstractTeam.CollisionRule collisionRule = abstractTeam == null ? AbstractTeam.CollisionRule.ALWAYS : abstractTeam.getCollisionRule();
        return collisionRule == AbstractTeam.CollisionRule.NEVER
            ? Predicates.alwaysFalse()
            : NOT_SPECTATOR.and(
                entity2 -> {
                    if (!entity2.isPushable()) {
                        return false;
                    }

                    if (!entity.world.isClient || entity2 instanceof PlayerEntity && ((PlayerEntity)entity2).isLocal()) {
                        AbstractTeam abstractTeam2 = entity2.getTeam();
                        AbstractTeam.CollisionRule collisionRule2 = abstractTeam2 == null
                            ? AbstractTeam.CollisionRule.ALWAYS
                            : abstractTeam2.getCollisionRule();
                        if (collisionRule2 == AbstractTeam.CollisionRule.NEVER) {
                            return false;
                        }

                        boolean bl = abstractTeam != null && abstractTeam.isAlliedTo(abstractTeam2);
                        return (collisionRule == AbstractTeam.CollisionRule.HIDE_FOR_OWN_TEAM || collisionRule2 == AbstractTeam.CollisionRule.HIDE_FOR_OWN_TEAM)
                                && bl
                            ? false
                            : collisionRule != AbstractTeam.CollisionRule.HIDE_FOR_OTHER_TEAMS
                                    && collisionRule2 != AbstractTeam.CollisionRule.HIDE_FOR_OTHER_TEAMS
                                || bl;
                    } else {
                        return false;
                    }
                }
            );
    }

    public static Predicate<Entity> isNotMounting(Entity entity) {
        return entity2 -> {
            while (entity2.isRiding()) {
                entity2 = entity2.getMount();
                if (entity2 == entity) {
                    return false;
                }
            }

            return true;
        };
    }

    public static class CanPickUpItemsFilter implements Predicate<Entity> {
        private final ItemStack item;

        public CanPickUpItemsFilter(ItemStack itemStack) {
            this.item = itemStack;
        }

        public boolean test(@Nullable Entity entity) {
            if (!entity.isAlive()) {
                return false;
            } else if (!(entity instanceof LivingEntity)) {
                return false;
            } else {
                LivingEntity livingEntity = (LivingEntity)entity;
                EquipmentSlot equipmentSlot = MobEntity.getEquipmentSlot(this.item);
                if (!livingEntity.getEquipment(equipmentSlot).isEmpty()) {
                    return false;
                } else if (livingEntity instanceof MobEntity) {
                    return ((MobEntity)livingEntity).canPickupLoot();
                } else {
                    return livingEntity instanceof ArmorStandEntity
                        ? !((ArmorStandEntity)livingEntity).isDisabled(equipmentSlot)
                        : livingEntity instanceof PlayerEntity;
                }
            }
        }
    }
}

