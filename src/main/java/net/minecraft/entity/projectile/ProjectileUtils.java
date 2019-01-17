package net.minecraft.entity.projectile;

import com.google.common.collect.ImmutableSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.unmapped.C_17247191;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public final class ProjectileUtils {
    public static HitResult getHitResult(Entity entity, boolean bl, boolean bl2, @Nullable Entity entity2) {
        double d = entity.x;
        double e = entity.y;
        double f = entity.z;
        double g = entity.velocityX;
        double h = entity.velocityY;
        double i = entity.velocityZ;
        World world = entity.world;
        Vec3d vec3d = new Vec3d(d, e, f);
        if (!world.hasNoCollisions(entity, entity.getShape(), !bl2 && entity2 != null ? asSet(entity2) : ImmutableSet.of())) {
            return new BlockHitResult(vec3d, Direction.getNearest(g, h, i), new BlockPos(entity), false);
        }

        Vec3d vec3d2 = new Vec3d(d + g, e + h, f + i);
        HitResult hitResult = world.m_67280428(new C_17247191(vec3d, vec3d2, C_17247191.C_72602206.COLLIDER, C_17247191.C_33598565.NONE, entity));
        if (bl) {
            if (hitResult.getType() != HitResult.Type.MISS) {
                vec3d2 = hitResult.getFacePos();
            }

            Entity entity3 = null;
            List<Entity> list = world.getEntities(entity, entity.getShape().expanded(g, h, i).expand(1.0));
            double j = 0.0;

            for (int k = 0; k < list.size(); k++) {
                Entity entity4 = list.get(k);
                if (entity4.hasCollision() && (bl2 || !entity4.is(entity2)) && !entity4.noClip) {
                    Box box = entity4.getShape().expand(0.3F);
                    Optional<Vec3d> optional = box.clip(vec3d, vec3d2);
                    if (optional.isPresent()) {
                        double l = vec3d.squaredDistanceTo(optional.get());
                        if (l < j || j == 0.0) {
                            entity3 = entity4;
                            j = l;
                        }
                    }
                }
            }

            if (entity3 != null) {
                hitResult = new EntityHitResult(entity3);
            }
        }

        return hitResult;
    }

    private static Set<Entity> asSet(Entity entity) {
        Entity entity2 = entity.getMount();
        return entity2 != null ? ImmutableSet.of(entity, entity2) : ImmutableSet.of(entity);
    }

    public static final void rotateTowardsMovement(Entity entity, float f) {
        double d = entity.velocityX;
        double e = entity.velocityY;
        double g = entity.velocityZ;
        float h = MathHelper.sqrt(d * d + g * g);
        entity.yaw = (float)(MathHelper.fastAtan2(g, d) * 180.0F / (float)Math.PI) + 90.0F;
        entity.pitch = (float)(MathHelper.fastAtan2(h, e) * 180.0F / (float)Math.PI) - 90.0F;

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
}

