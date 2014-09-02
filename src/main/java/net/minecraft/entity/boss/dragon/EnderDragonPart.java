package net.minecraft.entity.boss.dragon;

import net.minecraft.entity.Entity;
import net.minecraft.entity.MultipartEntityProvider;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.nbt.NbtCompound;

public class EnderDragonPart extends Entity {
    public final MultipartEntityProvider owner;
    public final String name;

    public EnderDragonPart(MultipartEntityProvider var1, String var2, float var3, float var4) {
        super(var1.getServerWorld());
        this.setBounds(var3, var4);
        this.owner = var1;
        this.name = var2;
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
    }

    @Override
    public boolean collides() {
        return true;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        return this.isInvulnerableTo(var1) ? false : this.owner.setAngry(this, var1, var2);
    }

    @Override
    public boolean isPartOf(Entity var1) {
        return this == var1 || this.owner == var1;
    }
}

