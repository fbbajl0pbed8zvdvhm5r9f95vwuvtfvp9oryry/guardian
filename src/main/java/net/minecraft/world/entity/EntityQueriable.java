package net.minecraft.world.entity;

import java.util.UUID;
import javax.annotation.Nullable;

public interface EntityQueriable<IdentifiedType extends UniquelyIdentifiable> {
    @Nullable
    IdentifiedType getEntity(UUID uuid);
}

