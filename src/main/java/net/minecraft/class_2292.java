package net.minecraft;

import com.google.common.collect.Maps;
import java.util.Map;

public enum class_2292 {
    INTEGER("integer"),
    HEARTS("hearts");

    private static final Map field_10291 = Maps.newHashMap();
    private final String field_10292;

    class_2292(String var3) {
        this.field_10292 = var3;
    }

    public String method_9368() {
        return this.field_10292;
    }

    public static class_2292 method_9369(String var0) {
        class_2292 var1 = (class_2292)field_10291.get(var0);
        return var1 == null ? INTEGER : var1;
    }

    static {
        for (class_2292 var3 : values()) {
            field_10291.put(var3.method_9368(), var3);
        }
    }
}

