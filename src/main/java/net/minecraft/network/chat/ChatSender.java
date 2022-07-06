package net.minecraft.network.chat;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.FriendlyByteBuf;

public record ChatSender(UUID profileId, Component name, @Nullable Component targetName) {
    public ChatSender(UUID uUID, Component component) {
        this(uUID, component, (Component)null);
    }

    public ChatSender(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUUID(), friendlyByteBuf.readComponent(), (Component)friendlyByteBuf.readNullable(FriendlyByteBuf::readComponent));
    }

    public ChatSender(UUID uUID, Component component, @Nullable Component component2) {
        this.profileId = uUID;
        this.name = component;
        this.targetName = component2;
    }

    public static ChatSender system(Component component) {
        return new ChatSender(Util.NIL_UUID, component);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUUID(this.profileId);
        friendlyByteBuf.writeComponent(this.name);
        friendlyByteBuf.writeNullable(this.targetName, FriendlyByteBuf::writeComponent);
    }

    public ChatSender withTargetName(Component component) {
        return new ChatSender(this.profileId, this.name, component);
    }

    public ChatSender toSystem() {
        return new ChatSender(Util.NIL_UUID, this.name, this.targetName);
    }

    public boolean isPlayer() {
        return !this.profileId.equals(Util.NIL_UUID);
    }

    public UUID profileId() {
        return this.profileId;
    }

    public Component name() {
        return this.name;
    }

    @Nullable
    public Component targetName() {
        return this.targetName;
    }
}

