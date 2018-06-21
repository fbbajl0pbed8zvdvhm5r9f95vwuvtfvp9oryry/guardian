package net.minecraft.network.packet.s2c.login;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientLoginPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.resource.Identifier;

public class CustomPayloadS2CPacket implements Packet<ClientLoginPacketHandler> {
    private int id;
    private Identifier channel;
    private PacketByteBuf data;

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.channel = packetByteBuf.readIdentifier();
        int i = packetByteBuf.readableBytes();
        if (i >= 0 && i <= 1048576) {
            this.data = new PacketByteBuf(packetByteBuf.readBytes(i));
        } else {
            throw new IOException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeIdentifier(this.channel);
        packetByteBuf.writeBytes(this.data.copy());
    }

    public void handle(ClientLoginPacketHandler clientLoginPacketHandler) {
        clientLoginPacketHandler.handleCustomPayload(this);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }
}

