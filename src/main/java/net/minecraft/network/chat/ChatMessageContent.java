package net.minecraft.network.chat;

import java.util.Objects;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.network.FilteredText;

public record ChatMessageContent(Component plain, Component decorated) {
    public ChatMessageContent(Component component) {
        this(component, component);
    }

    public ChatMessageContent(String string, Component component) {
        this((Component)Component.literal(string), component);
    }

    public ChatMessageContent(String string) {
        this((Component)Component.literal(string));
    }

    public ChatMessageContent(Component component, Component component2) {
        this.plain = component;
        this.decorated = component2;
    }

    public static FilteredText<ChatMessageContent> fromFiltered(FilteredText<String> filteredText) {
        return filteredText.map(ChatMessageContent::new);
    }

    public static FilteredText<ChatMessageContent> fromFiltered(FilteredText<String> filteredText, FilteredText<Component> filteredText2) {
        return filteredText.map((string) -> {
            return new ChatMessageContent(string, (Component)filteredText2.raw());
        }, (string) -> {
            return filteredText2.filtered() != null ? new ChatMessageContent(string, (Component)filteredText2.filtered()) : null;
        });
    }

    public boolean isDecorated() {
        return !this.decorated.equals(this.plain);
    }

    public static ChatMessageContent read(FriendlyByteBuf friendlyByteBuf) {
        Component component = friendlyByteBuf.readComponent();
        Component component2 = (Component)friendlyByteBuf.readNullable(FriendlyByteBuf::readComponent);
        return new ChatMessageContent(component, (Component)Objects.requireNonNullElse(component2, component));
    }

    public static void write(FriendlyByteBuf friendlyByteBuf, ChatMessageContent chatMessageContent) {
        friendlyByteBuf.writeComponent(chatMessageContent.plain());
        Component component = chatMessageContent.isDecorated() ? chatMessageContent.decorated() : null;
        friendlyByteBuf.writeNullable(component, FriendlyByteBuf::writeComponent);
    }

    public Component plain() {
        return this.plain;
    }

    public Component decorated() {
        return this.decorated;
    }
}

