package net.minecraft.entity.vehicle;

import com.google.common.collect.Maps;
import java.util.Map;

public enum MinecartEntity__Type {
    RIDEABLE(0, "MinecartRideable"),
    CHEST(1, "MinecartChest"),
    FURNACE(2, "MinecartFurnace"),
    TNT(3, "MinecartTNT"),
    SPAWNER(4, "MinecartSpawner"),
    HOPPER(5, "MinecartHopper"),
    COMMAND_BLOCK(6, "MinecartCommandBlock");

    private static final Map BY_INDEX = Maps.newHashMap();
    private final int index;
    private final String name;

    MinecartEntity__Type(int var3, String var4) {
        this.index = var3;
        this.name = var4;
    }

    public int getIndex() {
        return this.index;
    }

    public String getName() {
        return this.name;
    }

    public static MinecartEntity__Type byIndex(int var0) {
        MinecartEntity__Type var1 = (MinecartEntity__Type)BY_INDEX.get(var0);
        return var1 == null ? RIDEABLE : var1;
    }

    static {
        for (MinecartEntity__Type var3 : values()) {
            BY_INDEX.put(var3.getIndex(), var3);
        }
    }
}

