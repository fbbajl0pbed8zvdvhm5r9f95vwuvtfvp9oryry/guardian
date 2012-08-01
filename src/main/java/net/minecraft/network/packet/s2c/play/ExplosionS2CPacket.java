package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

public class ExplosionS2CPacket extends Packet {
    public double x;
    public double y;
    public double z;
    public float radius;
    public List affectedBlocks;
    private float playerVelocityX;
    private float playerVelocityY;
    private float playerVelocityZ;

    public ExplosionS2CPacket() {
    }

    public ExplosionS2CPacket(double var1, double var3, double var5, float var7, List var8, Vec3d var9) {
        this.x = var1;
        this.y = var3;
        this.z = var5;
        this.radius = var7;
        this.affectedBlocks = new ArrayList(var8);
        if (var9 != null) {
            this.playerVelocityX = (float)var9.x;
            this.playerVelocityY = (float)var9.y;
            this.playerVelocityZ = (float)var9.z;
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.x = var1.readDouble();
        this.y = var1.readDouble();
        this.z = var1.readDouble();
        this.radius = var1.readFloat();
        int var2 = var1.readInt();
        this.affectedBlocks = new ArrayList(var2);
        int var3 = (int)this.x;
        int var4 = (int)this.y;
        int var5 = (int)this.z;

        for (int var6 = 0; var6 < var2; var6++) {
            int var7 = var1.readByte() + var3;
            int var8 = var1.readByte() + var4;
            int var9 = var1.readByte() + var5;
            this.affectedBlocks.add(new Vec3i(var7, var8, var9));
        }

        this.playerVelocityX = var1.readFloat();
        this.playerVelocityY = var1.readFloat();
        this.playerVelocityZ = var1.readFloat();
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeDouble(this.x);
        var1.writeDouble(this.y);
        var1.writeDouble(this.z);
        var1.writeFloat(this.radius);
        var1.writeInt(this.affectedBlocks.size());
        int var2 = (int)this.x;
        int var3 = (int)this.y;
        int var4 = (int)this.z;

        for (Vec3i var6 : this.affectedBlocks) {
            int var7 = var6.x - var2;
            int var8 = var6.y - var3;
            int var9 = var6.z - var4;
            var1.writeByte(var7);
            var1.writeByte(var8);
            var1.writeByte(var9);
        }

        var1.writeFloat(this.playerVelocityX);
        var1.writeFloat(this.playerVelocityY);
        var1.writeFloat(this.playerVelocityZ);
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onExplosion(this);
    }

    @Override
    public int getSize() {
        return 32 + this.affectedBlocks.size() * 3 + 3;
    }

    @Environment(EnvType.CLIENT)
    public float getPlayerVelocityX() {
        return this.playerVelocityX;
    }

    @Environment(EnvType.CLIENT)
    public float getPlayerVelocityY() {
        return this.playerVelocityY;
    }

    @Environment(EnvType.CLIENT)
    public float getPlayerVelocityZ() {
        return this.playerVelocityZ;
    }
}

