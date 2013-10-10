package net.minecraft.network.packet.c2s.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.network.handler.ServerPlayPacketHandler;

public class PlayerHandActionC2SPacket extends Packet {
    public int x;
    public int y;
    public int z;
    public int face;
    public int action;

    public PlayerHandActionC2SPacket() {
    }

    @Environment(EnvType.CLIENT)
    public PlayerHandActionC2SPacket(int var1, int var2, int var3, int var4, int var5) {
        this.action = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.face = var5;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.action = var1.readUnsignedByte();
        this.x = var1.readInt();
        this.y = var1.readUnsignedByte();
        this.z = var1.readInt();
        this.face = var1.readUnsignedByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeByte(this.action);
        var1.writeInt(this.x);
        var1.writeByte(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.face);
    }

    public void handle(ServerPlayPacketHandler var1) {
        var1.handlePlayerHandAction(this);
    }
}

