package net.minecraft.util;

import javax.annotation.Nullable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public interface EntityPos {
    World getWorld();

    Vec3d getPos();

    float getBodyYaw();

    @Nullable
    default LivingEntity getEntity() {
        return null;
    }

    static EntityPos of(Vec3d pos, Direction facing, World world) {
        return new EntityPos.Simple(pos, Direction.getHorizontalDegreesOrThrow(facing), world);
    }

    record Simple(Vec3d getPos, float getBodyYaw, World getWorld) implements EntityPos {
    }
}

