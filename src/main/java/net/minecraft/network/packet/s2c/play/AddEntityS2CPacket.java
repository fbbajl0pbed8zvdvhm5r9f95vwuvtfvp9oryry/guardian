package net.minecraft.network.packet.s2c.play;

import java.io.IOException;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.handler.ClientPlayPacketHandler;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;

public class AddEntityS2CPacket implements Packet<ClientPlayPacketHandler> {
    private int id;
    private UUID uuid;
    private double x;
    private double y;
    private double z;
    private int velocityX;
    private int velocityY;
    private int velocityZ;
    private int pitch;
    private int yaw;
    private EntityType<?> type;
    private int data;

    public AddEntityS2CPacket() {
    }

    public AddEntityS2CPacket(int i, UUID uUID, double d, double e, double f, float g, float h, EntityType<?> entityType, int j, double k, double l, double m) {
        this.id = i;
        this.uuid = uUID;
        this.x = d;
        this.y = e;
        this.z = f;
        this.pitch = MathHelper.floor(g * 256.0F / 360.0F);
        this.yaw = MathHelper.floor(h * 256.0F / 360.0F);
        this.type = entityType;
        this.data = j;
        this.velocityX = (int)(MathHelper.clamp(k, -3.9, 3.9) * 8000.0);
        this.velocityY = (int)(MathHelper.clamp(l, -3.9, 3.9) * 8000.0);
        this.velocityZ = (int)(MathHelper.clamp(m, -3.9, 3.9) * 8000.0);
    }

    public AddEntityS2CPacket(Entity entity) {
        this(entity, 0);
    }

    public AddEntityS2CPacket(Entity entity, int i) {
        this(
            entity.getNetworkId(),
            entity.getUuid(),
            entity.x,
            entity.y,
            entity.z,
            entity.pitch,
            entity.yaw,
            entity.getType(),
            i,
            entity.velocityX,
            entity.velocityY,
            entity.velocityZ
        );
    }

    public AddEntityS2CPacket(Entity entity, EntityType<?> entityType, int i, BlockPos blockPos) {
        this(
            entity.getNetworkId(),
            entity.getUuid(),
            blockPos.getX(),
            blockPos.getY(),
            blockPos.getZ(),
            entity.pitch,
            entity.yaw,
            entityType,
            i,
            entity.velocityX,
            entity.velocityY,
            entity.velocityZ
        );
    }

    @Override
    public void read(PacketByteBuf packetByteBuf) throws IOException {
        this.id = packetByteBuf.readVarInt();
        this.uuid = packetByteBuf.readUuid();
        this.type = Registry.ENTITY_TYPE.get(packetByteBuf.readVarInt());
        this.x = packetByteBuf.readDouble();
        this.y = packetByteBuf.readDouble();
        this.z = packetByteBuf.readDouble();
        this.pitch = packetByteBuf.readByte();
        this.yaw = packetByteBuf.readByte();
        this.data = packetByteBuf.readInt();
        this.velocityX = packetByteBuf.readShort();
        this.velocityY = packetByteBuf.readShort();
        this.velocityZ = packetByteBuf.readShort();
    }

    @Override
    public void write(PacketByteBuf packetByteBuf) throws IOException {
        packetByteBuf.writeVarInt(this.id);
        packetByteBuf.writeUuid(this.uuid);
        packetByteBuf.writeVarInt(Registry.ENTITY_TYPE.getId(this.type));
        packetByteBuf.writeDouble(this.x);
        packetByteBuf.writeDouble(this.y);
        packetByteBuf.writeDouble(this.z);
        packetByteBuf.writeByte(this.pitch);
        packetByteBuf.writeByte(this.yaw);
        packetByteBuf.writeInt(this.data);
        packetByteBuf.writeShort(this.velocityX);
        packetByteBuf.writeShort(this.velocityY);
        packetByteBuf.writeShort(this.velocityZ);
    }

    public void handle(ClientPlayPacketHandler clientPlayPacketHandler) {
        clientPlayPacketHandler.handleAddEntity(this);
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
    public double getX() {
        return this.x;
    }

    @Environment(EnvType.CLIENT)
    public double getY() {
        return this.y;
    }

    @Environment(EnvType.CLIENT)
    public double getZ() {
        return this.z;
    }

    @Environment(EnvType.CLIENT)
    public double getVelocityX() {
        return this.velocityX / 8000.0;
    }

    @Environment(EnvType.CLIENT)
    public double getVelocityY() {
        return this.velocityY / 8000.0;
    }

    @Environment(EnvType.CLIENT)
    public double getVelocityZ() {
        return this.velocityZ / 8000.0;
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
    public EntityType<?> getType() {
        return this.type;
    }

    @Environment(EnvType.CLIENT)
    public int getData() {
        return this.data;
    }
}

