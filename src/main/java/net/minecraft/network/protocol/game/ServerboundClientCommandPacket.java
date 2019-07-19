package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundClientCommandPacket implements Packet<ServerGamePacketListener> {
    private Action action;

    public ServerboundClientCommandPacket() {
    }

    public ServerboundClientCommandPacket(Action action) {
        this.action = action;
    }

    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.action = (Action)friendlyByteBuf.readEnum(Action.class);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) throws IOException {
        friendlyByteBuf.writeEnum(this.action);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleClientCommand(this);
    }

    public Action getAction() {
        return this.action;
    }

    public static enum Action {
        PERFORM_RESPAWN,
        REQUEST_STATS;
    }
}

