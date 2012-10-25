package net.minecraft.entity.mob;

import net.minecraft.entity.EntityCategoryProvider;
import net.minecraft.world.World;

public abstract class AmbientEntity extends MobEntity implements EntityCategoryProvider {
    public AmbientEntity(World var1) {
        super(var1);
    }
}

