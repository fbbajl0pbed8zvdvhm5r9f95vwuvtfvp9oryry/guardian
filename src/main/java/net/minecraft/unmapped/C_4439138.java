package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.InteractionHand;

public class C_4439138 implements Packet<ClientPlayPacketHandler> {
    private InteractionHand f_6785975;

    public C_4439138() {
    }

    public C_4439138(InteractionHand interactionHand) {
        this.f_6785975 = interactionHand;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_6785975 = packetByteBuf.readEnum(InteractionHand.class);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.f_6785975);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_1893249(this);
    }

    @Environment(EnvType.CLIENT)
    public InteractionHand m_9190171() {
        return this.f_6785975;
    }
}

