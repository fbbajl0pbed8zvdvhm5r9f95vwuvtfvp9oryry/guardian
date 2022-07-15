package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.protocol.Packet;

public record ServerboundChatAckPacket(LastSeenMessages.Update lastSeenMessages) implements Packet<ServerGamePacketListener> {
    public ServerboundChatAckPacket(FriendlyByteBuf friendlyByteBuf) {
        this(new LastSeenMessages.Update(friendlyByteBuf));
    }

    public ServerboundChatAckPacket(LastSeenMessages.Update update) {
        this.lastSeenMessages = update;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        this.lastSeenMessages.write(friendlyByteBuf);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleChatAck(this);
    }

    public LastSeenMessages.Update lastSeenMessages() {
        return this.lastSeenMessages;
    }
}

