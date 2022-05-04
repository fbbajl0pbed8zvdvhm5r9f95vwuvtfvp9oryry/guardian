package net.minecraft.network.protocol.game;

import java.util.Objects;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public record ClientboundSystemChatPacket(Component content, int typeId) implements Packet<ClientGamePacketListener> {
    public ClientboundSystemChatPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readComponent(), friendlyByteBuf.readVarInt());
    }

    public ClientboundSystemChatPacket(Component component, int i) {
        this.content = component;
        this.typeId = i;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeComponent(this.content);
        friendlyByteBuf.writeVarInt(this.typeId);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleSystemChat(this);
    }

    public boolean isSkippable() {
        return true;
    }

    public ChatType resolveType(Registry<ChatType> registry) {
        return (ChatType)Objects.requireNonNull((ChatType)registry.byId(this.typeId), "Invalid chat type");
    }

    public Component content() {
        return this.content;
    }

    public int typeId() {
        return this.typeId;
    }
}

