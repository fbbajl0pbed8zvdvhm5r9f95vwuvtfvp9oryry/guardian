package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class BeaconC2SPacket implements Packet<ServerPlayPacketHandler> {
    private int primaryEffect;
    private int secondaryEffect;

    public BeaconC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public BeaconC2SPacket(int i, int j) {
        this.primaryEffect = i;
        this.secondaryEffect = j;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.primaryEffect = packetByteBuf.readVarInt();
        this.secondaryEffect = packetByteBuf.readVarInt();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.primaryEffect);
        packetByteBuf.writeVarInt(this.secondaryEffect);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleBeacon(this);
    }

    public int getPrimaryEffect() {
        return this.primaryEffect;
    }

    public int getSecondaryEffect() {
        return this.secondaryEffect;
    }
}

