package net.minecraft.network.packet.c2s.play;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ServerPlayPacketListener;
import net.minecraft.util.PacketByteBuf;

public class CustomPayloadC2SPacket extends Packet {
    private String channel;
    private int field_2454;
    private byte[] field_2455;

    public CustomPayloadC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(String var1, ByteBuf var2) {
        this(var1, var2.array());
    }

    @Environment(EnvType.CLIENT)
    public CustomPayloadC2SPacket(String var1, byte[] var2) {
        this.channel = var1;
        this.field_2455 = var2;
        if (var2 != null) {
            this.field_2454 = var2.length;
            if (this.field_2454 >= 32767) {
                throw new IllegalArgumentException("Payload may not be larger than 32k");
            }
        }
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.channel = var1.readString(20);
        this.field_2454 = var1.readShort();
        if (this.field_2454 > 0 && this.field_2454 < 32767) {
            this.field_2455 = new byte[this.field_2454];
            var1.readBytes(this.field_2455);
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.method_7423(this.channel);
        var1.writeShort((short)this.field_2454);
        if (this.field_2455 != null) {
            var1.writeBytes(this.field_2455);
        }
    }

    public void apply(ServerPlayPacketListener var1) {
        var1.onCustomPayload(this);
    }

    public String getChannel() {
        return this.channel;
    }

    public byte[] method_7981() {
        return this.field_2455;
    }
}

