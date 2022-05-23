package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import org.jetbrains.annotations.Nullable;

public record ClientboundChatPreviewPacket(int queryId, @Nullable Component preview) implements Packet<ClientGamePacketListener> {
    public ClientboundChatPreviewPacket(FriendlyByteBuf friendlyByteBuf) {
        this(friendlyByteBuf.readInt(), (Component)friendlyByteBuf.readNullable(FriendlyByteBuf::readComponent));
    }

    public ClientboundChatPreviewPacket(int i, @Nullable Component component) {
        this.queryId = i;
        this.preview = component;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeInt(this.queryId);
        friendlyByteBuf.writeNullable(this.preview, FriendlyByteBuf::writeComponent);
    }

    public boolean isSkippable() {
        return true;
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleChatPreview(this);
    }

    public int queryId() {
        return this.queryId;
    }

    public @Nullable Component preview() {
        return this.preview;
    }
}

