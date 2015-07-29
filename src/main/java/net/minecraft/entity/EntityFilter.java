package net.minecraft.entity;

import com.google.common.base.Predicate;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

public final class EntityFilter {
    public static final Predicate<Entity> ALIVE = new Predicate<Entity>() {
        public boolean apply(Entity entity) {
            return entity.isAlive();
        }
    };
    public static final Predicate<Entity> NOT_RIDING = new Predicate<Entity>() {
        public boolean apply(Entity entity) {
            return entity.isAlive() && entity.rider == null && entity.vehicle == null;
        }
    };
    public static final Predicate<Entity> INVENTORY = new Predicate<Entity>() {
        public boolean apply(Entity entity) {
            return entity instanceof Inventory && entity.isAlive();
        }
    };
    public static final Predicate<Entity> NOT_SPECTATOR = new Predicate<Entity>() {
        public boolean apply(Entity entity) {
            return !(entity instanceof PlayerEntity) || !((PlayerEntity)entity).isSpectator();
        }
    };

    public static <T extends Entity> Predicate<T> withinRange(final double d, final double e, final double f, double g) {
        final double h = g * g;
        return new Predicate<T>() {
            public boolean apply(T entity) {
                return entity != null && entity.squaredDistanceTo(d, e, f) <= h;
            }
        };
    }

    public static class CanPickUpItemsFilter implements Predicate<Entity> {
        private final ItemStack item;

        public CanPickUpItemsFilter(ItemStack itemStack) {
            this.item = itemStack;
        }

        public boolean apply(Entity entity) {
            if (!entity.isAlive()) {
                return false;
            } else if (!(entity instanceof LivingEntity)) {
                return false;
            } else {
                LivingEntity livingEntity = (LivingEntity)entity;
                if (livingEntity.getEquipment(MobEntity.getEquipmentSlot(this.item)) != null) {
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

