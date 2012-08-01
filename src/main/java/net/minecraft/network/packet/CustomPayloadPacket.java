package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.network.PacketHandler;

public class CustomPayloadPacket extends Packet {
    public String channel;
    public int size;
    public byte[] data;

    public CustomPayloadPacket() {
    }

    public CustomPayloadPacket(String var1, byte[] var2) {
        this.channel = var1;
        this.data = var2;
        if (var2 != null) {
            this.size = var2.length;
            if (this.size > 32767) {
                throw new IllegalArgumentException("Payload may not be larger than 32k");
            }
        }
    }

    @Override
    public void read(DataInputStream var1) {
        this.channel = readString(var1, 20);
        this.size = var1.readShort();
        if (this.size > 0 && this.size < 32767) {
            this.data = new byte[this.size];
            var1.readFully(this.data);
        }
    }

    @Override
    public void write(DataOutputStream var1) {
        writeString(this.channel, var1);
        var1.writeShort((short)this.size);
        if (this.data != null) {
            var1.write(this.data);
        }
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleCustomPayload(this);
    }

    @Override
    public int getSize() {
        return 2 + this.channel.length() * 2 + 2 + this.size;
    }
}

