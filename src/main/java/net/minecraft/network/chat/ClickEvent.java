package net.minecraft.network.chat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Lifecycle;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;

public class ClickEvent {
    public static final Codec<ClickEvent> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ClickEvent.Action.CODEC.forGetter((clickEvent) -> {
            return clickEvent.action;
        }), Codec.STRING.fieldOf("value").forGetter((clickEvent) -> {
            return clickEvent.value;
        })).apply(instance, (BiFunction)(ClickEvent::new));
    });
    private final Action action;
    private final String value;

    public ClickEvent(Action action, String string) {
        this.action = action;
        this.value = string;
    }

    public Action getAction() {
        return this.action;
    }

    public String getValue() {
        return this.value;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            ClickEvent clickEvent = (ClickEvent)object;
            return this.action == clickEvent.action && this.value.equals(clickEvent.value);
        } else {
            return false;
        }
    }

    public String toString() {
        return "ClickEvent{action=" + this.action + ", value='" + this.value + "'}";
    }

    public int hashCode() {
        int i = this.action.hashCode();
        i = 31 * i + this.value.hashCode();
        return i;
    }

    public static enum Action implements StringRepresentable {
        OPEN_URL("open_url", true),
        OPEN_FILE("open_file", false),
        RUN_COMMAND("run_command", true),
        SUGGEST_COMMAND("suggest_command", true),
        CHANGE_PAGE("change_page", true),
        COPY_TO_CLIPBOARD("copy_to_clipboard", true);

        public static final MapCodec<Action> UNSAFE_CODEC = StringRepresentable.fromEnum(Action::values).fieldOf("action");
        public static final MapCodec<Action> CODEC = ExtraCodecs.validate(UNSAFE_CODEC, Action::filterForSerialization);
        private final boolean allowFromServer;
        private final String name;

        private Action(String string, boolean bl) {
            this.name = string;
            this.allowFromServer = bl;
        }

        public boolean isAllowedFromServer() {
            return this.allowFromServer;
        }

        public String getSerializedName() {
            return this.name;
        }

        public static DataResult<Action> filterForSerialization(Action action) {
            return !action.isAllowedFromServer() ? DataResult.error(() -> {
                return "Action not allowed: " + action;
            }) : DataResult.success(action, Lifecycle.stable());
        }
    }
}

