package net.minecraft.client.sound;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum SoundCategory {
    MASTER("master", 0),
    MUSIC("music", 1),
    RECORDS("record", 2),
    WEATHER("weather", 3),
    BLOCKS("block", 4),
    MOBS("hostile", 5),
    ANIMALS("neutral", 6),
    PLAYERS("player", 7),
    AMBIENT("ambient", 8);

    private static final Map NAME_MAP = Maps.newHashMap();
    private static final Map CATEGORY_MAP = Maps.newHashMap();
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

    public static SoundCategory byName(String var0) {
        return (SoundCategory)NAME_MAP.get(var0);
    }

    static {
        for (SoundCategory var3 : values()) {
            if (NAME_MAP.containsKey(var3.getName()) || CATEGORY_MAP.containsKey(var3.getId())) {
                throw new Error("Clash in Sound Category ID & Name pools! Cannot insert " + var3);
            }

            NAME_MAP.put(var3.getName(), var3);
            CATEGORY_MAP.put(var3.getId(), var3);
        }
    }
}

