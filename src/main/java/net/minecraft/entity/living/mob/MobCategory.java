package net.minecraft.entity.living.mob;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public enum MobCategory {
    MONSTER("monster", 70, false, false),
    CREATURE("creature", 10, true, true),
    AMBIENT("ambient", 15, true, false),
    WATER_CREATURE("water_creature", 15, true, false),
    MISC("misc", 15, true, false);

    private static final Map<String, MobCategory> f_36189324 = Arrays.stream(values())
        .collect(Collectors.toMap(MobCategory::m_12307915, mobCategory -> (MobCategory)mobCategory));
    private final int cap;
    private final boolean peaceful;
    private final boolean rare;
    private final String f_66017383;

    MobCategory(String string, int i, boolean bl, boolean bl2) {
        this.f_66017383 = string;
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
}

