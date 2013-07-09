package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.EntityData;

class ZombieEntity__Data implements EntityData {
    public boolean baby;
    public boolean villager;

    private ZombieEntity__Data(ZombieEntity var1, boolean var2, boolean var3) {
        this.zombieEntity = var1;
        this.baby = false;
        this.villager = false;
        this.baby = var2;
        this.villager = var3;
    }
}

