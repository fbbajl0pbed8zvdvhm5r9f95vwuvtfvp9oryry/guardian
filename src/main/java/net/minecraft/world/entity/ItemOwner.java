package net.minecraft.world.entity;

import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public interface ItemOwner {
    Level level();

    Vec3 position();

    float getVisualRotationYInDegrees();

    @Nullable
    default LivingEntity asLivingEntity() {
        return null;
    }

    static ItemOwner custom(Vec3 vec3, Direction direction, Level level) {
        return new ItemOwner.CustomOwner(vec3, Direction.getYRot(direction), level);
    }

    record CustomOwner(Vec3 position, float getVisualRotationYInDegrees, Level level) implements ItemOwner {
    }
}

