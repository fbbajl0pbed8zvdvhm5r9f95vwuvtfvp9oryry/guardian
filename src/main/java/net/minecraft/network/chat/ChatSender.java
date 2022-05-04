package net.minecraft.network.chat;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.FriendlyByteBuf;

public record ChatSender(UUID uuid, Component name, @Nullable Component teamName) {
    public ChatSender(UUID uUID, Component component) {
        this(uUID, component, (Component)null);
    }

    public ChatSender(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUUID(), friendlyByteBuf.readComponent(), (Component)friendlyByteBuf.readNullable(FriendlyByteBuf::readComponent));
    }

    public ChatSender(UUID uUID, Component component, @Nullable Component component2) {
        this.uuid = uUID;
        this.name = component;
        this.teamName = component2;
    }

    public static ChatSender system(Component component) {
        return new ChatSender(Util.NIL_UUID, component);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUUID(this.uuid);
        friendlyByteBuf.writeComponent(this.name);
        friendlyByteBuf.writeNullable(this.teamName, FriendlyByteBuf::writeComponent);
    }

    public ChatSender withTeamName(Component component) {
        return new ChatSender(this.uuid, this.name, component);
    }

    public UUID uuid() {
        return this.uuid;
    }

    public Component name() {
        return this.name;
    }

    @Nullable
    public Component teamName() {
        return this.teamName;
    }
}

