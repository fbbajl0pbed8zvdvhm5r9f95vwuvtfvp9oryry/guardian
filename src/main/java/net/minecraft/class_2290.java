package net.minecraft;

import com.google.common.collect.Maps;
import java.util.Map;

public enum class_2290 {
    ALWAYS("always", 0),
    NEVER("never", 1),
    HIDE_FOR_OTHER_TEAMS("hideForOtherTeams", 2),
    HIDE_FOR_OWN_TEAM("hideForOwnTeam", 3);

    private static Map field_10283 = Maps.newHashMap();
    public final String field_10281;
    public final int field_10282;

    public static String[] method_9365() {
        return field_10283.keySet().toArray(new String[field_10283.size()]);
    }

    public static class_2290 method_9366(String var0) {
        return (class_2290)field_10283.get(var0);
    }

    class_2290(String var3, int var4) {
        this.field_10281 = var3;
        this.field_10282 = var4;
    }

    static {
        for (class_2290 var3 : values()) {
            field_10283.put(var3.field_10281, var3);
        }
    }
}

