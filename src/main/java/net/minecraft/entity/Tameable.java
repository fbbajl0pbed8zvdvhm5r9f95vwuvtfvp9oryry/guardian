package net.minecraft.entity;

import javax.annotation.Nullable;
import net.minecraft.world.World;

public interface Tameable {
    @Nullable
    LazyEntityReference<LivingEntity> getOwnerReference();

    World getWorld();

    @Nullable
    default LivingEntity getOwner() {
        return LazyEntityReference.resolve(this.getOwnerReference(), this.getWorld(), LivingEntity.class);
    }
}

