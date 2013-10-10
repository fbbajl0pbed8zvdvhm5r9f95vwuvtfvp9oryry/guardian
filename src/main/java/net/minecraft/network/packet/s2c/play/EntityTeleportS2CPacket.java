package net.minecraft.network.packet.s2c.play;

import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class EntityTeleportS2CPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public byte yaw;
    public byte pitch;

    public EntityTeleportS2CPacket() {
    }

    public EntityTeleportS2CPacket(Entity var1) {
        this.id = var1.getNetworkId();
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
    }

    public EntityTeleportS2CPacket(int var1, int var2, int var3, int var4, byte var5, byte var6) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.yaw = var5;
        this.pitch = var6;
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
    }

    public void handle(ClientPlayPacketHandler var1) {
        var1.handleEntityTeleport(this);
    }
}

