package net.minecraft.entity.living.mob.monster.boss;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;

public class EnderDragonPart extends Entity {
    public final EnderDragon dragon;
    public final String name;

    public EnderDragonPart(EnderDragon var1, String var2, float var3, float var4) {
        super(var1.getWorld());
        this.setSize(var3, var4);
        this.dragon = var1;
        this.name = var2;
    }

    @Override
    protected void registerSyncedData() {
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
    }

    @Override
    public boolean hasCollision() {
        return true;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        return this.isInvulnerable(var1) ? false : this.dragon.takeDamage(this, var1, var2);
    }

    @Override
    public boolean is(Entity var1) {
        return this == var1 || this.dragon == var1;
    }
}

