package net.minecraft.network.packet;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketHandler;
import net.minecraft.util.math.MathHelper;

public class EntityTeleportPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public byte yaw;
    public byte pitch;

    public EntityTeleportPacket() {
    }

    public EntityTeleportPacket(Entity var1) {
        this.id = var1.networkId;
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
    }

    public EntityTeleportPacket(int var1, int var2, int var3, int var4, byte var5, byte var6) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.yaw = var5;
        this.pitch = var6;
    }

    @Override
    public void read(DataInputStream var1) {
        this.id = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = (byte)var1.read();
        this.pitch = (byte)var1.read();
    }

    @Override
    public void write(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.write(this.yaw);
        var1.write(this.pitch);
    }

    @Override
    public void handle(PacketHandler var1) {
        var1.handleEntityTeleport(this);
    }

    @Override
    public int getSize() {
        return 34;
    }

    @Override
    public boolean checkForDuplicates() {
        return true;
    }

    @Override
    public boolean is(Packet var1) {
        EntityTeleportPacket var2 = (EntityTeleportPacket)var1;
        return var2.id == this.id;
    }
}

