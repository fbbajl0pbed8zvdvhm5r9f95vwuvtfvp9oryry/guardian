package net.minecraft.entity.mob;

import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.world.World;

public class class_956 extends MobEntity {
    protected int field_3734 = 100;

    public class_956(World var1) {
        super(var1);
    }

    @Override
    public int method_2599() {
        return this.field_3734;
    }

    public boolean method_2896(EnderDragonPart var1, DamageSource var2, int var3) {
        return this.damage(var2, var3);
    }

    @Override
    public boolean damage(DamageSource var1, int var2) {
        return false;
    }

    protected boolean method_2897(DamageSource var1, int var2) {
        return super.damage(var1, var2);
    }
}

