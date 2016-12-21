package net.minecraft.entity.predicate;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.AbstractTeam;

public final class EntityPredicate {
    /**
     * Tests if an entity is valid.
     * 
     * <p>An entity is valid when the entity is alive.
     * 
     * @see net.minecraft.entity.Entity#isAlive()
     */
    public static final Predicate<Entity> VALID_ENTITY = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity.isAlive();
        }
    };
    /**
     * Tests if an entity is not mounted.
     * 
     * <p>An entity is not mounted when:
     * 
     * <ul><li>The entity is alive
     * <li>The entity has no passengers
     * <li>The entity is not in a vehicle
     * </ul>
     */
    public static final Predicate<Entity> NOT_MOUNTED = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity.isAlive() && !entity.hasPassengers() && !entity.hasMount();
        }
    };
    /**
     * Tests if an entity has a valid inventory.
     * 
     * <p>An entity has a valid inventory when:
     * 
     * <ul><li>The entity is alive
     * <li>The entity implements {@link net.minecraft.inventory.Inventory}
     * </ul>
     * 
     * @see net.minecraft.entity.vehicle.StorageMinecartEntity
     */
    public static final Predicate<Entity> VALID_INVENTORY = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return entity instanceof Inventory && entity.isAlive();
        }
    };
    public static final Predicate<Entity> EXCEPT_CREATIVE_OR_SPECTATOR = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return !(entity instanceof PlayerEntity) || !((PlayerEntity)entity).isSpectator() && !((PlayerEntity)entity).isCreative();
        }
    };
    public static final Predicate<Entity> EXCEPT_SPECTATOR = new Predicate<Entity>() {
        public boolean apply(@Nullable Entity entity) {
            return !(entity instanceof PlayerEntity) || !((PlayerEntity)entity).isSpectator();
        }
    };

    public static <T extends Entity> Predicate<T> method_13024(final double d, final double e, final double f, double g) {
        final double h = g * g;
        return new Predicate<T>() {
            public boolean apply(@Nullable T entity) {
                return entity != null && entity.squaredDistanceTo(d, e, f) <= h;
            }
        };
    }

    public static <T extends Entity> Predicate<T> method_13025(final Entity entity) {
        final AbstractTeam abstractTeam = entity.getScoreboardTeam();
        final AbstractTeam.CollisionRule collisionRule = abstractTeam == null ? AbstractTeam.CollisionRule.ALWAYS : abstractTeam.method_12129();
        return collisionRule == AbstractTeam.CollisionRule.NEVER
            ? Predicates.alwaysFalse()
            : Predicates.and(
                EXCEPT_SPECTATOR,
                new Predicate<Entity>() {
                    public boolean apply(@Nullable Entity entityx) {
                        if (!entity.isPushable()) {
                            return false;
                        }

                        if (!entity.world.isClient || entity instanceof PlayerEntity && ((PlayerEntity)entity).isMainPlayer()) {
                            AbstractTeam abstractTeamx = entity.getScoreboardTeam();
                            AbstractTeam.CollisionRule collisionRulex = abstractTeamx == null
                                ? AbstractTeam.CollisionRule.ALWAYS
                                : abstractTeamx.method_12129();
                            if (collisionRulex == AbstractTeam.CollisionRule.NEVER) {
                                return false;
                            }

                            boolean bl = abstractTeam != null && abstractTeam.isEqual(abstractTeamx);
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

    public static Predicate<Entity> method_13945(final Entity entity) {
        return new Predicate<Entity>() {
            public boolean apply(@Nullable Entity entityx) {
                while (entity.hasMount()) {
                    entity = entity.getVehicle();
                    if (entity == entity) {
                        return false;
                    }
                }

                return true;
            }
        };
    }

    public static class Armored implements Predicate<Entity> {
        private final ItemStack stack;

        public Armored(ItemStack itemStack) {
            this.stack = itemStack;
        }

        public boolean apply(@Nullable Entity entity) {
            if (!entity.isAlive()) {
                return false;
            } else if (!(entity instanceof LivingEntity)) {
                return false;
            } else {
                LivingEntity livingEntity = (LivingEntity)entity;
                if (!livingEntity.getStack(MobEntity.method_13083(this.stack)).isEmpty()) {
                    return false;
                } else if (livingEntity instanceof MobEntity) {
                    return ((MobEntity)livingEntity).canPickUpLoot();
                } else {
                    return livingEntity instanceof ArmorStandEntity ? true : livingEntity instanceof PlayerEntity;
                }
            }
        }
    }
}

