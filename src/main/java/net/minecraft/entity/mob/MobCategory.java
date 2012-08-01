package net.minecraft.entity.mob;

import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.monster.Monster;
import net.minecraft.entity.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.mob.water.WaterMobEntity;

public enum MobCategory {
    MONSTER(Monster.class, 70, Material.AIR, false),
    CREATURE(AnimalEntity.class, 15, Material.AIR, true),
    WATER_CREATURE(WaterMobEntity.class, 5, Material.WATER, true);

    private final Class type;
    private final int cap;
    private final Material spawnableMaterial;
    private final boolean peaceful;

    MobCategory(Class var3, int var4, Material var5, boolean var6) {
        this.type = var3;
        this.cap = var4;
        this.spawnableMaterial = var5;
        this.peaceful = var6;
    }

    public Class getType() {
        return this.type;
    }

    public int getCap() {
        return this.cap;
    }

    public Material getSpawnableMaterial() {
        return this.spawnableMaterial;
    }

    public boolean isPeaceful() {
        return this.peaceful;
    }
}

