package net.minecraft.scoreboard.team;

import com.google.common.collect.Maps;
import java.util.Map;

public enum AbstractTeam__Visibility {
    ALWAYS("always", 0),
    NEVER("never", 1),
    HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
    HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

    private static Map BY_KEY = Maps.newHashMap();
    public final String key;
    public final int id;

    public static String[] getKeys() {
        return BY_KEY.keySet().toArray(new String[BY_KEY.size()]);
    }

    public static AbstractTeam__Visibility byKey(String var0) {
        return (AbstractTeam__Visibility)BY_KEY.get(var0);
    }

    AbstractTeam__Visibility(String var3, int var4) {
        this.key = var3;
        this.id = var4;
    }

    static {
        for (AbstractTeam__Visibility var3 : values()) {
            BY_KEY.put(var3.key, var3);
        }
    }
}

