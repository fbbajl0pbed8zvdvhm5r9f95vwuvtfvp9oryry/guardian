package net.minecraft.client.util;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum AccountType {
    LEGACY("legacy"),
    MOJANG("mojang");

    private static final Map TYPES = Maps.newHashMap();
    private final String id;

    AccountType(String var3) {
        this.id = var3;
    }

    public static AccountType get(String var0) {
        return (AccountType)TYPES.get(var0.toLowerCase());
    }

    static {
        for (AccountType var3 : values()) {
            TYPES.put(var3.id, var3);
        }
    }
}

