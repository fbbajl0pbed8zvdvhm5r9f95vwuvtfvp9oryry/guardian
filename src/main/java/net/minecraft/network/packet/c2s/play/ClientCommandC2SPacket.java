package net.minecraft.network.packet.c2s.play;

import java.io.DataInput;
import java.io.DataOutput;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ClientCommandC2SPacket extends Packet {
    public int id;
    public int command;
    public int field_6707;

    public ClientCommandC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientCommandC2SPacket(Entity var1, int var2) {
        this(var1, var2, 0);
    }

    @Environment(EnvType.CLIENT)
    public ClientCommandC2SPacket(Entity var1, int var2, int var3) {
        this.id = var1.id;
        this.command = var2;
        this.field_6707 = var3;
    }

    @Override
    public void read(DataInput var1) {
        this.id = var1.readInt();
        this.command = var1.readByte();
        this.field_6707 = var1.readInt();
    }

    @Override
    public void write(DataOutput var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.command);
        var1.writeInt(this.field_6707);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onClientCommand(this);
    }

    @Override
    public int getSize() {
        return 9;
    }
}

