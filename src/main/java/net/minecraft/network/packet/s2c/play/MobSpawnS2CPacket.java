package net.minecraft.network.packet.s2c.play;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.network.Packet;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.math.MathHelper;

public class MobSpawnS2CPacket extends Packet {
    private int id;
    private int entityTypeId;
    private int x;
    private int y;
    private int z;
    private int velocityX;
    private int velocityY;
    private int velocityZ;
    private byte yaw;
    private byte pitch;
    private byte headYaw;
    private DataTracker tracker;
    private List entries;

    public MobSpawnS2CPacket() {
    }

    public MobSpawnS2CPacket(LivingEntity var1) {
        this.id = var1.getEntityId();
        this.entityTypeId = (byte)EntityType.getIdByEntity(var1);
        this.x = var1.field_3232.method_2565(var1.x);
        this.y = MathHelper.floor(var1.y * 32.0);
        this.z = var1.field_3232.method_2565(var1.z);
        this.yaw = (byte)(var1.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(var1.pitch * 256.0F / 360.0F);
        this.headYaw = (byte)(var1.headYaw * 256.0F / 360.0F);
        double var2 = 3.9;
        double var4 = var1.velocityX;
        double var6 = var1.velocityY;
        double var8 = var1.velocityZ;
        if (var4 < -var2) {
            var4 = -var2;
        }

        if (var6 < -var2) {
            var6 = -var2;
        }

        if (var8 < -var2) {
            var8 = -var2;
        }

        if (var4 > var2) {
            var4 = var2;
        }

        if (var6 > var2) {
            var6 = var2;
        }

        if (var8 > var2) {
            var8 = var2;
        }

        this.velocityX = (int)(var4 * 8000.0);
        this.velocityY = (int)(var6 * 8000.0);
        this.velocityZ = (int)(var8 * 8000.0);
        this.tracker = var1.getDataTracker();
    }

    @Override
    public void read(PacketByteBuf var1) {
        this.id = var1.readVarInt();
        this.entityTypeId = var1.readByte() & 255;
        this.x = var1.readInt();
        this.y = var1.readInt();
        this.z = var1.readInt();
        this.yaw = var1.readByte();
        this.pitch = var1.readByte();
        this.headYaw = var1.readByte();
        this.velocityX = var1.readShort();
        this.velocityY = var1.readShort();
        this.velocityZ = var1.readShort();
        this.entries = DataTracker.deserializePacket(var1);
    }

    @Override
    public void write(PacketByteBuf var1) {
        var1.writeVarInt(this.id);
        var1.writeByte(this.entityTypeId & 0xFF);
        var1.writeInt(this.x);
        var1.writeInt(this.y);
        var1.writeInt(this.z);
        var1.writeByte(this.yaw);
        var1.writeByte(this.pitch);
        var1.writeByte(this.headYaw);
        var1.writeShort(this.velocityX);
        var1.writeShort(this.velocityY);
        var1.writeShort(this.velocityZ);
        this.tracker.write(var1);
    }

    public void apply(ClientPlayPacketListener var1) {
        var1.onMobSpawn(this);
    }

    @Environment(EnvType.CLIENT)
    public List getEntries() {
        if (this.entries == null) {
            this.entries = this.tracker.getEntries();
        }

        return this.entries;
    }

    @Override
    public String dataToString() {
        return String.format(
            "id=%d, type=%d, x=%.2f, y=%.2f, z=%.2f, xd=%.2f, yd=%.2f, zd=%.2f",
            this.id,
            this.entityTypeId,
            this.x / 32.0F,
            this.y / 32.0F,
            this.z / 32.0F,
            this.velocityX / 8000.0F,
            this.velocityY / 8000.0F,
            this.velocityZ / 8000.0F
        );
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public int getEntityTypeId() {
        return this.entityTypeId;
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
    public byte getYaw() {
        return this.yaw;
    }

    @Environment(EnvType.CLIENT)
    public byte getPitch() {
        return this.pitch;
    }

    @Environment(EnvType.CLIENT)
    public byte getHeadYaw() {
        return this.headYaw;
    }
}

