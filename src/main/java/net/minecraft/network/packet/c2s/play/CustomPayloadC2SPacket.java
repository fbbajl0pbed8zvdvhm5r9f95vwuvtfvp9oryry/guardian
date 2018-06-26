package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class CustomPayloadC2SPacket implements Packet<ServerPlayPacketHandler> {
    public static final Identifier BRAND = new Identifier("minecraft:brand");
    private Identifier channel;
    private PacketByteBuf data;

    public CustomPayloadC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(Identifier identifier, PacketByteBuf packetByteBuf) {
        this.channel = identifier;
        this.data = packetByteBuf;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.channel = packetByteBuf.readIdentifier();
        int i = packetByteBuf.readableBytes();
        if (i >= 0 && i <= 32767) {
            this.data = new PacketByteBuf(packetByteBuf.readBytes(i));
        } else {
            throw new IOException("Payload may not be larger than 32767 bytes");
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeIdentifier(this.channel);
        packetByteBuf.writeBytes(this.data);
    }

    public void handle(ServerPlayPacketHandler serverPlayPacketHandler) {
        serverPlayPacketHandler.handleCustomPayload(this);
        if (this.data != null) {
            this.data.release();
        }
    }
}

