package net.minecraft.text;

import com.google.common.collect.Maps;
import java.util.Map;

public class ClickEvent {
    private final ClickEvent.Action action;
    private final String value;

    public ClickEvent(ClickEvent.Action action, String string) {
        this.action = action;
        this.value = string;
    }

    public ClickEvent.Action getAction() {
        return this.action;
    }

    public String getValue() {
        return this.value;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object != null && this.getClass() == object.getClass()) {
            ClickEvent clickEvent = (ClickEvent)object;
            if (this.action != clickEvent.action) {
                return false;
            } else {
                return this.value != null ? this.value.equals(clickEvent.value) : clickEvent.value == null;
            }
        } else {
            return false;
        }
    }

    @Override
    public String toString() {
        return "ClickEvent{action=" + this.action + ", value='" + this.value + '\'' + '}';
    }

    @Override
    public int hashCode() {
        int i = this.action.hashCode();
        return 31 * i + (this.value != null ? this.value.hashCode() : 0);
    }

    public enum Action {
        OPEN_URL("open_url", true),
        OPEN_FILE("open_file", false),
        RUN_COMMAND("run_command", true),
        TWITCH_USER_INFO("twitch_user_info", false),
        SUGGEST_COMMAND("suggest_command", true),
        CHANGE_PAGE("change_page", true);

        private static final Map<String, ClickEvent.Action> BY_KEY = Maps.newHashMap();
        private final boolean allowFromRemoteSource;
        private final String key;

        Action(String string, boolean bl) {
            this.key = string;
            this.allowFromRemoteSource = bl;
        }

        public boolean allowFromRemoteSource() {
            return this.allowFromRemoteSource;
        }

        public String getKey() {
            return this.key;
        }

        public static ClickEvent.Action byKey(String string) {
            return BY_KEY.get(string);
        }

        static {
            for (ClickEvent.Action action : values()) {
                BY_KEY.put(action.getKey(), action);
            }
        }
    }
}

