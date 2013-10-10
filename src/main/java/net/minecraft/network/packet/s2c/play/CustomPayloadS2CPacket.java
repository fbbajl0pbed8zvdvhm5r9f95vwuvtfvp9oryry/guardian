package net.minecraft.network.packet.s2c.play;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class CustomPayloadS2CPacket extends Packet {
    public String channel;
    public int size;
    public byte[] data;

    public CustomPayloadS2CPacket() {
    }

    public CustomPayloadS2CPacket(String var1, ByteBuf var2) {
        this(var1, var2.array());
    }

    public CustomPayloadS2CPacket(String var1, byte[] var2) {
        this.channel = var1;
        this.data = var2;
        if (var2 != null) {
            this.size = var2.length;
            if (this.size >= 32767) {
                throw new IllegalArgumentException("Payload may not be larger than 32k");
            }
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.channel = var1.readString(20);
        this.size = var1.readShort();
        if (this.size > 0 && this.size < 32767) {
            this.data = new byte[this.size];
            var1.readBytes(this.data);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeString(this.channel);
        var1.writeShort((short)this.size);
        if (this.data != null) {
            var1.writeBytes(this.data);
        }
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleCustomPayload(this);
    }
}

