package net.minecraft.world.entity.projectile;

import java.util.Optional;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ProjectileUtil {
    public static HitResult getHitResult(Entity projectile, Predicate<Entity> filter) {
        Vec3 vec3 = projectile.getDeltaMovement();
        Level level = projectile.level;
        Vec3 vec32 = projectile.position();
        Vec3 vec33 = vec32.add(vec3);
        HitResult hitResult = level.clip(new ClipContext(vec32, vec33, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile));
        if (hitResult.getType() != HitResult.Type.MISS) {
            vec33 = hitResult.getLocation();
        }

        HitResult hitResult2 = getEntityHitResult(
            level, projectile, vec32, vec33, projectile.getBoundingBox().expandTowards(projectile.getDeltaMovement()).inflate(1.0), filter
        );
        if (hitResult2 != null) {
            hitResult = hitResult2;
        }

        return hitResult;
    }

    /**
     * Gets the EntityRayTraceResult representing the entity hit
     */
    @Nullable
    @Environment(EnvType.CLIENT)
    public static EntityHitResult getEntityHitResult(Entity shooter, Vec3 startVec, Vec3 endVec, AABB boundingBox, Predicate<Entity> filter, double distance) {
        Level level = shooter.level;
        double d = distance;
        Entity entity = null;
        Vec3 vec3 = null;

        for (Entity entity2 : level.getEntities(shooter, boundingBox, filter)) {
            AABB aABB = entity2.getBoundingBox().inflate(entity2.getPickRadius());
            Optional<Vec3> optional = aABB.clip(startVec, endVec);
            if (aABB.contains(startVec)) {
                if (d >= 0.0) {
                    entity = entity2;
                    vec3 = optional.orElse(startVec);
                    d = 0.0;
                }
            } else if (optional.isPresent()) {
                Vec3 vec32 = optional.get();
                double e = startVec.distanceToSqr(vec32);
                if (e < d || d == 0.0) {
                    if (entity2.getRootVehicle() == shooter.getRootVehicle()) {
                        if (d == 0.0) {
                            entity = entity2;
                            vec3 = vec32;
                        }
                    } else {
                        entity = entity2;
                        vec3 = vec32;
                        d = e;
                    }
                }
            }
        }

        return entity == null ? null : new EntityHitResult(entity, vec3);
    }

    @Nullable
    public static EntityHitResult getEntityHitResult(Level level, Entity entity, Vec3 vec3, Vec3 vec32, AABB aABB, Predicate<Entity> predicate) {
        double d = Double.MAX_VALUE;
        Entity entity2 = null;

        for (Entity entity3 : level.getEntities(entity, aABB, predicate)) {
            AABB aABB2 = entity3.getBoundingBox().inflate(0.3F);
            Optional<Vec3> optional = aABB2.clip(vec3, vec32);
            if (optional.isPresent()) {
                double e = vec3.distanceToSqr(optional.get());
                if (e < d) {
                    entity2 = entity3;
                    d = e;
                }
            }
        }

        return entity2 == null ? null : new EntityHitResult(entity2);
    }

    public static final void rotateTowardsMovement(Entity projectile, float rotationSpeed) {
        Vec3 vec3 = projectile.getDeltaMovement();
        if (vec3.lengthSqr() != 0.0) {
            float f = Mth.sqrt(Entity.getHorizontalDistanceSqr(vec3));
            projectile.yRot = (float)(Mth.atan2(vec3.z, vec3.x) * 180.0F / (float)Math.PI) + 90.0F;
            projectile.xRot = (float)(Mth.atan2(f, vec3.y) * 180.0F / (float)Math.PI) - 90.0F;

            while (projectile.xRot - projectile.xRotO < -180.0F) {
                projectile.xRotO -= 360.0F;
            }

            while (projectile.xRot - projectile.xRotO >= 180.0F) {
                projectile.xRotO += 360.0F;
            }

            while (projectile.yRot - projectile.yRotO < -180.0F) {
                projectile.yRotO -= 360.0F;
            }

            while (projectile.yRot - projectile.yRotO >= 180.0F) {
                projectile.yRotO += 360.0F;
            }

            projectile.xRot = Mth.lerp(rotationSpeed, projectile.xRotO, projectile.xRot);
            projectile.yRot = Mth.lerp(rotationSpeed, projectile.yRotO, projectile.yRot);
        }
    }

    public static InteractionHand getWeaponHoldingHand(LivingEntity shooter, Item weapon) {
        return shooter.getMainHandItem().getItem() == weapon ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    public static AbstractArrow getMobArrow(LivingEntity shooter, ItemStack arrowStack, float velocity) {
        ArrowItem arrowItem = (ArrowItem)(arrowStack.getItem() instanceof ArrowItem ? arrowStack.getItem() : Items.ARROW);
        AbstractArrow abstractArrow = arrowItem.createArrow(shooter.level, arrowStack, shooter);
        abstractArrow.setEnchantmentEffectsFromEntity(shooter, velocity);
        if (arrowStack.getItem() == Items.TIPPED_ARROW && abstractArrow instanceof Arrow) {
            ((Arrow)abstractArrow).setEffectsFromItem(arrowStack);
        }

        return abstractArrow;
    }
}

