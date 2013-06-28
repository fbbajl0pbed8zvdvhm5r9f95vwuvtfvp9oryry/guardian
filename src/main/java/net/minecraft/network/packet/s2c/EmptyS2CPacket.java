package net.minecraft.network.packet.s2c;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;

public class EmptyS2CPacket extends Packet {
    private static final int field_6706 = new CustomPayloadC2SPacket().getPacketId();
    public int field_5274;
    public String field_6704;
    public int field_6705;

    public EmptyS2CPacket() {
    }

    @Environment(EnvType.CLIENT)
    public EmptyS2CPacket(int var1, String var2, int var3) {
        this.field_5274 = var1;
        this.field_6704 = var2;
        this.field_6705 = var3;
    }

    @Override
    public void read(DataInput var1) {
        try {
            var1.readByte();
            var1.readByte();
            readString(var1, 255);
            var1.readShort();
            this.field_5274 = var1.readByte();
            if (this.field_5274 >= 73) {
                this.field_6704 = readString(var1, 255);
                this.field_6705 = var1.readInt();
            }
        } catch (Throwable var3) {
            this.field_5274 = 0;
            this.field_6704 = "";
        }
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeByte(1);
        var1.writeByte(field_6706);
        Packet.writeString("MC|PingHost", var1);
        var1.writeShort(3 + 2 * this.field_6704.length() + 4);
        var1.writeByte(this.field_5274);
        Packet.writeString(this.field_6704, var1);
        var1.writeInt(this.field_6705);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.handleEmptyS2CPacket(this);
    }

    @Override
    public int getSize() {
        return 3 + this.field_6704.length() * 2 + 4;
    }

    public boolean method_6036() {
        return this.field_5274 == 0;
    }
}

