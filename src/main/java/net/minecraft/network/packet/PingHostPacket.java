package net.minecraft.network.packet;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketHandler;

public class PingHostPacket extends Packet {
    private static final int ID = new CustomPayloadPacket().getId();
    public int protocol;
    public String address;
    public int port;

    public PingHostPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PingHostPacket(int var1, String var2, int var3) {
        this.protocol = var1;
        this.address = var2;
        this.port = var3;
    }

    @Override
    public void read(DataInput var1) {
        try {
            this.protocol = var1.readByte();

            try {
                var1.readByte();
                readString(var1, 255);
                var1.readShort();
                this.protocol = var1.readByte();
                if (this.protocol >= 73) {
                    this.address = readString(var1, 255);
                    this.port = var1.readInt();
                }
            } catch (Throwable var3) {
                this.address = "";
            }
        } catch (Throwable var4) {
            this.protocol = 0;
            this.address = "";
        }
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeByte(1);
        var1.writeByte(ID);
        Packet.writeString("MC|PingHost", var1);
        var1.writeShort(3 + 2 * this.address.length() + 4);
        var1.writeByte(this.protocol);
        Packet.writeString(this.address, var1);
        var1.writeInt(this.port);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handlePingHost(this);
    }

    @Override
    public int getSize() {
        return 3 + this.address.length() * 2 + 4;
    }

    public boolean m_66003000() {
        return this.protocol == 0;
    }
}

