package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class CustomPayloadS2CPacket implements Packet {
    private String channel;
    private PacketByteBuf payload;

    public CustomPayloadS2CPacket() {
    }

    public CustomPayloadS2CPacket(String var1, PacketByteBuf var2) {
        this.channel = var1;
        this.payload = var2;
        if (var2.writerIndex() > 1048576) {
            throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.channel = var1.readString(20);
        int var2 = var1.readableBytes();
        if (var2 >= 0 && var2 <= 1048576) {
            this.payload = new PacketByteBuf(var1.readBytes(var2));
        } else {
            throw new IOException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.channel);
        var1.writeBytes(this.payload);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onCustomPayload(this);
    }

    @Environment(EnvType.CLIENT)
    public String getChannel() {
        return this.channel;
    }

    @Environment(EnvType.CLIENT)
    public PacketByteBuf getPayload() {
        return this.payload;
    }
}

