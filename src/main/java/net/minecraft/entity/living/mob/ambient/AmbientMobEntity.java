package net.minecraft.entity.living.mob.ambient;

import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public abstract class AmbientMobEntity extends MobEntity implements SpawnableEntity {
    public AmbientMobEntity(World var1) {
        super(var1);
    }

    @Override
    public boolean isTameable() {
        return false;
    }

    @Override
    protected boolean interactMob(PlayerEntity var1) {
        return false;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.ANIMALS;
    }
}

