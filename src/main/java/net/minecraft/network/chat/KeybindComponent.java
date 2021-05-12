package net.minecraft.network.chat;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

public class KeybindComponent extends BaseComponent {
    private static Function<String, Supplier<Component>> keyResolver = (string) -> {
        return () -> {
            return new TextComponent(string);
        };
    };
    private final String name;
    private Supplier<Component> nameResolver;

    public KeybindComponent(String string) {
        this.name = string;
    }

    public static void setKeyResolver(Function<String, Supplier<Component>> function) {
        keyResolver = function;
    }

    private Component getNestedComponent() {
        if (this.nameResolver == null) {
            this.nameResolver = (Supplier)keyResolver.apply(this.name);
        }

        return (Component)this.nameResolver.get();
    }

    public <T> Optional<T> visitSelf(FormattedText.ContentConsumer<T> contentConsumer) {
        return this.getNestedComponent().visit(contentConsumer);
    }

    public <T> Optional<T> visitSelf(FormattedText.StyledContentConsumer<T> styledContentConsumer, Style style) {
        return this.getNestedComponent().visit(styledContentConsumer, style);
    }

    public KeybindComponent plainCopy() {
        return new KeybindComponent(this.name);
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof KeybindComponent)) {
            return false;
        } else {
            KeybindComponent keybindComponent = (KeybindComponent)object;
            return this.name.equals(keybindComponent.name) && super.equals(object);
        }
    }

    public String toString() {
        String var10000 = this.name;
        return "KeybindComponent{keybind='" + var10000 + "', siblings=" + this.siblings + ", style=" + this.getStyle() + "}";
    }

    public String getName() {
        return this.name;
    }
}

