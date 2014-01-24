package net.minecraft.client;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum Session__Type {
    LEGACY("legacy"),
    MOJANG("mojang");

    private static final Map BY_ID = Maps.newHashMap();
    private final String id;

    Session__Type(String var3) {
        this.id = var3;
    }

    public static Session__Type byId(String var0) {
        return (Session__Type)BY_ID.get(var0.toLowerCase());
    }

    static {
        for (Session__Type var3 : values()) {
            BY_ID.put(var3.id, var3);
        }
    }
}

