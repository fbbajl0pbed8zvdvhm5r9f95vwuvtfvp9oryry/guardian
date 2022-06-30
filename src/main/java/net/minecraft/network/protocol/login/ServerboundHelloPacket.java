package net.minecraft.network.protocol.login;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.player.ProfilePublicKey;

public record ServerboundHelloPacket(String name, Optional<ProfilePublicKey.Data> publicKey, Optional<UUID> profileId) implements Packet<ServerLoginPacketListener> {
    public ServerboundHelloPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUtf(16), friendlyByteBuf.readOptional(ProfilePublicKey.Data::new), friendlyByteBuf.readOptional(FriendlyByteBuf::readUUID));
    }

    public ServerboundHelloPacket(String string, Optional<ProfilePublicKey.Data> optional, Optional<UUID> optional2) {
        this.name = string;
        this.publicKey = optional;
        this.profileId = optional2;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUtf(this.name, 16);
        friendlyByteBuf.writeOptional(this.publicKey, (friendlyByteBuf2, data) -> {
            data.write(friendlyByteBuf);
        });
        friendlyByteBuf.writeOptional(this.profileId, FriendlyByteBuf::writeUUID);
    }

    public void handle(ServerLoginPacketListener serverLoginPacketListener) {
        serverLoginPacketListener.handleHello(this);
    }

    public String name() {
        return this.name;
    }

    public Optional<ProfilePublicKey.Data> publicKey() {
        return this.publicKey;
    }

    public Optional<UUID> profileId() {
        return this.profileId;
    }
}

