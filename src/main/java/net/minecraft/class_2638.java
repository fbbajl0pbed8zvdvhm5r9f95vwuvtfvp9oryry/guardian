package net.minecraft;

import com.google.common.collect.Maps;
import java.util.Map;

public enum class_2638 {
    RIDEABLE(0, "MinecartRideable"),
    CHEST(1, "MinecartChest"),
    FURNACE(2, "MinecartFurnace"),
    TNT(3, "MinecartTNT"),
    SPAWNER(4, "MinecartSpawner"),
    HOPPER(5, "MinecartHopper"),
    COMMAND_BLOCK(6, "MinecartCommandBlock");

    private static final Map field_12045 = Maps.newHashMap();
    private final int field_12046;
    private final String field_12047;

    class_2638(int var3, String var4) {
        this.field_12046 = var3;
        this.field_12047 = var4;
    }

    public int method_11172() {
        return this.field_12046;
    }

    public String method_11174() {
        return this.field_12047;
    }

    public static class_2638 method_11173(int var0) {
        class_2638 var1 = (class_2638)field_12045.get(var0);
        return var1 == null ? RIDEABLE : var1;
    }

    static {
        for (class_2638 var3 : values()) {
            field_12045.put(var3.method_11172(), var3);
        }
    }
}

