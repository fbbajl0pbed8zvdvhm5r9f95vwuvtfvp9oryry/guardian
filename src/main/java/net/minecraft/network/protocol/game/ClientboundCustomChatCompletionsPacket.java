package net.minecraft.network.protocol.game;

import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public record ClientboundCustomChatCompletionsPacket(Action action, List<String> entries) implements Packet<ClientGamePacketListener> {
    public ClientboundCustomChatCompletionsPacket(FriendlyByteBuf friendlyByteBuf) {
        this((Action)friendlyByteBuf.readEnum(Action.class), friendlyByteBuf.readList(FriendlyByteBuf::readUtf));
    }

    public ClientboundCustomChatCompletionsPacket(Action action, List<String> list) {
        this.action = action;
        this.entries = list;
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeEnum(this.action);
        friendlyByteBuf.writeCollection(this.entries, FriendlyByteBuf::writeUtf);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleCustomChatCompletions(this);
    }

    public Action action() {
        return this.action;
    }

    public List<String> entries() {
        return this.entries;
    }

    public static enum Action {
        ADD,
        REMOVE,
        SET;
    }
}

