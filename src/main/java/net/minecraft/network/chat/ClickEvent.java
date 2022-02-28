package net.minecraft.network.chat;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

public class ClickEvent {
    private final ClickEvent.Action action;
    private final String value;

    public ClickEvent(ClickEvent.Action action, String value) {
        this.action = action;
        this.value = value;
    }

    /**
     * Gets the action to perform when this event is raised.
     */
    public ClickEvent.Action getAction() {
        return this.action;
    }

    /**
     * Gets the value to perform the action on when this event is raised.  For example, if the action is "open URL", this would be the URL to open.
     */
    public String getValue() {
        return this.value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (other != null && this.getClass() == other.getClass()) {
            ClickEvent clickEvent = (ClickEvent)other;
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
        return "ClickEvent{action=" + this.action + ", value='" + this.value + "'}";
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
        SUGGEST_COMMAND("suggest_command", true),
        CHANGE_PAGE("change_page", true),
        COPY_TO_CLIPBOARD("copy_to_clipboard", true);

        private static final Map<String, ClickEvent.Action> LOOKUP = Arrays.stream(values())
            .collect(Collectors.toMap(ClickEvent.Action::getName, action -> (ClickEvent.Action)action));
        private final boolean allowFromServer;
        /**
         * The canonical name used to refer to this action.
         */
        private final String name;

        Action(String name, boolean allowFromServer) {
            this.name = name;
            this.allowFromServer = allowFromServer;
        }

        /**
         * Indicates whether this event can be run from chat text.
         */
        public boolean isAllowedFromServer() {
            return this.allowFromServer;
        }

        /**
         * Gets the canonical name for this action (e.g., "run_command")
         */
        public String getName() {
            return this.name;
        }

        /**
         * Gets a value by its canonical name.
         */
        public static ClickEvent.Action getByName(String canonicalName) {
            return LOOKUP.get(canonicalName);
        }
    }
}

