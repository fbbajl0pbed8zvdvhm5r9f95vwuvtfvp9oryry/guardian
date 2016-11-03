package net.minecraft.entity;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import javax.annotation.Nullable;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.team.AbstractTeam;

public final class EntityFilter {
    public static final Predicate<Entity> ALIVE = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity.isAlive();
        }
    };
    public static final Predicate<Entity> NOT_RIDING = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity.isAlive() && !entity.hasPassengers() && !entity.isRiding();
        }
    };
    public static final Predicate<Entity> INVENTORY = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity instanceof Inventory && entity.isAlive();
        }
    };
    public static final Predicate<Entity> NOT_SPECTATOR_NOT_CREATIVE = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return !(entity instanceof PlayerEntity) || !((PlayerEntity)entity).isSpectator() && !((PlayerEntity)entity).isCreative();
        }
    };
    public static final Predicate<Entity> NOT_SPECTATOR = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return !(entity instanceof PlayerEntity) || !((PlayerEntity)entity).isSpectator();
        }
    };

    public static <T extends Entity> Predicate<T> withinRange(final double d, final double e, final double f, double g) {
        final double h = g * g;
        return new Predicate<T>() {
            public boolean apply(@Nullable T entity) {
                return entity != null && entity.squaredDistanceTo(d, e, f) <= h;
            }
        };
    }

    public static <T extends Entity> Predicate<T> canBePushedBy(final Entity entity) {
        final AbstractTeam abstractTeam = entity.getTeam();
        final AbstractTeam.CollisionRule collisionRule = abstractTeam == null ? AbstractTeam.CollisionRule.ALWAYS : abstractTeam.getCollisionRule();
        return collisionRule == AbstractTeam.CollisionRule.NEVER
            ? Predicates.alwaysFalse()
            : Predicates.and(
                NOT_SPECTATOR,
                new Predicate<Entity>() {
                    public boolean apply(@Nullable Entity entityx) {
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
            public boolean apply(@Nullable Entity entityx) {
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

        public boolean apply(@Nullable Entity entity) {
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

