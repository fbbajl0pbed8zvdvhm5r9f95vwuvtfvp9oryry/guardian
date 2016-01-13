package net.minecraft.sound;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Set;

public enum SoundCategory {
    MASTER("master"),
    MUSIC("music"),
    RECORDS("record"),
    WEATHER("weather"),
    BLOCKS("block"),
    MOBS("hostile"),
    ANIMALS("neutral"),
    PLAYERS("player"),
    AMBIENT("ambient"),
    VOICE("voice");

    private static final Map<String, SoundCategory> BY_NAME = Maps.newHashMap();
    private final String name;

    SoundCategory(String string) {
        this.name = string;
    }

    public String getName() {
        return this.name;
    }

    public static SoundCategory byName(String string) {
        return BY_NAME.get(string);
    }

    public static Set<String> getNames() {
        return BY_NAME.keySet();
    }

    static {
        for (SoundCategory soundCategory : values()) {
            if (BY_NAME.containsKey(soundCategory.getName())) {
                throw new Error("Clash in Sound Category name pools! Cannot insert " + soundCategory);
            }

            BY_NAME.put(soundCategory.getName(), soundCategory);
        }
    }
}

