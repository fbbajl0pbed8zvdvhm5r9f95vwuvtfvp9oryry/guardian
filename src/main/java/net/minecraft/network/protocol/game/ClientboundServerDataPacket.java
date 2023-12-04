package net.minecraft.network.protocol.game;

import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public class ClientboundServerDataPacket implements Packet<ClientGamePacketListener> {
    private final Component motd;
    private final Optional<byte[]> iconBytes;
    private final boolean enforcesSecureChat;

    public ClientboundServerDataPacket(Component motd, Optional<byte[]> iconBytes, boolean enforcesSecureChat) {
        this.motd = motd;
        this.iconBytes = iconBytes;
        this.enforcesSecureChat = enforcesSecureChat;
    }

    public ClientboundServerDataPacket(FriendlyByteBuf buffer) {
        this.motd = buffer.readComponentTrusted();
        this.iconBytes = buffer.readOptional(FriendlyByteBuf::readByteArray);
        this.enforcesSecureChat = buffer.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeComponent(this.motd);
        buffer.writeOptional(this.iconBytes, FriendlyByteBuf::writeByteArray);
        buffer.writeBoolean(this.enforcesSecureChat);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleServerData(this);
    }

    public Component getMotd() {
        return this.motd;
    }

    public Optional<byte[]> getIconBytes() {
        return this.iconBytes;
    }

    public boolean enforcesSecureChat() {
        return this.enforcesSecureChat;
    }
}

