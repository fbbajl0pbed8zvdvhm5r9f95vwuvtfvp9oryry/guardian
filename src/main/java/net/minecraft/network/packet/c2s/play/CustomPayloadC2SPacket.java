package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class CustomPayloadC2SPacket implements Packet<ServerPlayPacketHandler> {
    private String channel;
    private PacketByteBuf data;

    public CustomPayloadC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(String string, PacketByteBuf packetByteBuf) {
        this.channel = string;
        this.data = packetByteBuf;
        if (packetByteBuf.writerIndex() > 32767) {
            throw new IllegalArgumentException("Payload may not be larger than 32767 bytes");
        }
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.channel = packetByteBuf.readString(20);
        int i = packetByteBuf.readableBytes();
        if (i >= 0 && i <= 32767) {
            this.data = new PacketByteBuf(packetByteBuf.readBytes(i));
        } else {
            throw new IOException("Payload may not be larger than 32767 bytes");
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeString(this.channel);
        packetByteBuf.writeBytes(this.data);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleCustomPayload(this);
        if (this.data != null) {
            this.data.release();
        }
    }

    public String getChannel() {
        return this.channel;
    }

    public PacketByteBuf getData() {
        return this.data;
    }
}

