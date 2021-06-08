package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundPongPacket implements Packet<ServerGamePacketListener> {
    private final int id;

    public ServerboundPongPacket(int id) {
        this.id = id;
    }

    public ServerboundPongPacket(FriendlyByteBuf buffer) {
        this.id = buffer.readInt();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(this.id);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handlePong(this);
    }

    public int getId() {
        return this.id;
    }
}

