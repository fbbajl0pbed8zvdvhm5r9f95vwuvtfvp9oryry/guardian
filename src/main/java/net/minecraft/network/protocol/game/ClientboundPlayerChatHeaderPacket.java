package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.network.chat.SignedMessageHeader;
import net.minecraft.network.protocol.Packet;

public record ClientboundPlayerChatHeaderPacket(SignedMessageHeader header, MessageSignature headerSignature, byte[] bodyDigest)
    implements Packet<ClientGamePacketListener> {
    public ClientboundPlayerChatHeaderPacket(PlayerChatMessage message) {
        this(message.signedHeader(), message.headerSignature(), message.signedBody().hash().asBytes());
    }

    public ClientboundPlayerChatHeaderPacket(FriendlyByteBuf buffer) {
        this(new SignedMessageHeader(buffer), new MessageSignature(buffer), buffer.readByteArray());
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        this.header.write(buffer);
        this.headerSignature.write(buffer);
        buffer.writeByteArray(this.bodyDigest);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handlePlayerChatHeader(this);
    }
}

