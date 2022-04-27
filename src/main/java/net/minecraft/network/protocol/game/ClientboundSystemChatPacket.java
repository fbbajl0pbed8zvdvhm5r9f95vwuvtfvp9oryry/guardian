package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public record ClientboundSystemChatPacket(Component content, ChatType type) implements Packet<ClientGamePacketListener> {
    public ClientboundSystemChatPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readComponent(), ChatType.getForIndex(friendlyByteBuf.readByte()));
    }

    public ClientboundSystemChatPacket(Component component, ChatType chatType) {
        this.content = component;
        this.type = chatType;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeComponent(this.content);
        friendlyByteBuf.writeByte(this.type.getIndex());
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleSystemChat(this);
    }

    public boolean isSkippable() {
        return true;
    }

    public Component content() {
        return this.content;
    }

    public ChatType type() {
        return this.type;
    }
}

