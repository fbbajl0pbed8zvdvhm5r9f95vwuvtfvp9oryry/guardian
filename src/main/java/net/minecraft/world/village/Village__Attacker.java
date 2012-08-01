package net.minecraft.world.village;

import net.minecraft.entity.mob.MobEntity;

class Village__Attacker {
    public MobEntity attacker;
    public int lastUpdateTick;

    Village__Attacker(Village var1, MobEntity var2, int var3) {
        this.village = var1;
        this.attacker = var2;
        this.lastUpdateTick = var3;
    }
}

