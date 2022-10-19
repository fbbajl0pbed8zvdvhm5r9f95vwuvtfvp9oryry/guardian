package net.minecraft.network.protocol.game;

import java.time.Instant;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.protocol.Packet;

public record ServerboundChatPacket(String message, Instant timeStamp, long salt, @Nullable MessageSignature signature, LastSeenMessages.Update lastSeenMessages) implements Packet<ServerGamePacketListener> {
    public ServerboundChatPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUtf(256), friendlyByteBuf.readInstant(), friendlyByteBuf.readLong(), (MessageSignature)friendlyByteBuf.readNullable(MessageSignature::read), new LastSeenMessages.Update(friendlyByteBuf));
    }

    public ServerboundChatPacket(String string, Instant instant, long l, @Nullable MessageSignature messageSignature, LastSeenMessages.Update update) {
        this.message = string;
        this.timeStamp = instant;
        this.salt = l;
        this.signature = messageSignature;
        this.lastSeenMessages = update;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUtf(this.message, 256);
        friendlyByteBuf.writeInstant(this.timeStamp);
        friendlyByteBuf.writeLong(this.salt);
        friendlyByteBuf.writeNullable(this.signature, MessageSignature::write);
        this.lastSeenMessages.write(friendlyByteBuf);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleChat(this);
    }

    public String message() {
        return this.message;
    }

    public Instant timeStamp() {
        return this.timeStamp;
    }

    public long salt() {
        return this.salt;
    }

    @Nullable
    public MessageSignature signature() {
        return this.signature;
    }

    public LastSeenMessages.Update lastSeenMessages() {
        return this.lastSeenMessages;
    }
}

