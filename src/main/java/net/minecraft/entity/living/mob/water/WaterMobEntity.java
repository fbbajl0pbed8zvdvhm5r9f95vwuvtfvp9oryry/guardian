package net.minecraft.entity.living.mob.water;

import net.minecraft.block.material.Material;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public abstract class WaterMobEntity extends PathFinderMobEntity implements SpawnableEntity {
    public WaterMobEntity(World var1) {
        super(var1);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean canSpawn() {
        return this.world.isUnobstructed(this.shape);
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    protected boolean canDespawn() {
        return true;
    }

    @Override
    protected int getXpDrop(PlayerEntity var1) {
        return 1 + this.world.random.nextInt(3);
    }

    @Override
    public void baseTick() {
        int var1 = this.getBreath();
        super.baseTick();
        if (this.isAlive() && !this.isSubmergedIn(Material.WATER)) {
            this.setBreath(--var1);
            if (this.getBreath() == -20) {
                this.setBreath(0);
                this.takeDamage(DamageSource.DROWN, 2.0F);
            }
        } else {
            this.setBreath(300);
        }
    }
}

