package net.minecraft.text;

import java.util.function.Function;
import java.util.function.Supplier;

public class KeybindText extends BaseText {
    public static Function<String, Supplier<String>> i18n = key -> () -> key;
    private final String key;
    private Supplier<String> name;

    public KeybindText(String key) {
        this.key = key;
    }

    @Override
    public String asString() {
        if (this.name == null) {
            this.name = i18n.apply(this.key);
        }

        return this.name.get();
    }

    public KeybindText copy() {
        return new KeybindText(this.key);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof KeybindText)) {
            return false;
        }

        KeybindText keybindText = (KeybindText)obj;
        return this.key.equals(keybindText.key) && super.equals(obj);
    }

    @Override
    public String toString() {
        return "KeybindComponent{keybind='" + this.key + '\'' + ", siblings=" + this.siblings + ", style=" + this.getStyle() + '}';
    }

    public String getKey() {
        return this.key;
    }
}

