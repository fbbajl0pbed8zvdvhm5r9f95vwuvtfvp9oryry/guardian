package net.minecraft.network.packet.s2c.play;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.MathHelper;

public class EntitySpawnS2CPacket extends Packet {
    private int id;
    private int x;
    private int y;
    private int z;
    private int velocityX;
    private int velocityY;
    private int velocityZ;
    private int pitch;
    private int yaw;
    private int type;
    private int dataId;

    public EntitySpawnS2CPacket() {
    }

    public EntitySpawnS2CPacket(Entity var1, int var2) {
        this(var1, var2, 0);
    }

    public EntitySpawnS2CPacket(Entity var1, int var2, int var3) {
        this.id = var1.getEntityId();
        this.x = MathHelper.floor(var1.x * 32.0);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = MathHelper.floor(var1.z * 32.0);
        this.pitch = MathHelper.floor(var1.pitch * 256.0F / 360.0F);
        this.yaw = MathHelper.floor(var1.yaw * 256.0F / 360.0F);
        this.type = var2;
        this.dataId = var3;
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
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.type = var1.readByte();
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.pitch = var1.readByte();
        this.yaw = var1.readByte();
        this.dataId = var1.readInt();
        if (this.dataId > 0) {
            this.velocityX = var1.readShort();
            this.velocityY = var1.readShort();
            this.velocityZ = var1.readShort();
        }
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeByte(this.type);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.pitch);
        var1.writeByte(this.yaw);
        var1.writeInt(this.dataId);
        if (this.dataId > 0) {
            var1.writeShort(this.velocityX);
            var1.writeShort(this.velocityY);
            var1.writeShort(this.velocityZ);
        }
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onEntitySpawn(this);
    }

    @Override
    public String dataToString() {
        return String.format("id=%d, type=%d, x=%.2f, y=%.2f, z=%.2f", this.id, this.type, this.x / 32.0F, this.y / 32.0F, this.z / 32.0F);
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public int getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public int getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public int getVelocityX() {
        return this.velocityX;
    }

    @Environment(EnvType.CLIENT)
    public int getVelocityY() {
        return this.velocityY;
    }

    @Environment(EnvType.CLIENT)
    public int getVelocityZ() {
        return this.velocityZ;
    }

    @Environment(EnvType.CLIENT)
    public int getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public int getYaw() {
        return this.yaw;
    }

    @Environment(EnvType.CLIENT)
    public int getEntityData() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public int getDataId() {
        return this.dataId;
    }

    public void setX(int var1) {
        this.x = var1;
    }

    public void setY(int var1) {
        this.y = var1;
    }

    public void setZ(int var1) {
        this.z = var1;
    }

    public void setVelocityX(int var1) {
        this.velocityX = var1;
    }

    public void setVelocityY(int var1) {
        this.velocityY = var1;
    }

    public void setVelocityZ(int var1) {
        this.velocityZ = var1;
    }

    @Environment(EnvType.CLIENT)
    public void setDataId(int var1) {
        this.dataId = var1;
    }
}

