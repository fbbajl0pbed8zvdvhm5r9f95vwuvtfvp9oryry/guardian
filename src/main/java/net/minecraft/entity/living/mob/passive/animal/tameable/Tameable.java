package net.minecraft.entity.living.mob.passive.animal.tameable;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;

public interface Tameable {
    @Nullable
    UUID getOwnerUuid();

    @Nullable
    Entity getOwner();
}

