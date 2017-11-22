package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class GameEventS2CPacket implements Packet<ClientPlayPacketHandler> {
    public static final String[] EVENT_MESSAGES = new String[]{"block.minecraft.bed.not_valid"};
    private int event;
    private float data;

    public GameEventS2CPacket() {
    }

    public GameEventS2CPacket(int i, float f) {
        this.event = i;
        this.data = f;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.event = packetByteBuf.readUnsignedByte();
        this.data = packetByteBuf.readFloat();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeByte(this.event);
        packetByteBuf.writeFloat(this.data);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleGameEvent(this);
    }

    @Environment(EnvType.CLIENT)
    public int getEvent() {
        return this.event;
    }

    @Environment(EnvType.CLIENT)
    public float getData() {
        return this.data;
    }
}

