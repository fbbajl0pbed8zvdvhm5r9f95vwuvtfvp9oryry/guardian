package net.minecraft.network.protocol.game;

import java.io.IOException;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

public class ClientboundChatPacket implements Packet<ClientGamePacketListener> {
    private Component message;
    private ChatType type;
    private UUID sender;

    public ClientboundChatPacket() {
    }

    public ClientboundChatPacket(Component message, ChatType type, UUID sender) {
        this.message = message;
        this.type = type;
        this.sender = sender;
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.message = friendlyByteBuf.readComponent();
        this.type = ChatType.getForIndex(friendlyByteBuf.readByte());
        this.sender = friendlyByteBuf.readUUID();
    }

    /**
     * Writes the raw packet data to the data stream.
     */
    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeComponent(this.message);
        buffer.writeByte(this.type.getIndex());
        buffer.writeUUID(this.sender);
    }

    /**
     * Passes this Packet on to the NetHandler for processing.
     */
    public void handle(ClientGamePacketListener handler) {
        handler.handleChat(this);
    }

    @Environment(EnvType.CLIENT)
    public Component getMessage() {
        return this.message;
    }

    public boolean isSystem() {
        return this.type == ChatType.SYSTEM || this.type == ChatType.GAME_INFO;
    }

    public ChatType getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public UUID getSender() {
        return this.sender;
    }

    /**
     * Whether decoding errors will be ignored for this packet.
     */
    @Override
    public boolean isSkippable() {
        return true;
    }
}

