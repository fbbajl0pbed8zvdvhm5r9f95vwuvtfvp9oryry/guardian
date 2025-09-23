package net.minecraft.util;

import javax.annotation.Nullable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public interface HeldItemContext {
    World getEntityWorld();

    Vec3d getEntityPos();

    float getBodyYaw();

    @Nullable
    default LivingEntity getEntity() {
        return null;
    }

    static HeldItemContext method_73190(HeldItemContext heldItemContext, Vec3d vec3d) {
        return new HeldItemContext.class_11726(heldItemContext, vec3d);
    }

    record class_11726(HeldItemContext owner, Vec3d offset) implements HeldItemContext {
        @Override
        public World getEntityWorld() {
            return this.owner.getEntityWorld();
        }

        @Override
        public Vec3d getEntityPos() {
            return this.owner.getEntityPos().add(this.offset);
        }

        @Override
        public float getBodyYaw() {
            return this.owner.getBodyYaw();
        }

        @Nullable
        @Override
        public LivingEntity getEntity() {
            return this.owner.getEntity();
        }
    }
}

