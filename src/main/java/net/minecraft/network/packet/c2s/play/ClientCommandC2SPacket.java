package net.minecraft.network.packet.c2s.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;

public class ClientCommandC2SPacket extends Packet {
    public int id;
    public int command;

    public ClientCommandC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public ClientCommandC2SPacket(Entity var1, int var2) {
        this.id = var1.id;
        this.command = var2;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.command = var1.readByte();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.command);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onClientCommand(this);
    }

    @Override
    public int getSize() {
        return 5;
    }
}

