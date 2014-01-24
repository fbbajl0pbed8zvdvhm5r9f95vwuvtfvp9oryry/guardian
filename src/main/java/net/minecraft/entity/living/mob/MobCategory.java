package net.minecraft.entity.living.mob;

import net.minecraft.block.material.Material;
import net.minecraft.entity.living.mob.ambient.AmbientMobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.water.WaterMobEntity;

public enum MobCategory {
    MONSTER(Monster.class, 70, Material.AIR, false, false),
    CREATURE(AnimalEntity.class, 10, Material.AIR, true, true),
    AMBIENT(AmbientMobEntity.class, 15, Material.AIR, true, false),
    WATER_CREATURE(WaterMobEntity.class, 5, Material.WATER, true, false);

    private final Class type;
    private final int cap;
    private final Material spawnableMaterial;
    private final boolean peaceful;
    private final boolean rare;

    MobCategory(Class var3, int var4, Material var5, boolean var6, boolean var7) {
        this.type = var3;
        this.cap = var4;
        this.spawnableMaterial = var5;
        this.peaceful = var6;
        this.rare = var7;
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

    public boolean isRare() {
        return this.rare;
    }
}

