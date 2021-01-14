package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ClientboundContainerAckPacket implements Packet<ClientGamePacketListener> {
    private int containerId;
    private short uid;
    private boolean accepted;

    public ClientboundContainerAckPacket() {
    }

    public ClientboundContainerAckPacket(int i, short s, boolean bl) {
        this.containerId = i;
        this.uid = s;
        this.accepted = bl;
    }

    public void handle(ClientGamePacketListener clientGamePacketListener) {
        clientGamePacketListener.handleContainerAck(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.containerId = friendlyByteBuf.readUnsignedByte();
        this.uid = friendlyByteBuf.readShort();
        this.accepted = friendlyByteBuf.readBoolean();
    }

    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeByte(this.containerId);
        buffer.writeShort(this.uid);
        buffer.writeBoolean(this.accepted);
    }

    @Environment(EnvType.CLIENT)
    public int getContainerId() {
        return this.containerId;
    }

    @Environment(EnvType.CLIENT)
    public short getUid() {
        return this.uid;
    }

    @Environment(EnvType.CLIENT)
    public boolean isAccepted() {
        return this.accepted;
    }
}

