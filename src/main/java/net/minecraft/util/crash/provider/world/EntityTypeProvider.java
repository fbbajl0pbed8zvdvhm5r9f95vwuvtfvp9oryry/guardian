package net.minecraft.util.crash.provider.world;

import java.util.concurrent.Callable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;

class EntityTypeProvider implements Callable {
    EntityTypeProvider(Entity var1) {
        this.entity = var1;
    }

    public String call() {
        return EntityType.getEntityName(this.entity) + " (" + this.entity.getClass().getCanonicalName() + ")";
    }
}

