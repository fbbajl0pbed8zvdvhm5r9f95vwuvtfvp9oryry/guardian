package net.minecraft.network.packet.c2s.play;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class ClientStatusC2SPacket extends Packet {
    private ClientStatusC2SPacket__Status status;

    public ClientStatusC2SPacket() {
    }

    public ClientStatusC2SPacket(ClientStatusC2SPacket__Status var1) {
        this.status = var1;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.status = ClientStatusC2SPacket__Status.m_78712938()[var1.readUnsignedByte() % ClientStatusC2SPacket__Status.m_78712938().length];
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(ClientStatusC2SPacket__Status.m_56016962(this.status));
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleClientStatus(this);
    }

    public ClientStatusC2SPacket__Status getStatus() {
        return this.status;
    }
}

