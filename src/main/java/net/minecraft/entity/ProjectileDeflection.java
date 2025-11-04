package net.minecraft.entity;

import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import org.jspecify.annotations.Nullable;

@FunctionalInterface
public interface ProjectileDeflection {
    ProjectileDeflection NONE = (projectile, hitEntity, random) -> {};
    ProjectileDeflection SIMPLE = (projectile, hitEntity, random) -> {
        float f = 170.0F + random.nextFloat() * 20.0F;
        projectile.setVelocity(projectile.getVelocity().multiply(-0.5));
        projectile.setYaw(projectile.getYaw() + f);
        projectile.lastYaw += f;
        projectile.field_64356 = true;
    };
    ProjectileDeflection REDIRECTED = (projectile, hitEntity, random) -> {
        if (hitEntity != null) {
            Vec3d vec3d = hitEntity.getRotationVector();
            projectile.setVelocity(vec3d);
            projectile.field_64356 = true;
        }
    };
    ProjectileDeflection TRANSFER_VELOCITY_DIRECTION = (projectile, hitEntity, random) -> {
        if (hitEntity != null) {
            Vec3d vec3d = hitEntity.getVelocity().normalize();
            projectile.setVelocity(vec3d);
            projectile.field_64356 = true;
        }
    };

    void deflect(ProjectileEntity projectile, @Nullable Entity hitEntity, Random random);
}

