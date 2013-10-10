package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;

public class PlayerSleepS2CPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public int action;

    public PlayerSleepS2CPacket() {
    }

    public PlayerSleepS2CPacket(Entity var1, int var2, int var3, int var4, int var5) {
        this.action = var2;
        this.x = var3;
        this.y = var4;
        this.z = var5;
        this.id = var1.getNetworkId();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.action = var1.readByte();
        this.x = var1.readInt();
        this.y = var1.readByte();
        this.z = var1.readInt();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.action);
        var1.writeInt(this.x);
        var1.writeByte(this.y);
        var1.writeInt(this.z);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handlePlayerSleep(this);
    }
}

