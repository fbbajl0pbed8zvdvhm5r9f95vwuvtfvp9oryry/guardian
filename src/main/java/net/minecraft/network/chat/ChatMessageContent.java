package net.minecraft.network.chat;

import java.util.Objects;
import net.minecraft.network.FriendlyByteBuf;

public record ChatMessageContent(String plain, Component decorated) {
    public ChatMessageContent(String plain) {
        this(plain, Component.literal(plain));
    }

    public boolean isDecorated() {
        return !this.decorated.equals(Component.literal(this.plain));
    }

    public static ChatMessageContent read(FriendlyByteBuf buffer) {
        String string = buffer.readUtf(256);
        Component component = buffer.readNullable(FriendlyByteBuf::readComponent);
        return new ChatMessageContent(string, Objects.requireNonNullElse(component, Component.literal(string)));
    }

    public static void write(FriendlyByteBuf buffer, ChatMessageContent content) {
        buffer.writeUtf(content.plain(), 256);
        Component component = content.isDecorated() ? content.decorated() : null;
        buffer.writeNullable(component, FriendlyByteBuf::writeComponent);
    }
}

