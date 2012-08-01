package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.math.MathHelper;

public class EntityPositionChangeS2CPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public byte yaw;
    public byte pitch;

    public EntityPositionChangeS2CPacket() {
    }

    public EntityPositionChangeS2CPacket(Entity var1) {
        this.id = var1.id;
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
    }

    public EntityPositionChangeS2CPacket(int var1, int var2, int var3, int var4, byte var5, byte var6) {
        this.id = var1;
        this.x = var2;
        this.y = var3;
        this.z = var4;
        this.yaw = var5;
        this.pitch = var6;
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = (byte)var1.read();
        this.pitch = (byte)var1.read();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.write(this.yaw);
        var1.write(this.pitch);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntityPosition(this);
    }

    @Override
    public int getSize() {
        return 34;
    }

    @Override
    public boolean targetsEntity() {
        return true;
    }

    @Override
    public boolean targetsSameEntity(Packet var1) {
        EntityPositionChangeS2CPacket var2 = (EntityPositionChangeS2CPacket)var1;
        return var2.id == this.id;
    }
}

