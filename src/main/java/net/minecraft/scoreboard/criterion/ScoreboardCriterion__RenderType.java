package net.minecraft.scoreboard.criterion;

import com.google.common.collect.Maps;
import java.util.Map;

public enum ScoreboardCriterion__RenderType {
    INTEGER("integer"),
    HEARTS("hearts");

    private static final Map BY_KEY = Maps.newHashMap();
    private final String key;

    ScoreboardCriterion__RenderType(String var3) {
        this.key = var3;
    }

    public String getKey() {
        return this.key;
    }

    public static ScoreboardCriterion__RenderType byKey(String var0) {
        ScoreboardCriterion__RenderType var1 = (ScoreboardCriterion__RenderType)BY_KEY.get(var0);
        return var1 == null ? INTEGER : var1;
    }

    static {
        for (ScoreboardCriterion__RenderType var3 : values()) {
            BY_KEY.put(var3.getKey(), var3);
        }
    }
}

