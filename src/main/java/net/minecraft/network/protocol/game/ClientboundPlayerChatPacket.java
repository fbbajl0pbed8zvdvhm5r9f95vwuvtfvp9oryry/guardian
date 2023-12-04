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

public record ClientboundPlayerChatPacket(
    UUID sender,
    int index,
    @Nullable MessageSignature signature,
    SignedMessageBody.Packed body,
    @Nullable Component unsignedContent,
    FilterMask filterMask,
    ChatType.BoundNetwork chatType
) implements Packet<ClientGamePacketListener> {
    public ClientboundPlayerChatPacket(FriendlyByteBuf buffer) {
        this(
            buffer.readUUID(),
            buffer.readVarInt(),
            buffer.readNullable(MessageSignature::read),
            new SignedMessageBody.Packed(buffer),
            buffer.readNullable(FriendlyByteBuf::readComponentTrusted),
            FilterMask.read(buffer),
            new ChatType.BoundNetwork(buffer)
        );
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUUID(this.sender);
        buffer.writeVarInt(this.index);
        buffer.writeNullable(this.signature, MessageSignature::write);
        this.body.write(buffer);
        buffer.writeNullable(this.unsignedContent, FriendlyByteBuf::writeComponent);
        FilterMask.write(buffer, this.filterMask);
        this.chatType.write(buffer);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handlePlayerChat(this);
    }

    /**
     * Whether decoding errors will be ignored for this packet.
     */
    @Override
    public boolean isSkippable() {
        return true;
    }
}

