package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CustomPayloadS2CPacket implements Packet<ClientPlayPacketHandler> {
    private String channel;
    private PacketByteBuf data;

    public CustomPayloadS2CPacket() {
    }

    public CustomPayloadS2CPacket(String string, PacketByteBuf packetByteBuf) {
        this.channel = string;
        this.data = packetByteBuf;
        if (packetByteBuf.writerIndex() > 1048576) {
            throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.channel = packetByteBuf.readString(20);
        int i = packetByteBuf.readableBytes();
        if (i >= 0 && i <= 1048576) {
            this.data = new PacketByteBuf(packetByteBuf.readBytes(i));
        } else {
            throw new IOException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.channel);
        packetByteBuf.writeBytes(this.data.copy());
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleCustomPayload(this);
    }

    @Environment(EnvType.CLIENT)
    public String getChannel() {
        return this.channel;
    }

    @Environment(EnvType.CLIENT)
    public PacketByteBuf getData() {
        return new PacketByteBuf(this.data.copy());
    }
}

