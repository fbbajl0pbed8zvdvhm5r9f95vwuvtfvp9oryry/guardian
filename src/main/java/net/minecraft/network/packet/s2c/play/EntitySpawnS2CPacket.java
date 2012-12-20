package net.minecraft.network.packet.s2c.play;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.util.math.MathHelper;

public class EntitySpawnS2CPacket extends Packet {
    public int id;
    public int x;
    public int y;
    public int z;
    public int velocityX;
    public int velocityY;
    public int velocityZ;
    public int pitch;
    public int yaw;
    public int type;
    public int ownerId;

    public EntitySpawnS2CPacket() {
    }

    public EntitySpawnS2CPacket(Entity var1, int var2) {
        this(var1, var2, 0);
    }

    public EntitySpawnS2CPacket(Entity var1, int var2, int var3) {
        this.id = var1.id;
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.pitch = MathHelper.floor(var1.pitch * 256.0F / 360.0F);
        this.yaw = MathHelper.floor(var1.yaw * 256.0F / 360.0F);
        this.type = var2;
        this.ownerId = var3;
        if (var3 > 0) {
            double var4 = var1.velocityX;
            double var6 = var1.velocityY;
            double var8 = var1.velocityZ;
            double var10 = 3.9;
            if (var4 < -var10) {
                var4 = -var10;
            }

            if (var6 < -var10) {
                var6 = -var10;
            }

            if (var8 < -var10) {
                var8 = -var10;
            }

            if (var4 > var10) {
                var4 = var10;
            }

            if (var6 > var10) {
                var6 = var10;
            }

            if (var8 > var10) {
                var8 = var10;
            }

            this.velocityX = (int)(var4 * 8000.0);
            this.velocityY = (int)(var6 * 8000.0);
            this.velocityZ = (int)(var8 * 8000.0);
        }
    }

    @Override
    public void readFrom(DataInputStream var1) {
        this.id = var1.readInt();
        this.type = var1.readByte();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.pitch = var1.readByte();
        this.yaw = var1.readByte();
        this.ownerId = var1.readInt();
        if (this.ownerId > 0) {
            this.velocityX = var1.readShort();
            this.velocityY = var1.readShort();
            this.velocityZ = var1.readShort();
        }
    }

    @Override
    public void writeTo(DataOutputStream var1) {
        var1.writeInt(this.id);
        var1.writeByte(this.type);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.pitch);
        var1.writeByte(this.yaw);
        var1.writeInt(this.ownerId);
        if (this.ownerId > 0) {
            var1.writeShort(this.velocityX);
            var1.writeShort(this.velocityY);
            var1.writeShort(this.velocityZ);
        }
    }

    @Override
    public void apply(PacketListener var1) {
        var1.onEntitySpawn(this);
    }

    @Override
    public int getSize() {
        return 21 + this.ownerId > 0 ? 6 : 0;
    }
}

