package net.minecraft.network.protocol.login;

import java.util.Optional;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.RemoteChatSession;
import net.minecraft.network.protocol.Packet;

public record ServerboundHelloPacket(String name, RemoteChatSession.Data chatSession, Optional<UUID> profileId) implements Packet<ServerLoginPacketListener> {
    public ServerboundHelloPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readUtf(16), RemoteChatSession.Data.read(friendlyByteBuf), friendlyByteBuf.readOptional(FriendlyByteBuf::readUUID));
    }

    public ServerboundHelloPacket(String string, RemoteChatSession.Data data, Optional<UUID> optional) {
        this.name = string;
        this.chatSession = data;
        this.profileId = optional;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeUtf(this.name, 16);
        RemoteChatSession.Data.write(friendlyByteBuf, this.chatSession);
        friendlyByteBuf.writeOptional(this.profileId, FriendlyByteBuf::writeUUID);
    }

    public void handle(ServerLoginPacketListener serverLoginPacketListener) {
        serverLoginPacketListener.handleHello(this);
    }

    public String name() {
        return this.name;
    }

    public RemoteChatSession.Data chatSession() {
        return this.chatSession;
    }

    public Optional<UUID> profileId() {
        return this.profileId;
    }
}

