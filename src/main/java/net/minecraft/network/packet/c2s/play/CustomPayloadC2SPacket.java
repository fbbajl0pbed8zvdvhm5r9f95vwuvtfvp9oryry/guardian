package net.minecraft.network.packet.c2s.play;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class CustomPayloadC2SPacket extends Packet {
    private String channel;
    private int length;
    private byte[] data;

    public CustomPayloadC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(String var1, ByteBuf var2) {
        this(var1, getBytes(var2));
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(String var1, byte[] var2) {
        this.channel = var1;
        this.data = var2;
        if (var2 != null) {
            this.length = var2.length;
            if (this.length >= 32767) {
                throw new IllegalArgumentException("Payload may not be larger than 32k");
            }
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.channel = var1.readString(20);
        this.length = var1.readShort();
        if (this.length > 0 && this.length < 32767) {
            this.data = new byte[this.length];
            var1.readBytes(this.data);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.channel);
        var1.writeShort((short)this.length);
        if (this.data != null) {
            var1.writeBytes(this.data);
        }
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

