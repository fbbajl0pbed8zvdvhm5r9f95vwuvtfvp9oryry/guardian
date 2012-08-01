package net.minecraft.entity.boss.dragon;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.class_956;
import net.minecraft.nbt.NbtCompound;

public class EnderDragonPart extends Entity {
    public final class_956 field_3735;
    public final String name;

    public EnderDragonPart(class_956 var1, String var2, float var3, float var4) {
        super(var1.world);
        this.setBounds(var3, var4);
        this.field_3735 = var1;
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
    public boolean damage(DamageSource var1, int var2) {
        return this.field_3735.method_2896(this, var1, var2);
    }

    @Override
    public boolean isPartOf(Entity var1) {
        return this == var1 || this.field_3735 == var1;
    }
}

