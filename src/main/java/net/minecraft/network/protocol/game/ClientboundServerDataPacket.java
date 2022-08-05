package net.minecraft.network.protocol.game;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public class ClientboundServerDataPacket implements Packet<ClientGamePacketListener> {
    private final Optional<Component> motd;
    private final Optional<String> iconBase64;
    private final boolean previewsChat;
    private final boolean enforcesSecureChat;

    public ClientboundServerDataPacket(@Nullable Component motd, @Nullable String iconBase64, boolean previewsChat, boolean enforcesSecureChat) {
        this.motd = Optional.ofNullable(motd);
        this.iconBase64 = Optional.ofNullable(iconBase64);
        this.previewsChat = previewsChat;
        this.enforcesSecureChat = enforcesSecureChat;
    }

    public ClientboundServerDataPacket(FriendlyByteBuf buffer) {
        this.motd = buffer.readOptional(FriendlyByteBuf::readComponent);
        this.iconBase64 = buffer.readOptional(FriendlyByteBuf::readUtf);
        this.previewsChat = buffer.readBoolean();
        this.enforcesSecureChat = buffer.readBoolean();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeOptional(this.motd, FriendlyByteBuf::writeComponent);
        buffer.writeOptional(this.iconBase64, FriendlyByteBuf::writeUtf);
        buffer.writeBoolean(this.previewsChat);
        buffer.writeBoolean(this.enforcesSecureChat);
    }

    /**
     * Passes this Packet on to the PacketListener for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleServerData(this);
    }

    public Optional<Component> getMotd() {
        return this.motd;
    }

    public Optional<String> getIconBase64() {
        return this.iconBase64;
    }

    public boolean previewsChat() {
        return this.previewsChat;
    }

    public boolean enforcesSecureChat() {
        return this.enforcesSecureChat;
    }
}

