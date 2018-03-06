package net.minecraft.entity.living.mob;

import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.living.mob.ambient.AmbientMobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.water.WaterMobEntity;

public enum MobCategory {
    MONSTER(Monster.class, 70, false, false),
    CREATURE(AnimalEntity.class, 10, true, true),
    AMBIENT(AmbientMobEntity.class, 15, true, false),
    WATER_CREATURE(WaterMobEntity.class, 15, true, false);

    private final Class<? extends SpawnableEntity> type;
    private final int cap;
    private final boolean peaceful;
    private final boolean rare;

    MobCategory(Class<? extends SpawnableEntity> class_, int i, boolean bl, boolean bl2) {
        this.type = class_;
        this.cap = i;
        this.peaceful = bl;
        this.rare = bl2;
    }

    public Class<? extends SpawnableEntity> getType() {
        return this.type;
    }

    public int getCap() {
        return this.cap;
    }

    public boolean isPeaceful() {
        return this.peaceful;
    }

    public boolean isRare() {
        return this.rare;
    }
}

