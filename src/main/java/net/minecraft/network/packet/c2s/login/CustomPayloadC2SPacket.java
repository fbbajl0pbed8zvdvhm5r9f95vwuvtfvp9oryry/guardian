package net.minecraft.network.packet.c2s.login;

import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerLoginPacketHandler;

public class CustomPayloadC2SPacket implements Packet<ServerLoginPacketHandler> {
    private int id;
    private PacketByteBuf data;

    public CustomPayloadC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(int i, @Nullable PacketByteBuf packetByteBuf) {
        this.id = i;
        this.data = packetByteBuf;
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        if (packetByteBuf.readBoolean()) {
            int i = packetByteBuf.readableBytes();
            if (i < 0 || i > 1048576) {
                throw new IOException("Payload may not be larger than 1048576 bytes");
            }

            this.data = new PacketByteBuf(packetByteBuf.readBytes(i));
        } else {
            this.data = null;
        }
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        if (this.data != null) {
            packetByteBuf.writeBoolean(true);
            packetByteBuf.writeBytes(this.data.copy());
        } else {
            packetByteBuf.writeBoolean(false);
        }
    }

    public void handle(ServerLoginPacketHandler serverLoginPacketHandler) {
        serverLoginPacketHandler.handleCustomPayload(this);
    }
}

