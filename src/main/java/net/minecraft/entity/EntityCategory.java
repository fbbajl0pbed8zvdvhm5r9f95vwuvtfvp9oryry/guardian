package net.minecraft.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.passive.AnimalEntity;

public enum EntityCategory {
    MONSTER(Monster.class, 70, Material.AIR, false),
    CREATURE(AnimalEntity.class, 15, Material.AIR, true),
    WATER_CREATURE(WaterCreatureEntity.class, 5, Material.WATER, true);

    private final Class clazz;
    private final int spawnCap;
    private final Material material;
    private final boolean hostile;

    EntityCategory(Class var3, int var4, Material var5, boolean var6) {
        this.clazz = var3;
        this.spawnCap = var4;
        this.material = var5;
        this.hostile = var6;
    }

    public Class getCategoryClass() {
        return this.clazz;
    }

    public int getSpawnCap() {
        return this.spawnCap;
    }

    public Material getMaterial() {
        return this.material;
    }

    public boolean isHostile() {
        return this.hostile;
    }
}

