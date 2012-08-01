package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class CustomPayloadC2SPacket extends Packet {
    public String channel;
    public int field_2454;
    public byte[] field_2455;

    public CustomPayloadC2SPacket() {
    }

    public CustomPayloadC2SPacket(String var1, byte[] var2) {
        this.channel = var1;
        this.field_2455 = var2;
        if (var2 != null) {
            this.field_2454 = var2.length;
            if (this.field_2454 > 32767) {
                throw new IllegalArgumentException("Payload may not be larger than 32k");
            }
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.channel = getString(var1, 20);
        this.field_2454 = var1.readShort();
        if (this.field_2454 > 0 && this.field_2454 < 32767) {
            this.field_2455 = new byte[this.field_2454];
            var1.readFully(this.field_2455);
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        putString(this.channel, var1);
        var1.writeShort((short)this.field_2454);
        if (this.field_2455 != null) {
            var1.write(this.field_2455);
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onCustomPayload(this);
    }

    @Override
    public int getSize() {
        return 2 + this.channel.length() * 2 + 2 + this.field_2454;
    }
}

