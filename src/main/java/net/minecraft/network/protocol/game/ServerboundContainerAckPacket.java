package net.minecraft.network.protocol.game;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;

public class ServerboundContainerAckPacket implements Packet<ServerGamePacketListener> {
    private int containerId;
    private short uid;
    private boolean accepted;

    public ServerboundContainerAckPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ServerboundContainerAckPacket(int i, short s, boolean bl) {
        this.containerId = i;
        this.uid = s;
        this.accepted = bl;
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleContainerAck(this);
    }

    @Override
    public void read(FriendlyByteBuf friendlyByteBuf) throws IOException {
        this.containerId = friendlyByteBuf.readByte();
        this.uid = friendlyByteBuf.readShort();
        this.accepted = friendlyByteBuf.readByte() != 0;
    }

    @Override
    public void write(FriendlyByteBuf buffer) throws IOException {
        buffer.writeByte(this.containerId);
        buffer.writeShort(this.uid);
        buffer.writeByte(this.accepted ? 1 : 0);
    }

    public int getContainerId() {
        return this.containerId;
    }

    public short getUid() {
        return this.uid;
    }
}

