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
    public static final Predicate<Entity> NOT_RIDING = entity -> entity.isAlive() && !entity.hasPassengers() && !entity.isRiding();
    public static final Predicate<Entity> INVENTORY = entity -> entity instanceof Inventory && entity.isAlive();
    public static final Predicate<Entity> NOT_SPECTATOR_NOT_CREATIVE = entity -> !(entity instanceof PlayerEntity)
        || !((PlayerEntity)entity).isSpectator() && !((PlayerEntity)entity).isCreative();
    public static final Predicate<Entity> NOT_SPECTATOR = entity -> !(entity instanceof PlayerEntity) || !((PlayerEntity)entity).isSpectator();

    public static Predicate<Entity> withinRange(double d, double e, double f, double g) {
        double h = g * g;
        return entity -> entity != null && entity.squaredDistanceTo(d, e, f) <= h;
    }

    public static Predicate<Entity> canBePushedBy(final Entity entity) {
        final AbstractTeam abstractTeam = entity.getTeam();
        final AbstractTeam.CollisionRule collisionRule = abstractTeam == null ? AbstractTeam.CollisionRule.ALWAYS : abstractTeam.getCollisionRule();
        return collisionRule == AbstractTeam.CollisionRule.NEVER
            ? Predicates.alwaysFalse()
            : NOT_SPECTATOR.and(
                new Predicate<Entity>() {
                    public boolean test(Entity entityx) {
                        if (!entity.isPushable()) {
                            return false;
                        }

                        if (!entity.world.isClient || entity instanceof PlayerEntity && ((PlayerEntity)entity).isLocal()) {
                            AbstractTeam abstractTeamx = entity.getTeam();
                            AbstractTeam.CollisionRule collisionRulex = abstractTeamx == null
                                ? AbstractTeam.CollisionRule.ALWAYS
                                : abstractTeamx.getCollisionRule();
                            if (collisionRulex == AbstractTeam.CollisionRule.NEVER) {
                                return false;
                            }

                            boolean bl = abstractTeam != null && abstractTeam.isAlliedTo(abstractTeamx);
                            return (
                                        collisionRule == AbstractTeam.CollisionRule.HIDE_FOR_OWN_TEAM
                                            || collisionRulex == AbstractTeam.CollisionRule.HIDE_FOR_OWN_TEAM
                                    )
                                    && bl
                                ? false
                                : collisionRule != AbstractTeam.CollisionRule.HIDE_FOR_OTHER_TEAMS
                                        && collisionRulex != AbstractTeam.CollisionRule.HIDE_FOR_OTHER_TEAMS
                                    || bl;
                        } else {
                            return false;
                        }
                    }
                }
            );
    }

    public static Predicate<Entity> isNotMounting(final Entity entity) {
        return new Predicate<Entity>() {
            public boolean test(@Nullable Entity entityx) {
                while (entity.isRiding()) {
                    entity = entity.getMount();
                    if (entity == entity) {
                        return false;
                    }
                }

                return true;
            }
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
                if (!livingEntity.getEquipment(MobEntity.getEquipmentSlot(this.item)).isEmpty()) {
                    return false;
                } else if (livingEntity instanceof MobEntity) {
                    return ((MobEntity)livingEntity).canPickupLoot();
                } else {
                    return livingEntity instanceof ArmorStandEntity ? true : livingEntity instanceof PlayerEntity;
                }
            }
        }
    }
}

