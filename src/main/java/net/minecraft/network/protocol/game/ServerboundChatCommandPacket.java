package net.minecraft.network.protocol.game;

import java.time.Instant;
import net.minecraft.commands.arguments.ArgumentSignatures;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.protocol.Packet;
import net.minecraft.util.StringUtil;

public record ServerboundChatCommandPacket(
    String command, Instant timeStamp, long salt, ArgumentSignatures argumentSignatures, boolean signedPreview, LastSeenMessages.Update lastSeenMessages
) implements Packet<ServerGamePacketListener> {
    public ServerboundChatCommandPacket {
        command = StringUtil.trimChatMessage(command);
    }

    public ServerboundChatCommandPacket(FriendlyByteBuf buffer) {
        this(
            buffer.readUtf(256),
            buffer.readInstant(),
            buffer.readLong(),
            new ArgumentSignatures(buffer),
            buffer.readBoolean(),
            new LastSeenMessages.Update(buffer)
        );
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.command, 256);
        buffer.writeInstant(this.timeStamp);
        buffer.writeLong(this.salt);
        this.argumentSignatures.write(buffer);
        buffer.writeBoolean(this.signedPreview);
        this.lastSeenMessages.write(buffer);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ServerGamePacketListener handler) {
        handler.handleChatCommand(this);
    }
}

