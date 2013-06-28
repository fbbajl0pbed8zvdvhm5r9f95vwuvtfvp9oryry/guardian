package net.minecraft.network.packet.s2c.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class PlayerListS2CPacket extends Packet {
    public String field_2597;
    public boolean field_2598;
    public int field_2599;

    public PlayerListS2CPacket() {
    }

    public PlayerListS2CPacket(String var1, boolean var2, int var3) {
        this.field_2597 = var1;
        this.field_2598 = var2;
        this.field_2599 = var3;
    }

    @Override
    public void read(DataInput var1) {
        this.field_2597 = readString(var1, 16);
        this.field_2598 = var1.readByte() != 0;
        this.field_2599 = var1.readShort();
    }

    @Override
    public void write(DataOutput var1) {
        writeString(this.field_2597, var1);
        var1.writeByte(this.field_2598 ? 1 : 0);
        var1.writeShort(this.field_2599);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onPlayerList(this);
    }

    @Override
    public int getSize() {
        return this.field_2597.length() + 2 + 1 + 2;
    }
}

