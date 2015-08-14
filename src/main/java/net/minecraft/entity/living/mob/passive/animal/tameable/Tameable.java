package net.minecraft.entity.living.mob.passive.animal.tameable;

import java.util.UUID;
import net.minecraft.entity.Entity;

public interface Tameable {
    UUID getOwnerUuid();

    Entity getOwner();
}

