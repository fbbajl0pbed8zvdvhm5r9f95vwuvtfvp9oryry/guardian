package net.minecraft.network.protocol.game;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundPingPacket implements Packet<ClientGamePacketListener> {
    private final int id;

    public ClientboundPingPacket(int id) {
        this.id = id;
    }

    public ClientboundPingPacket(FriendlyByteBuf buffer) {
        this.id = buffer.readInt();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(this.id);
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handlePing(this);
    }

    public int getId() {
        return this.id;
    }
}

