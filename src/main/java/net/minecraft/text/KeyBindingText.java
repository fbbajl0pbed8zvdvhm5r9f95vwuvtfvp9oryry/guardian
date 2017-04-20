package net.minecraft.text;

import java.util.function.Function;
import java.util.function.Supplier;

public class KeyBindingText extends BaseText {
    public static Function<String, Supplier<String>> KEY_RESOLVER = string -> () -> string;
    private final String name;
    private Supplier<String> nameResolver;

    public KeyBindingText(String string) {
        this.name = string;
    }

    @Override
    public String getContent() {
        if (this.nameResolver == null) {
            this.nameResolver = KEY_RESOLVER.apply(this.name);
        }

        return this.nameResolver.get();
    }

    public KeyBindingText copy() {
        KeyBindingText keyBindingText = new KeyBindingText(this.name);
        keyBindingText.setStyle(this.getStyle().deepCopy());

        for (Text text : this.getSiblings()) {
            keyBindingText.append(text.copy());
        }

        return keyBindingText;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof KeyBindingText)) {
            return false;
        }

        KeyBindingText keyBindingText = (KeyBindingText)object;
        return this.name.equals(keyBindingText.name) && super.equals(object);
    }

    @Override
    public String toString() {
        return "KeybindComponent{keybind='" + this.name + '\'' + ", siblings=" + this.siblings + ", style=" + this.getStyle() + '}';
    }

    public String getName() {
        return this.name;
    }
}

