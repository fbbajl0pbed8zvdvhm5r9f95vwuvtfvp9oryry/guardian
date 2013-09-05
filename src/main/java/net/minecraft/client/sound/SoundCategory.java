package net.minecraft.client.sound;

import com.google.common.collect.Maps;
import java.util.Map;

public enum SoundCategory {
    MASTER("master", 0),
    MUSIC("music", 1),
    RECORDS("records", 2),
    WEATHER("weather", 3),
    BLOCKS("blocks", 4),
    MOBS("mobs", 5),
    ANIMALS("animals", 6),
    PLAYERS("players", 7);

    private static final Map BY_NAME = Maps.newHashMap();
    private static final Map BY_ID = Maps.newHashMap();
    private final String name;
    private final int id;

    SoundCategory(String var3, int var4) {
        this.name = var3;
        this.id = var4;
    }

    public String getName() {
        return this.name;
    }

    public int getId() {
        return this.id;
    }

    public static SoundCategory byId(int var0) {
        return (SoundCategory)BY_ID.get(var0);
    }

    static {
        for (SoundCategory var3 : values()) {
            if (BY_NAME.containsKey(var3.getName()) || BY_ID.containsKey(var3.getId())) {
                throw new Error("Clash in Sound Category ID & Name pools! Cannot insert " + var3);
            }

            BY_NAME.put(var3.getName(), var3);
            BY_ID.put(var3.getId(), var3);
        }
    }
}

