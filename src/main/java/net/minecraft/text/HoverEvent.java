package net.minecraft.text;

import com.google.common.collect.Maps;
import java.util.Map;

public class HoverEvent {
    private final HoverEvent.Action action;
    private final Text value;

    public HoverEvent(HoverEvent.Action action, Text text) {
        this.action = action;
        this.value = text;
    }

    public HoverEvent.Action getAction() {
        return this.action;
    }

    public Text getValue() {
        return this.value;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object != null && this.getClass() == object.getClass()) {
            HoverEvent hoverEvent = (HoverEvent)object;
            if (this.action != hoverEvent.action) {
                return false;
            } else {
                return this.value != null ? this.value.equals(hoverEvent.value) : hoverEvent.value == null;
            }
        } else {
            return false;
        }
    }

    @Override
    public String toString() {
        return "HoverEvent{action=" + this.action + ", value='" + this.value + '\'' + '}';
    }

    @Override
    public int hashCode() {
        int i = this.action.hashCode();
        return 31 * i + (this.value != null ? this.value.hashCode() : 0);
    }

    public enum Action {
        SHOW_TEXT("show_text", true),
        SHOW_ACHIEVEMENT("show_achievement", true),
        SHOW_ITEM("show_item", true),
        SHOW_ENTITY("show_entity", true);

        private static final Map<String, HoverEvent.Action> ACTIONS = Maps.newHashMap();
        private final boolean userDefinable;
        private final String name;

        Action(String string, boolean bl) {
            this.name = string;
            this.userDefinable = bl;
        }

        public boolean isUserDefinable() {
            return this.userDefinable;
        }

        public String getName() {
            return this.name;
        }

        public static HoverEvent.Action byName(String name) {
            return ACTIONS.get(name);
        }

        static {
            for (HoverEvent.Action action : values()) {
                ACTIONS.put(action.getName(), action);
            }
        }
    }
}

