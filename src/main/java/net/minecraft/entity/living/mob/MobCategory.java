package net.minecraft.entity.living.mob;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.living.mob.ambient.AmbientMobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.passive.animal.AnimalEntity;
import net.minecraft.entity.living.mob.water.WaterMobEntity;

public enum MobCategory {
    MONSTER("monster", Monster.class, 70, false, false),
    CREATURE("creature", AnimalEntity.class, 10, true, true),
    AMBIENT("ambient", AmbientMobEntity.class, 15, true, false),
    WATER_CREATURE("water_creature", WaterMobEntity.class, 15, true, false);

    private static final Map<String, MobCategory> f_36189324 = Arrays.stream(values())
        .collect(Collectors.toMap(MobCategory::m_12307915, mobCategory -> (MobCategory)mobCategory));
    private final Class<? extends SpawnableEntity> type;
    private final int cap;
    private final boolean peaceful;
    private final boolean rare;
    private final String f_66017383;

    MobCategory(String string, Class<? extends SpawnableEntity> class_, int i, boolean bl, boolean bl2) {
        this.f_66017383 = string;
        this.type = class_;
        this.cap = i;
        this.peaceful = bl;
        this.rare = bl2;
    }

    public String m_12307915() {
        return this.f_66017383;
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

    public static MobCategory m_69082814(Entity entity) {
        for (MobCategory mobCategory : values()) {
            if (mobCategory.type.isAssignableFrom(entity.getClass())) {
                return mobCategory;
            }
        }

        return MONSTER;
    }
}

