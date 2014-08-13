package net.minecraft.text;

import com.google.common.collect.Maps;
import java.util.Map;

public enum ClickEvent__Action {
    OPEN_URL("open_url", true),
    OPEN_FILE("open_file", false),
    RUN_COMMAND("run_command", true),
    TWITCH_USER_INFO("twitch_user_info", false),
    SUGGEST_COMMAND("suggest_command", true),
    CHANGE_PAGE("change_page", true);

    private static final Map BY_KEY = Maps.newHashMap();
    private final boolean allowFromRemoteSource;
    private final String key;

    ClickEvent__Action(String var3, boolean var4) {
        this.key = var3;
        this.allowFromRemoteSource = var4;
    }

    public boolean allowFromRemoteSource() {
        return this.allowFromRemoteSource;
    }

    public String getKey() {
        return this.key;
    }

    public static ClickEvent__Action byKey(String var0) {
        return (ClickEvent__Action)BY_KEY.get(var0);
    }

    static {
        for (ClickEvent__Action var3 : values()) {
            BY_KEY.put(var3.getKey(), var3);
        }
    }
}

