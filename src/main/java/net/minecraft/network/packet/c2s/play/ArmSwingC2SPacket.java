package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;
import net.minecraft.world.InteractionHand;

public class ArmSwingC2SPacket implements Packet<ServerPlayPacketHandler> {
    private InteractionHand hand;

    public ArmSwingC2SPacket() {
    }

    public ArmSwingC2SPacket(InteractionHand interactionHand) {
        this.hand = interactionHand;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.hand = packetByteBuf.readEnum(InteractionHand.class);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeEnum(this.hand);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleArmSwing(this);
    }

    public InteractionHand getHand() {
        return this.hand;
    }
}

