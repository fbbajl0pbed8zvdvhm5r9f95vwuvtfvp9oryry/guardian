package net.minecraft.network.protocol.login;

import java.util.Optional;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.entity.player.ProfilePublicKey;

public record ServerboundHelloPacket(String name, Optional<ProfilePublicKey> publicKey) implements Packet<ServerLoginPacketListener> {
    public ServerboundHelloPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUtf(16), friendlyByteBuf.readOptional((friendlyByteBufx) -> {
            return (ProfilePublicKey)friendlyByteBufx.readWithCodec(ProfilePublicKey.CODEC);
        }));
    }

    public ServerboundHelloPacket(String string, Optional<ProfilePublicKey> optional) {
        this.name = string;
        this.publicKey = optional;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUtf(this.name, 16);
        friendlyByteBuf.writeOptional(this.publicKey, (friendlyByteBufx, profilePublicKey) -> {
            friendlyByteBufx.writeWithCodec(ProfilePublicKey.CODEC, profilePublicKey);
        });
    }

    public void handle(ServerLoginPacketListener serverLoginPacketListener) {
        serverLoginPacketListener.handleHello(this);
    }

    public String name() {
        return this.name;
    }

    public Optional<ProfilePublicKey> publicKey() {
        return this.publicKey;
    }
}

