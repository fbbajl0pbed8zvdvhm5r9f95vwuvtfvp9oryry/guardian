package net.minecraft.unmapped;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.world.InteractionHand;

public class C_95129113 implements Packet<ClientPlayPacketHandler> {
    private InteractionHand f_61198948;

    public C_95129113() {
    }

    public C_95129113(InteractionHand interactionHand) {
        this.f_61198948 = interactionHand;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.f_61198948 = packetByteBuf.readEnum(InteractionHand.class);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.f_61198948);
    }

    public void m_79979408(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.m_94843379(this);
    }

    @Environment(EnvType.CLIENT)
    public InteractionHand m_39266399() {
        return this.f_61198948;
    }
}

