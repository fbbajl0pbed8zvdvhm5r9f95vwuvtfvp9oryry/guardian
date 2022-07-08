package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.protocol.Packet;

public record ClientboundDeleteChatPacket(MessageSignature messageSignature) implements Packet<ClientGamePacketListener> {
    public ClientboundDeleteChatPacket(FriendlyByteBuf friendlyByteBuf) {
        this(new MessageSignature(friendlyByteBuf));
    }

    public ClientboundDeleteChatPacket(MessageSignature messageSignature) {
        this.messageSignature = messageSignature;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        this.messageSignature.write(friendlyByteBuf);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleDeleteChat(this);
    }

    public MessageSignature messageSignature() {
        return this.messageSignature;
    }
}

