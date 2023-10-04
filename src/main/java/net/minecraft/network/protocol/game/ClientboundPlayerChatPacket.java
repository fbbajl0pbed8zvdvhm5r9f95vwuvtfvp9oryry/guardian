package net.minecraft.network.protocol.game;

import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FilterMask;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignedMessageBody;
import net.minecraft.network.protocol.Packet;

public record ClientboundPlayerChatPacket(UUID sender, int index, @Nullable MessageSignature signature, SignedMessageBody.Packed body, @Nullable Component unsignedContent, FilterMask filterMask, ChatType.BoundNetwork chatType) implements Packet<ClientGamePacketListener> {
    public ClientboundPlayerChatPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUUID(), friendlyByteBuf.readVarInt(), (MessageSignature)friendlyByteBuf.readNullable(MessageSignature::read), new SignedMessageBody.Packed(friendlyByteBuf), (Component)friendlyByteBuf.readNullable(FriendlyByteBuf::readComponentTrusted), FilterMask.read(friendlyByteBuf), new ChatType.BoundNetwork(friendlyByteBuf));
    }

    public ClientboundPlayerChatPacket(UUID uUID, int i, @Nullable MessageSignature messageSignature, SignedMessageBody.Packed packed, @Nullable Component component, FilterMask filterMask, ChatType.BoundNetwork boundNetwork) {
        this.sender = uUID;
        this.index = i;
        this.signature = messageSignature;
        this.body = packed;
        this.unsignedContent = component;
        this.filterMask = filterMask;
        this.chatType = boundNetwork;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUUID(this.sender);
        friendlyByteBuf.writeVarInt(this.index);
        friendlyByteBuf.writeNullable(this.signature, MessageSignature::write);
        this.body.write(friendlyByteBuf);
        friendlyByteBuf.writeNullable(this.unsignedContent, FriendlyByteBuf::writeComponent);
        FilterMask.write(friendlyByteBuf, this.filterMask);
        this.chatType.write(friendlyByteBuf);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handlePlayerChat(this);
    }

    public boolean isSkippable() {
        return true;
    }

    public UUID sender() {
        return this.sender;
    }

    public int index() {
        return this.index;
    }

    @Nullable
    public MessageSignature signature() {
        return this.signature;
    }

    public SignedMessageBody.Packed body() {
        return this.body;
    }

    @Nullable
    public Component unsignedContent() {
        return this.unsignedContent;
    }

    public FilterMask filterMask() {
        return this.filterMask;
    }

    public ChatType.BoundNetwork chatType() {
        return this.chatType;
    }
}

