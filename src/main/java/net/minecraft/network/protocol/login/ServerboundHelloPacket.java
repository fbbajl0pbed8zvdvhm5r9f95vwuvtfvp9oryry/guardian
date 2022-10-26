package net.minecraft.network.protocol.login;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ServerboundHelloPacket(String name, Optional<UUID> profileId) implements Packet<ServerLoginPacketListener> {
    public ServerboundHelloPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUtf(16), friendlyByteBuf.readOptional(FriendlyByteBuf::readUUID));
    }

    public ServerboundHelloPacket(String string, Optional<UUID> optional) {
        this.name = string;
        this.profileId = optional;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUtf(this.name, 16);
        friendlyByteBuf.writeOptional(this.profileId, FriendlyByteBuf::writeUUID);
    }

    public void handle(ServerLoginPacketListener serverLoginPacketListener) {
        serverLoginPacketListener.handleHello(this);
    }

    public String name() {
        return this.name;
    }

    public Optional<UUID> profileId() {
        return this.profileId;
    }
}

