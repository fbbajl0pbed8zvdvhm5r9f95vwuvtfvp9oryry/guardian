package net.minecraft.text;

import com.google.common.collect.Maps;
import java.util.Map;

public enum HoverEvent__Action {
    SHOW_TEXT("show_text", true),
    SHOW_ACHIEVEMENT("show_achievement", true),
    SHOW_ITEM("show_item", true),
    SHOW_ENTITY("show_entity", true);

    private static final Map BY_KEY = Maps.newHashMap();
    private final boolean allowFromRemoteSource;
    private final String key;

    HoverEvent__Action(String var3, boolean var4) {
        this.key = var3;
        this.allowFromRemoteSource = var4;
    }

    public boolean allowFromRemoteSource() {
        return this.allowFromRemoteSource;
    }

    public String getKey() {
        return this.key;
    }

    public static HoverEvent__Action byKey(String var0) {
        return (HoverEvent__Action)BY_KEY.get(var0);
    }

    static {
        for (HoverEvent__Action var3 : values()) {
            BY_KEY.put(var3.getKey(), var3);
        }
    }
}

