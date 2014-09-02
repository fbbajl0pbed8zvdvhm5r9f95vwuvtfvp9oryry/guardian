package net.minecraft.text;

import com.google.common.collect.Maps;
import java.util.Map;

public enum HoverEventAction {
    SHOW_TEXT("show_text", true),
    SHOW_ACHIEVEMENT("show_achievement", true),
    SHOW_ITEM("show_item", true),
    SHOW_ENTITY("show_entity", true);

    private static final Map NAME_TO_ACTION = Maps.newHashMap();
    private final boolean userDefinable;
    private final String name;

    HoverEventAction(String var3, boolean var4) {
        this.name = var3;
        this.userDefinable = var4;
    }

    public boolean isUserDefinable() {
        return this.userDefinable;
    }

    public String getName() {
        return this.name;
    }

    public static HoverEventAction byName(String var0) {
        return (HoverEventAction)NAME_TO_ACTION.get(var0);
    }

    static {
        for (HoverEventAction var3 : values()) {
            NAME_TO_ACTION.put(var3.getName(), var3);
        }
    }
}

