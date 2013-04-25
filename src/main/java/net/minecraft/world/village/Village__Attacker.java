package net.minecraft.world.village;

import net.minecraft.entity.living.LivingEntity;

class Village__Attacker {
    public LivingEntity attacker;
    public int lastUpdateTick;

    Village__Attacker(Village var1, LivingEntity var2, int var3) {
        this.village = var1;
        this.attacker = var2;
        this.lastUpdateTick = var3;
    }
}

