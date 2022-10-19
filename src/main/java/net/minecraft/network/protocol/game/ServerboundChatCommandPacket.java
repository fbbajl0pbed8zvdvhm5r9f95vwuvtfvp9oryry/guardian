package net.minecraft.network.protocol.game;

import java.time.Instant;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.protocol.Packet;

public record ServerboundChatCommandPacket(String command, Instant timeStamp, long salt, ArgumentSignatures argumentSignatures, LastSeenMessages.Update lastSeenMessages) implements Packet<ServerGamePacketListener> {
    public ServerboundChatCommandPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUtf(256), friendlyByteBuf.readInstant(), friendlyByteBuf.readLong(), new ArgumentSignatures(friendlyByteBuf), new LastSeenMessages.Update(friendlyByteBuf));
    }

    public ServerboundChatCommandPacket(String string, Instant instant, long l, ArgumentSignatures argumentSignatures, LastSeenMessages.Update update) {
        this.command = string;
        this.timeStamp = instant;
        this.salt = l;
        this.argumentSignatures = argumentSignatures;
        this.lastSeenMessages = update;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUtf(this.command, 256);
        friendlyByteBuf.writeInstant(this.timeStamp);
        friendlyByteBuf.writeLong(this.salt);
        this.argumentSignatures.write(friendlyByteBuf);
        this.lastSeenMessages.write(friendlyByteBuf);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleChatCommand(this);
    }

    public String command() {
        return this.command;
    }

    public Instant timeStamp() {
        return this.timeStamp;
    }

    public long salt() {
        return this.salt;
    }

    public ArgumentSignatures argumentSignatures() {
        return this.argumentSignatures;
    }

    public LastSeenMessages.Update lastSeenMessages() {
        return this.lastSeenMessages;
    }
}

