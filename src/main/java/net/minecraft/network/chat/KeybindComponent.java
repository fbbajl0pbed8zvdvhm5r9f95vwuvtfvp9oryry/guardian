package net.minecraft.network.chat;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A Component which displays a KeyBinding's display name.
 */
public class KeybindComponent extends BaseComponent {
    private static Function<String, Supplier<Component>> keyResolver = string -> () -> new TextComponent(string);
    private final String name;
    private Supplier<Component> nameResolver;

    public KeybindComponent(String name) {
        this.name = name;
    }

    public static void setKeyResolver(Function<String, Supplier<Component>> keyResolver) {
        KeybindComponent.keyResolver = keyResolver;
    }

    private Component getNestedComponent() {
        if (this.nameResolver == null) {
            this.nameResolver = keyResolver.apply(this.name);
        }

        return this.nameResolver.get();
    }

    @Override
    public <T> Optional<T> visitSelf(FormattedText.ContentConsumer<T> consumer) {
        return this.getNestedComponent().visit(consumer);
    }

    @Override
    public <T> Optional<T> visitSelf(FormattedText.StyledContentConsumer<T> consumer, Style style) {
        return this.getNestedComponent().visit(consumer, style);
    }

    /**
     * Creates a copy of this component, losing any style or siblings.
     */
    public KeybindComponent plainCopy() {
        return new KeybindComponent(this.name);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return !(object instanceof KeybindComponent keybindComponent) ? false : this.name.equals(keybindComponent.name) && super.equals(object);
        }
    }

    @Override
    public String toString() {
        return "KeybindComponent{keybind='" + this.name + "', siblings=" + this.siblings + ", style=" + this.getStyle() + "}";
    }

    public String getName() {
        return this.name;
    }
}

