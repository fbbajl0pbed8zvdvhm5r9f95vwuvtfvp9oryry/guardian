package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CustomPayloadS2CPacket implements Packet {
    private String channel;
    private byte[] data;

    public CustomPayloadS2CPacket() {
    }

    public CustomPayloadS2CPacket(String var1, PacketByteBuf var2) {
        this(var1, var2.getBytes());
    }

    public CustomPayloadS2CPacket(String var1, byte[] var2) {
        this.channel = var1;
        this.data = var2;
        if (var2.length > 1048576) {
            throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.channel = var1.readString(20);
        int var2 = var1.readVarInt();
        if (var2 >= 0 && var2 <= 1048576) {
            this.data = new byte[var2];
            var1.readBytes(this.data);
        } else {
            throw new IOException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.channel);
        var1.writeVarInt(this.data.length);
        var1.writeBytes(this.data);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleCustomPayload(this);
    }

    @Environment(EnvType.CLIENT)
    public String getChannel() {
        return this.channel;
    }

    @Environment(EnvType.CLIENT)
    public byte[] getData() {
        return this.data;
    }
}

