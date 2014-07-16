package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class CustomPayloadC2SPacket implements Packet {
    private String channel;
    private byte[] data;

    public CustomPayloadC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(String var1, PacketByteBuf var2) {
        this(var1, var2.getBytes());
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(String var1, byte[] var2) {
        this.channel = var1;
        this.data = var2;
        if (var2.length > 32767) {
            throw new IllegalArgumentException("Payload may not be larger than 32767 bytes");
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.channel = var1.readString(20);
        int var2 = var1.readVarInt();
        if (var2 >= 0 && var2 <= 32767) {
            this.data = new byte[var2];
            var1.readBytes(this.data);
        } else {
            throw new IOException("Payload may not be larger than 32767 bytes");
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.channel);
        var1.writeVarInt(this.data.length);
        var1.writeBytes(this.data);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handleCustomPayload(this);
    }

    public String getChannel() {
        return this.channel;
    }

    public byte[] getData() {
        return this.data;
    }
}

