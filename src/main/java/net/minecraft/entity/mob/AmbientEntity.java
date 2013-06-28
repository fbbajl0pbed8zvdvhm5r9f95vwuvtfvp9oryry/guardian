package net.minecraft.entity.mob;

import net.minecraft.entity.EntityCategoryProvider;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.World;

public abstract class AmbientEntity extends MobEntity implements EntityCategoryProvider {
    public AmbientEntity(World var1) {
        super(var1);
    }

    @Override
    public boolean isTameable() {
        return false;
    }

    @Override
    protected boolean method_2537(PlayerEntity var1) {
        return false;
    }
}

