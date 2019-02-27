package net.minecraft.entity.projectile;

import com.google.common.collect.ImmutableSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.ArrowItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public final class ProjectileUtils {
    public static HitResult m_95380894(Entity entity, boolean bl, boolean bl2, @Nullable Entity entity2, C_17247191.C_72602206 c_72602206) {
        return getHitResult(
            entity,
            bl,
            bl2,
            entity2,
            c_72602206,
            true,
            entity2x -> !entity2x.isSpectator() && entity2x.hasCollision() && (bl2 || !entity2x.is(entity2)) && !entity2x.noClip,
            entity.getShape().m_78709828(entity.m_94091929()).expand(1.0)
        );
    }

    public static HitResult m_00548717(Entity entity, Box box, Predicate<Entity> predicate, C_17247191.C_72602206 c_72602206, boolean bl) {
        return getHitResult(entity, bl, false, null, c_72602206, false, predicate, box);
    }

    @Nullable
    public static EntityHitResult m_79344098(World world, Entity entity, Vec3d vec3d, Vec3d vec3d2, Box box, Predicate<Entity> predicate) {
        return m_48257177(world, entity, vec3d, vec3d2, box, predicate, Double.MAX_VALUE);
    }

    private static HitResult getHitResult(
        Entity entity, boolean bl, boolean bl2, @Nullable Entity entity2, C_17247191.C_72602206 c_72602206, boolean bl3, Predicate<Entity> predicate, Box box
    ) {
        double d = entity.x;
        double e = entity.y;
        double f = entity.z;
        Vec3d vec3d = entity.m_94091929();
        World world = entity.world;
        Vec3d vec3d2 = new Vec3d(d, e, f);
        if (bl3 && !world.hasNoCollisions(entity, entity.getShape(), !bl2 && entity2 != null ? asSet(entity2) : ImmutableSet.of())) {
            return new BlockHitResult(vec3d2, Direction.getNearest(vec3d.x, vec3d.y, vec3d.z), new BlockPos(entity), false);
        }

        Vec3d vec3d3 = vec3d2.add(vec3d);
        HitResult hitResult = world.m_67280428(new C_17247191(vec3d2, vec3d3, c_72602206, C_17247191.C_33598565.NONE, entity));
        if (bl) {
            if (hitResult.getType() != HitResult.Type.MISS) {
                vec3d3 = hitResult.getFacePos();
            }

            HitResult hitResult2 = m_79344098(world, entity, vec3d2, vec3d3, box, predicate);
            if (hitResult2 != null) {
                hitResult = hitResult2;
            }
        }

        return hitResult;
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public static EntityHitResult m_12875869(Entity entity, Vec3d vec3d, Vec3d vec3d2, Box box, Predicate<Entity> predicate, double d) {
        World world = entity.world;
        double e = d;
        Entity entity2 = null;
        Vec3d vec3d3 = null;

        for (Entity entity3 : world.getEntities(entity, box, predicate)) {
            Box box2 = entity3.getShape().expand(entity3.getPickRadius());
            Optional<Vec3d> optional = box2.clip(vec3d, vec3d2);
            if (box2.contains(vec3d)) {
                if (e >= 0.0) {
                    entity2 = entity3;
                    vec3d3 = optional.orElse(vec3d);
                    e = 0.0;
                }
            } else if (optional.isPresent()) {
                Vec3d vec3d4 = optional.get();
                double f = vec3d.squaredDistanceTo(vec3d4);
                if (f < e || e == 0.0) {
                    if (entity3.getVehicle() == entity.getVehicle()) {
                        if (e == 0.0) {
                            entity2 = entity3;
                            vec3d3 = vec3d4;
                        }
                    } else {
                        entity2 = entity3;
                        vec3d3 = vec3d4;
                        e = f;
                    }
                }
            }
        }

        return entity2 == null ? null : new EntityHitResult(entity2, vec3d3);
    }

    @Nullable
    public static EntityHitResult m_48257177(World world, Entity entity, Vec3d vec3d, Vec3d vec3d2, Box box, Predicate<Entity> predicate, double d) {
        double e = d;
        Entity entity2 = null;

        for (Entity entity3 : world.getEntities(entity, box, predicate)) {
            Box box2 = entity3.getShape().expand(0.3F);
            Optional<Vec3d> optional = box2.clip(vec3d, vec3d2);
            if (optional.isPresent()) {
                double f = vec3d.squaredDistanceTo(optional.get());
                if (f < e) {
                    entity2 = entity3;
                    e = f;
                }
            }
        }

        return entity2 == null ? null : new EntityHitResult(entity2);
    }

    private static Set<Entity> asSet(Entity entity) {
        Entity entity2 = entity.getMount();
        return entity2 != null ? ImmutableSet.of(entity, entity2) : ImmutableSet.of(entity);
    }

    public static final void rotateTowardsMovement(Entity entity, float f) {
        Vec3d vec3d = entity.m_94091929();
        float g = MathHelper.sqrt(Entity.m_23572928(vec3d));
        entity.yaw = (float)(MathHelper.fastAtan2(vec3d.z, vec3d.x) * 180.0F / (float)Math.PI) + 90.0F;
        entity.pitch = (float)(MathHelper.fastAtan2(g, vec3d.y) * 180.0F / (float)Math.PI) - 90.0F;

        while (entity.pitch - entity.lastPitch < -180.0F) {
            entity.lastPitch -= 360.0F;
        }

        while (entity.pitch - entity.lastPitch >= 180.0F) {
            entity.lastPitch += 360.0F;
        }

        while (entity.yaw - entity.lastYaw < -180.0F) {
            entity.lastYaw -= 360.0F;
        }

        while (entity.yaw - entity.lastYaw >= 180.0F) {
            entity.lastYaw += 360.0F;
        }

        entity.pitch = MathHelper.m_59757993(f, entity.lastPitch, entity.pitch);
        entity.yaw = MathHelper.m_59757993(f, entity.lastYaw, entity.yaw);
    }

    public static InteractionHand m_40931483(LivingEntity livingEntity, Item item) {
        return livingEntity.getItemInMainHand().getItem() == item ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
    }

    public static AbstractArrowEntity m_26598141(LivingEntity livingEntity, ItemStack itemStack, float f) {
        ArrowItem arrowItem = (ArrowItem)(itemStack.getItem() instanceof ArrowItem ? itemStack.getItem() : Items.ARROW);
        AbstractArrowEntity abstractArrowEntity = arrowItem.asEntity(livingEntity.world, itemStack, livingEntity);
        if (itemStack.getItem() == Items.SPECTRAL_ARROW) {
            abstractArrowEntity.applyEnchantmentEffects(livingEntity, f);
            return abstractArrowEntity;
        }

        if (itemStack.getItem() == Items.TIPPED_ARROW && abstractArrowEntity instanceof ArrowEntity) {
            ((ArrowEntity)abstractArrowEntity).setEffects(itemStack);
        }

        return abstractArrowEntity;
    }
}

