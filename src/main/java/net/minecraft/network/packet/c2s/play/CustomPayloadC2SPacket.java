package net.minecraft.network.packet.c2s.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class CustomPayloadC2SPacket implements Packet {
    private String channel;
    private PacketByteBuf payload;

    public CustomPayloadC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(String var1, PacketByteBuf var2) {
        this.channel = var1;
        this.payload = var2;
        if (var2.writerIndex() > 32767) {
            throw new IllegalArgumentException("Payload may not be larger than 32767 bytes");
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.channel = var1.readString(20);
        int var2 = var1.readableBytes();
        if (var2 >= 0 && var2 <= 32767) {
            this.payload = new PacketByteBuf(var1.readBytes(var2));
        } else {
            throw new IOException("Payload may not be larger than 32767 bytes");
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.channel);
        var1.writeBytes(this.payload);
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onCustomPayload(this);
    }

    public String getChannel() {
        return this.channel;
    }

    public PacketByteBuf getPayload() {
        return this.payload;
    }
}

