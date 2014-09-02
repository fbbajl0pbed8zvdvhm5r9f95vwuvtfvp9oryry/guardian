package net.minecraft.text;

import com.google.common.collect.Maps;
import java.util.Map;

public enum ClickEventAction {
    OPEN_URL("open_url", true),
    OPEN_FILE("open_file", false),
    RUN_COMMAND("run_command", true),
    TWITCH_USER_INFO("twitch_user_info", false),
    SUGGEST_COMMAND("suggest_command", true),
    CHANGE_PAGE("change_page", true);

    private static final Map NAME_TO_ACTION = Maps.newHashMap();
    private final boolean userDefinable;
    private final String name;

    ClickEventAction(String var3, boolean var4) {
        this.name = var3;
        this.userDefinable = var4;
    }

    public boolean isUserDefinable() {
        return this.userDefinable;
    }

    public String getName() {
        return this.name;
    }

    public static ClickEventAction byName(String var0) {
        return (ClickEventAction)NAME_TO_ACTION.get(var0);
    }

    static {
        for (ClickEventAction var3 : values()) {
            NAME_TO_ACTION.put(var3.getName(), var3);
        }
    }
}

