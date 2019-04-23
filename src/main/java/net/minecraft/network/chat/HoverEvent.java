package net.minecraft.network.chat;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class HoverEvent {
    private final HoverEvent.Action action;
    private final Component value;

    public HoverEvent(HoverEvent.Action action, Component component) {
        this.action = action;
        this.value = component;
    }

    public HoverEvent.Action getAction() {
        return this.action;
    }

    public Component getValue() {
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
        field_11762("show_text", true),
        field_11757("show_item", true),
        field_11761("show_entity", true);

        private static final Map<String, HoverEvent.Action> ACTIONS = Arrays.stream(values())
            .collect(Collectors.toMap(HoverEvent.Action::getName, action -> (HoverEvent.Action)action));
        private final boolean safe;
        private final String name;

        Action(String string, boolean bl) {
            this.name = string;
            this.safe = bl;
        }

        public boolean isSafe() {
            return this.safe;
        }

        public String getName() {
            return this.name;
        }

        public static HoverEvent.Action get(String string) {
            return ACTIONS.get(string);
        }
    }
}

