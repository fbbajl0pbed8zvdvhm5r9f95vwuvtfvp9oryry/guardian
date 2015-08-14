package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entities;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.MathHelper;

public class AddMobS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private UUID uuid;
    private int type;
    private int x;
    private int y;
    private int z;
    private int velocityX;
    private int velocityY;
    private int velocityZ;
    private byte yaw;
    private byte pitch;
    private byte headYaw;
    private SyncedData syncedData;
    private List<SyncedData.Entry<?>> dataEntries;

    public AddMobS2CPacket() {
    }

    public AddMobS2CPacket(LivingEntity livingEntity) {
        this.id = livingEntity.getNetworkId();
        this.uuid = livingEntity.getUuid();
        this.type = (byte)Entities.getId(livingEntity);
        this.x = MathHelper.floor(livingEntity.x * 32.0);
        this.y = MathHelper.floor(livingEntity.y * 32.0);
        this.z = MathHelper.floor(livingEntity.z * 32.0);
        this.yaw = (byte)(livingEntity.yaw * 256.0F / 360.0F);
        this.pitch = (byte)(livingEntity.pitch * 256.0F / 360.0F);
        this.headYaw = (byte)(livingEntity.headYaw * 256.0F / 360.0F);
        double d = 3.9;
        double e = livingEntity.velocityX;
        double f = livingEntity.velocityY;
        double g = livingEntity.velocityZ;
        if (e < -d) {
            e = -d;
        }

        if (f < -d) {
            f = -d;
        }

        if (g < -d) {
            g = -d;
        }

        if (e > d) {
            e = d;
        }

        if (f > d) {
            f = d;
        }

        if (g > d) {
            g = d;
        }

        this.velocityX = (int)(e * 8000.0);
        this.velocityY = (int)(f * 8000.0);
        this.velocityZ = (int)(g * 8000.0);
        this.syncedData = livingEntity.getSyncedData();
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.uuid = packetByteBuf.readUuid();
        this.type = packetByteBuf.readByte() & 255;
        this.x = packetByteBuf.readInt();
        this.y = packetByteBuf.readInt();
        this.z = packetByteBuf.readInt();
        this.yaw = packetByteBuf.readByte();
        this.pitch = packetByteBuf.readByte();
        this.headYaw = packetByteBuf.readByte();
        this.velocityX = packetByteBuf.readShort();
        this.velocityY = packetByteBuf.readShort();
        this.velocityZ = packetByteBuf.readShort();
        this.dataEntries = SyncedData.read(packetByteBuf);
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeUuid(this.uuid);
        packetByteBuf.writeByte(this.type & 0xFF);
        packetByteBuf.writeInt(this.x);
        packetByteBuf.writeInt(this.y);
        packetByteBuf.writeInt(this.z);
        packetByteBuf.writeByte(this.yaw);
        packetByteBuf.writeByte(this.pitch);
        packetByteBuf.writeByte(this.headYaw);
        packetByteBuf.writeShort(this.velocityX);
        packetByteBuf.writeShort(this.velocityY);
        packetByteBuf.writeShort(this.velocityZ);
        this.syncedData.write(packetByteBuf);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleAddMob(this);
    }

    @Environment(EnvType.CLIENT)
    public List<SyncedData.Entry<?>> getDataEntries() {
        if (this.dataEntries == null) {
            this.dataEntries = this.syncedData.getAll();
        }

        return this.dataEntries;
    }

    @Environment(EnvType.CLIENT)
    public int getId() {
        return this.id;
    }

    @Environment(EnvType.CLIENT)
    public UUID getUuid() {
        return this.uuid;
    }

    @Environment(EnvType.CLIENT)
    public int getType() {
        return this.type;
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

