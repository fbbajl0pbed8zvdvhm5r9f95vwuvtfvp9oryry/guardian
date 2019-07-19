package net.minecraft.network.chat;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class HoverEvent {
    private final Action action;
    private final Component value;

    public HoverEvent(Action action, Component component) {
        this.action = action;
        this.value = component;
    }

    public Action getAction() {
        return this.action;
    }

    public Component getValue() {
        return this.value;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            HoverEvent hoverEvent = (HoverEvent)object;
            if (this.action != hoverEvent.action) {
                return false;
            } else {
                if (this.value != null) {
                    if (!this.value.equals(hoverEvent.value)) {
                        return false;
                    }
                } else if (hoverEvent.value != null) {
                    return false;
                }

                return true;
            }
        } else {
            return false;
        }
    }

    public String toString() {
        return "HoverEvent{action=" + this.action + ", value='" + this.value + '\'' + '}';
    }

    public int hashCode() {
        int i = this.action.hashCode();
        i = 31 * i + (this.value != null ? this.value.hashCode() : 0);
        return i;
    }

    public static enum Action {
        SHOW_TEXT("show_text", true),
        SHOW_ITEM("show_item", true),
        SHOW_ENTITY("show_entity", true);

        private static final Map<String, Action> LOOKUP = (Map)Arrays.stream(values()).collect(Collectors.toMap(Action::getName, (action) -> {
            return action;
        }));
        private final boolean allowFromServer;
        private final String name;

        private Action(String string, boolean bl) {
            this.name = string;
            this.allowFromServer = bl;
        }

        public boolean isAllowedFromServer() {
            return this.allowFromServer;
        }

        public String getName() {
            return this.name;
        }

        public static Action getByName(String string) {
            return (Action)LOOKUP.get(string);
        }
    }
}

