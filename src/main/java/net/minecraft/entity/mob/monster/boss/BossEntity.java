package net.minecraft.entity.mob.monster.boss;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.world.World;

public class BossEntity extends MobEntity {
    protected int maxHealth = 100;

    public BossEntity(World var1) {
        super(var1);
    }

    @Override
    public int getMaxHealth() {
        return this.maxHealth;
    }

    public boolean takeDamage(EnderDragonPart var1, DamageSource var2, int var3) {
        return this.takeDamage(var2, var3);
    }

    @Override
    public boolean takeDamage(DamageSource var1, int var2) {
        return false;
    }

    protected boolean doTakeDamage(DamageSource var1, int var2) {
        return super.takeDamage(var1, var2);
    }
}

