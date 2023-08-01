package net.minecraft.network.protocol.common;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundResourcePackPacket implements Packet<ServerCommonPacketListener> {
    private final Action action;

    public ServerboundResourcePackPacket(Action action) {
        this.action = action;
    }

    public ServerboundResourcePackPacket(FriendlyByteBuf friendlyByteBuf) {
        this.action = (Action)friendlyByteBuf.readEnum(Action.class);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeEnum(this.action);
    }

    public void handle(ServerCommonPacketListener serverCommonPacketListener) {
        serverCommonPacketListener.handleResourcePackResponse(this);
    }

    public Action getAction() {
        return this.action;
    }

    public static enum Action {
        SUCCESSFULLY_LOADED,
        DECLINED,
        FAILED_DOWNLOAD,
        ACCEPTED;
    }
}

