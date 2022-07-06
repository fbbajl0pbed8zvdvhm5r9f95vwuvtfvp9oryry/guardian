package net.minecraft.network.chat;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.util.StringRepresentable;

public record ChatTypeDecoration(String translationKey, List<Parameter> parameters, Style style) {
    public static final Codec<ChatTypeDecoration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.STRING.fieldOf("translation_key").forGetter(ChatTypeDecoration::translationKey), ChatTypeDecoration.Parameter.CODEC.listOf().fieldOf("parameters").forGetter(ChatTypeDecoration::parameters), Style.FORMATTING_CODEC.optionalFieldOf("style", Style.EMPTY).forGetter(ChatTypeDecoration::style)).apply(instance, (Function3)(ChatTypeDecoration::new));
    });

    public ChatTypeDecoration(String string, List<Parameter> list, Style style) {
        this.translationKey = string;
        this.parameters = list;
        this.style = style;
    }

    public static ChatTypeDecoration withSender(String string) {
        return new ChatTypeDecoration(string, List.of(ChatTypeDecoration.Parameter.SENDER, ChatTypeDecoration.Parameter.CONTENT), Style.EMPTY);
    }

    public static ChatTypeDecoration incomingDirectMessage(String string) {
        Style style = Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true);
        return new ChatTypeDecoration(string, List.of(ChatTypeDecoration.Parameter.SENDER, ChatTypeDecoration.Parameter.CONTENT), style);
    }

    public static ChatTypeDecoration outgoingDirectMessage(String string) {
        Style style = Style.EMPTY.withColor(ChatFormatting.GRAY).withItalic(true);
        return new ChatTypeDecoration(string, List.of(ChatTypeDecoration.Parameter.TARGET, ChatTypeDecoration.Parameter.CONTENT), style);
    }

    public static ChatTypeDecoration teamMessage(String string) {
        return new ChatTypeDecoration(string, List.of(ChatTypeDecoration.Parameter.TARGET, ChatTypeDecoration.Parameter.SENDER, ChatTypeDecoration.Parameter.CONTENT), Style.EMPTY);
    }

    public Component decorate(Component component, ChatSender chatSender) {
        Object[] objects = this.resolveParameters(component, chatSender);
        return Component.translatable(this.translationKey, objects).withStyle(this.style);
    }

    private Component[] resolveParameters(Component component, ChatSender chatSender) {
        Component[] components = new Component[this.parameters.size()];

        for(int i = 0; i < components.length; ++i) {
            Parameter parameter = (Parameter)this.parameters.get(i);
            components[i] = parameter.select(component, chatSender);
        }

        return components;
    }

    public String translationKey() {
        return this.translationKey;
    }

    public List<Parameter> parameters() {
        return this.parameters;
    }

    public Style style() {
        return this.style;
    }

    public static enum Parameter implements StringRepresentable {
        SENDER("sender", (component, chatSender) -> {
            return chatSender.name();
        }),
        TARGET("target", (component, chatSender) -> {
            return chatSender.targetName();
        }),
        CONTENT("content", (component, chatSender) -> {
            return component;
        });

        public static final Codec<Parameter> CODEC = StringRepresentable.fromEnum(Parameter::values);
        private final String name;
        private final Selector selector;

        private Parameter(String string, Selector selector) {
            this.name = string;
            this.selector = selector;
        }

        public Component select(Component component, ChatSender chatSender) {
            Component component2 = this.selector.select(component, chatSender);
            return (Component)Objects.requireNonNullElse(component2, CommonComponents.EMPTY);
        }

        public String getSerializedName() {
            return this.name;
        }

        public interface Selector {
            @Nullable
            Component select(Component var1, ChatSender var2);
        }
    }
}

