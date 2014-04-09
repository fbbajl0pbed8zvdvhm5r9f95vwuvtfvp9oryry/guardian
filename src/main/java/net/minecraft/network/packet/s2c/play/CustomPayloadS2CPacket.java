package net.minecraft.network.packet.s2c.play;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class CustomPayloadS2CPacket extends Packet {
    private String channel;
    private byte[] payload;

    public CustomPayloadS2CPacket() {
    }

    public CustomPayloadS2CPacket(String var1, ByteBuf var2) {
        this(var1, var2.array());
    }

    public CustomPayloadS2CPacket(String var1, byte[] var2) {
        this.channel = var1;
        this.payload = var2;
        if (var2.length >= 1048576) {
            throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.channel = var1.readString(20);
        this.payload = new byte[var1.readUnsignedShort()];
        var1.readBytes(this.payload);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(this.channel);
        var1.writeShort(this.payload.length);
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
    public byte[] getPayload() {
        return this.payload;
    }
}

