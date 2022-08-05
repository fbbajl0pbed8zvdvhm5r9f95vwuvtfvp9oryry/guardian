package net.minecraft.network.protocol.login;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.player.ProfilePublicKey;

public record ServerboundHelloPacket(String name, Optional<ProfilePublicKey.Data> publicKey, Optional<UUID> profileId)
    implements Packet<ServerLoginPacketListener> {
    public ServerboundHelloPacket(FriendlyByteBuf buffer) {
        this(buffer.readUtf(16), buffer.readOptional(ProfilePublicKey.Data::new), buffer.readOptional(FriendlyByteBuf::readUUID));
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.name, 16);
        buffer.writeOptional(this.publicKey, (friendlyByteBuf2, data) -> data.write(buffer));
        buffer.writeOptional(this.profileId, FriendlyByteBuf::writeUUID);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ServerLoginPacketListener handler) {
        handler.handleHello(this);
    }
}

