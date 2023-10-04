package net.minecraft.network.chat.contents;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

public class KeybindContents implements ComponentContents {
    public static final MapCodec<KeybindContents> CODEC = RecordCodecBuilder.mapCodec((instance) -> {
        return instance.group(Codec.STRING.fieldOf("keybind").forGetter((keybindContents) -> {
            return keybindContents.name;
        })).apply(instance, (Function)(KeybindContents::new));
    });
    public static final ComponentContents.Type<KeybindContents> TYPE;
    private final String name;
    @Nullable
    private Supplier<Component> nameResolver;

    public KeybindContents(String string) {
        this.name = string;
    }

    private Component getNestedComponent() {
        if (this.nameResolver == null) {
            this.nameResolver = (Supplier)KeybindResolver.keyResolver.apply(this.name);
        }

        return (Component)this.nameResolver.get();
    }

    public <T> Optional<T> visit(FormattedText.ContentConsumer<T> contentConsumer) {
        return this.getNestedComponent().visit(contentConsumer);
    }

    public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> styledContentConsumer, Style style) {
        return this.getNestedComponent().visit(styledContentConsumer, style);
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            boolean var10000;
            if (object instanceof KeybindContents) {
                KeybindContents keybindContents = (KeybindContents)object;
                if (this.name.equals(keybindContents.name)) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    }

    public int hashCode() {
        return this.name.hashCode();
    }

    public String toString() {
        return "keybind{" + this.name + "}";
    }

    public String getName() {
        return this.name;
    }

    public ComponentContents.Type<?> type() {
        return TYPE;
    }

    static {
        TYPE = new ComponentContents.Type(CODEC, "keybind");
    }
}

