package net.minecraft.network.chat;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;

public record ChatSender(UUID uuid, Component name) {
    public ChatSender(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUUID(), friendlyByteBuf.readComponent());
    }

    public ChatSender(UUID uUID, Component component) {
        this.uuid = uUID;
        this.name = component;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUUID(this.uuid);
        friendlyByteBuf.writeComponent(this.name);
    }

    public UUID uuid() {
        return this.uuid;
    }

    public Component name() {
        return this.name;
    }
}

