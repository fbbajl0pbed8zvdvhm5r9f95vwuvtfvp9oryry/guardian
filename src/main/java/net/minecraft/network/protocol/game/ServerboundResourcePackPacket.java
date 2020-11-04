package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundResourcePackPacket implements Packet<ServerGamePacketListener> {
    private Action action;

    public ServerboundResourcePackPacket() {
    }

    public ServerboundResourcePackPacket(Action action) {
        this.action = action;
    }

    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.action = (Action)friendlyByteBuf.readEnum(Action.class);
    }

    public void write(FriendlyByteBuf friendlyByteBuf) throws IOException {
        friendlyByteBuf.writeEnum(this.action);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleResourcePackResponse(this);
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

